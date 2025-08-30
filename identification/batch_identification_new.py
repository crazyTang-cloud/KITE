from config.settings import OPENAI_API_KEY, LLM_MODEL, PROMPT_PATH_NEW
from llm.openai_llm import get_llm
from core.schema import CodeChangeInput_New
from core.chains_new import OutdatedTestChain

import os
import csv
import json
from datetime import datetime
from tqdm import tqdm
from typing import Dict, List, Tuple, Optional
import pandas as pd


class BatchProcessor:
    def __init__(self, project_name: str, root_dir: str, output_dir: str = "identification_results_new"):
        self.project_name = project_name
        self.root_dir = root_dir

        # 在output_dir下创建以项目名命名的文件夹
        self.output_dir = os.path.join(output_dir, project_name)

        self.llm = get_llm(api_key=OPENAI_API_KEY, model=LLM_MODEL)
        self.chain = OutdatedTestChain(self.llm, PROMPT_PATH_NEW).as_chain(debug=False)

        # 创建输出目录
        os.makedirs(self.output_dir, exist_ok=True)

        # 结果存储
        self.results = []
        self.errors = []

    def get_all_samples(self) -> List[Tuple[str, str]]:
        """获取所有样本的路径信息"""
        samples = []

        for commit in os.listdir(self.root_dir):
            commit_path = os.path.join(self.root_dir, commit)
            if not os.path.isdir(commit_path):
                continue

            for sample_id in os.listdir(commit_path):
                sample_path = os.path.join(commit_path, sample_id)
                if os.path.isdir(sample_path):
                    samples.append((commit, sample_id))

        return samples

    def process_single_sample(self, commit: str, sample_id: str) -> Optional[Dict]:
        """处理单个样本"""
        try:
            sample_path = os.path.join(self.root_dir, commit, sample_id)

            # 构建文件路径
            old_product_path = os.path.join(sample_path, "old_product.java")
            new_product_path = os.path.join(sample_path, "new_product.java")
            old_test_path = os.path.join(sample_path, "old_test.java")
            field_aligned_path = os.path.join(sample_path, "field_aligned.txt")
            label_path = os.path.join(sample_path, "label.txt")

            # 检查必要文件是否存在
            required_files = [old_product_path, new_product_path, old_test_path,field_aligned_path, label_path]
            for file_path in required_files:
                if not os.path.exists(file_path):
                    raise FileNotFoundError(f"Missing file: {file_path}")

            # 读取文件内容
            with open(old_product_path, 'r', encoding='utf-8') as f:
                prod_before = f.read()
            with open(new_product_path, 'r', encoding='utf-8') as f:
                prod_after = f.read()
            with open(old_test_path, 'r', encoding='utf-8') as f:
                test_func = f.read()
            with open(field_aligned_path, 'r', encoding='utf-8') as f:
                field_aligned = f.read()
            with open(label_path, 'r', encoding='utf-8') as f:
                true_label = int(f.read().strip())

            # 创建输入数据
            data = CodeChangeInput_New(
                prod_before=prod_before,
                prod_after=prod_after,
                test_func=test_func,
                field_aligned = field_aligned
            )

            # 执行推理
            result = self.chain.invoke(data)

            # 预测标签转换
            if result.needs_update is True:
                predicted_label = 1
                predicted_text = "need"
            elif result.needs_update is False:
                predicted_label = 0
                predicted_text = "unnecessary"
            else:
                predicted_label = -1  # 无法判断
                predicted_text = "Undetermined"

            # 准备结果
            sample_result = {
                'project': self.project_name,
                'commit': commit,
                'sample_id': sample_id,
                'true_label': true_label,
                'true_label_text': "need" if true_label == 1 else "unnecessary",
                'predicted_label': predicted_label,
                'predicted_text': predicted_text,
                'reason': result.reason,
                'is_correct': predicted_label == true_label if predicted_label != -1 else False,
            }

            return sample_result

        except Exception as e:
            error_info = {
                'project': self.project_name,
                'commit': commit,
                'sample_id': sample_id,
                'error': str(e),
            }
            self.errors.append(error_info)
            print(f"Error processing {self.project_name}/{commit}/{sample_id}: {e}")
            return None

    def batch_process(self, max_samples: Optional[int] = None):
        """批量处理所有样本"""
        print(f"正在扫描项目 {self.project_name} 的样本...")
        samples = self.get_all_samples()

        if max_samples:
            samples = samples[:max_samples]

        print(f"找到 {len(samples)} 个样本，开始处理...")

        # 使用进度条处理
        for commit, sample_id in tqdm(samples, desc=f"处理 {self.project_name} 样本"):
            result = self.process_single_sample(commit, sample_id)
            if result:
                self.results.append(result)

    def save_results(self):
        """保存结果到多种格式"""
        timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")

        # 保存为 CSV
        csv_path = os.path.join(self.output_dir, f"batch_results_{timestamp}.csv")
        if self.results:
            df = pd.DataFrame(self.results)
            df.to_csv(csv_path, index=False, encoding='utf-8-sig')
            print(f"结果已保存到: {csv_path}")

        # 保存为 JSON（包含完整信息）
        json_path = os.path.join(self.output_dir, f"batch_results_{timestamp}.json")
        with open(json_path, 'w', encoding='utf-8') as f:
            json.dump({
                'project': self.project_name,
                'results': self.results,
                'errors': self.errors,
                'summary': self.get_summary()
            }, f, ensure_ascii=False, indent=2)
        print(f"详细结果已保存到: {json_path}")

        # 保存错误日志
        if self.errors:
            error_path = os.path.join(self.output_dir, f"errors_{timestamp}.json")
            with open(error_path, 'w', encoding='utf-8') as f:
                json.dump(self.errors, f, ensure_ascii=False, indent=2)
            print(f"错误日志已保存到: {error_path}")

    def get_summary(self) -> Dict:
        """生成统计摘要"""
        if not self.results:
            return {"message": "没有成功处理的样本"}

        total_samples = len(self.results)
        correct_predictions = sum(1 for r in self.results if r['is_correct'])
        unable_to_judge = sum(1 for r in self.results if r['predicted_label'] == -1)

        accuracy = correct_predictions / (total_samples - unable_to_judge) if (
                                                                                      total_samples - unable_to_judge) > 0 else 0

        return {
            'project': self.project_name,
            'total_samples': total_samples,
            'correct_predictions': correct_predictions,
            'unable_to_judge': unable_to_judge,
            'accuracy': accuracy,
            'error_count': len(self.errors)
        }

    def print_summary(self):
        """打印统计摘要"""
        summary = self.get_summary()
        print("\n" + "=" * 50)
        print(f"项目 {self.project_name} 批量处理完成！统计摘要：")
        print("=" * 50)
        print(f"项目名称: {summary.get('project', 'N/A')}")
        print(f"总样本数: {summary.get('total_samples', 0)}")
        print(f"正确预测: {summary.get('correct_predictions', 0)}")
        print(f"无法判断: {summary.get('unable_to_judge', 0)}")
        print(f"准确率: {summary.get('accuracy', 0):.2%}")
        print(f"错误数: {summary.get('error_count', 0)}")
        print(f"输出目录: {self.output_dir}")


def main():
    # 配置参数 - 在这里修改项目名和对应的路径
    project_name = "commons-lang_positive"  # 在这里替换项目名
    root_dir = r"D:\identification_update\identification\reviewed_data_final\commons-lang\positive_selected\bug_fixing"
    output_dir = r"identification_results_new\commons-lang"

    processor = BatchProcessor(project_name, root_dir, output_dir)

    processor.batch_process(max_samples=None)  # 设置为 None 处理所有样本，或指定数量进行测试

    processor.save_results()

    processor.print_summary()


if __name__ == "__main__":
    main()