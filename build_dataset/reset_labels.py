import os
from tqdm import tqdm
from typing import List, Tuple


class LabelResetter:
    def __init__(self, root_dir: str):
        self.root_dir = root_dir
        self.reset_count = 0
        self.error_count = 0
        self.errors = []

    def get_all_label_files(self) -> List[Tuple[str, str, str]]:
        """获取所有 label.txt 文件的路径信息"""
        label_files = []

        for commit in os.listdir(self.root_dir):
            commit_path = os.path.join(self.root_dir, commit)
            if not os.path.isdir(commit_path):
                continue

            for sample_id in os.listdir(commit_path):
                sample_path = os.path.join(commit_path, sample_id)
                if not os.path.isdir(sample_path):
                    continue

                label_path = os.path.join(sample_path, "label.txt")
                if os.path.exists(label_path):
                    label_files.append((commit, sample_id, label_path))
                else:
                    print(f"Warning: label.txt not found in {commit}/{sample_id}")

        return label_files

    def reset_single_label(self, commit: str, sample_id: str, label_path: str) -> bool:
        """重置单个 label.txt 文件为 0"""
        try:
            # 读取当前内容
            with open(label_path, 'r', encoding='utf-8') as f:
                current_content = f.read().strip()

            # 如果已经是 0，跳过
            if current_content == "0":
                return True

            # 写入 0
            with open(label_path, 'w', encoding='utf-8') as f:
                f.write("0")

            print(f"Reset {commit}/{sample_id}: {current_content} -> 0")
            self.reset_count += 1
            return True

        except Exception as e:
            error_info = {
                'commit': commit,
                'sample_id': sample_id,
                'label_path': label_path,
                'error': str(e)
            }
            self.errors.append(error_info)
            print(f"Error resetting {commit}/{sample_id}: {e}")
            self.error_count += 1
            return False

    def reset_all_labels(self, dry_run: bool = False):
        """重置所有 label.txt 文件"""
        print(f"正在扫描 {self.root_dir} 中的 label.txt 文件...")
        label_files = self.get_all_label_files()

        if not label_files:
            print("未找到任何 label.txt 文件！")
            return

        print(f"找到 {len(label_files)} 个 label.txt 文件")

        if dry_run:
            print("\n=== 预览模式 (不会实际修改文件) ===")
            for commit, sample_id, label_path in label_files:
                try:
                    with open(label_path, 'r', encoding='utf-8') as f:
                        current_content = f.read().strip()
                    if current_content != "0":
                        print(f"将修改: {commit}/{sample_id} - 当前值: {current_content}")
                except Exception as e:
                    print(f"读取失败: {commit}/{sample_id} - 错误: {e}")
            return

        # 确认操作
        confirm = input(f"\n确认要将所有 label.txt 文件重置为 0 吗？(y/N): ")
        if confirm.lower() != 'y':
            print("操作已取消")
            return

        print("\n开始重置标签...")

        # 使用进度条处理
        for commit, sample_id, label_path in tqdm(label_files, desc="重置标签"):
            self.reset_single_label(commit, sample_id, label_path)

    def print_summary(self):
        """打印操作摘要"""
        print("\n" + "=" * 50)
        print("标签重置完成！操作摘要：")
        print("=" * 50)
        print(f"成功重置: {self.reset_count} 个文件")
        print(f"错误数量: {self.error_count} 个文件")

        if self.errors:
            print("\n错误详情:")
            for error in self.errors:
                print(f"  {error['commit']}/{error['sample_id']}: {error['error']}")


def main():
    # 配置路径 - 在这里修改项目路径
    root_dir = r"D:\identification_update\build_dataset\reviewed_data _final\commons-math\negative_selected"

    # 检查路径是否存在
    if not os.path.exists(root_dir):
        print(f"错误: 路径不存在 - {root_dir}")
        return

    if not os.path.isdir(root_dir):
        print(f"错误: 路径不是目录 - {root_dir}")
        return

    print(f"目标项目目录: {root_dir}")

    # 创建标签重置器
    resetter = LabelResetter(root_dir)

    # 选择操作模式
    print("\n请选择操作模式:")
    print("1. 预览模式 (查看哪些文件会被修改，不实际修改)")
    print("2. 执行模式 (实际修改文件)")

    choice = input("请输入选择 (1/2): ").strip()

    if choice == "1":
        # 预览模式
        resetter.reset_all_labels(dry_run=True)
    elif choice == "2":
        # 执行模式
        resetter.reset_all_labels(dry_run=False)
        resetter.print_summary()
    else:
        print("无效选择，程序退出")


if __name__ == "__main__":
    main()