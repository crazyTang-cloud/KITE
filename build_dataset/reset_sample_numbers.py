import os
import shutil
import tempfile
from tqdm import tqdm
from typing import List, Tuple, Dict


class SampleRenumberer:
    def __init__(self, root_dir: str):
        self.root_dir = root_dir
        self.renamed_count = 0
        self.error_count = 0
        self.errors = []
        self.rename_log = []

    def get_commit_folders(self) -> List[str]:
        """获取所有 commit 文件夹"""
        commit_folders = []

        for item in os.listdir(self.root_dir):
            item_path = os.path.join(self.root_dir, item)
            if os.path.isdir(item_path):
                commit_folders.append(item)

        return sorted(commit_folders)

    def get_sample_folders(self, commit_path: str) -> List[str]:
        """获取指定 commit 下的所有样本文件夹，按数字排序"""
        sample_folders = []

        for item in os.listdir(commit_path):
            item_path = os.path.join(commit_path, item)
            if os.path.isdir(item_path):
                sample_folders.append(item)

        # 尝试按数字排序，如果不是数字则按字符串排序
        def sort_key(folder_name):
            try:
                return int(folder_name)
            except ValueError:
                return float('inf')  # 非数字文件夹排在最后

        return sorted(sample_folders, key=sort_key)

    def analyze_commit_folder(self, commit: str) -> Dict:
        """分析单个 commit 文件夹的重命名需求"""
        commit_path = os.path.join(self.root_dir, commit)
        sample_folders = self.get_sample_folders(commit_path)

        if not sample_folders:
            return {
                'commit': commit,
                'sample_count': 0,
                'needs_rename': False,
                'rename_plan': []
            }

        # 检查是否需要重命名
        needs_rename = False
        rename_plan = []

        for i, folder_name in enumerate(sample_folders, 1):
            expected_name = str(i)
            if folder_name != expected_name:
                needs_rename = True
            rename_plan.append({
                'old_name': folder_name,
                'new_name': expected_name,
                'needs_change': folder_name != expected_name
            })

        return {
            'commit': commit,
            'sample_count': len(sample_folders),
            'needs_rename': needs_rename,
            'rename_plan': rename_plan
        }

    def analyze_all_commits(self) -> List[Dict]:
        """分析所有 commit 文件夹"""
        print(f"正在分析 {self.root_dir} 中的 commit 文件夹...")
        commit_folders = self.get_commit_folders()

        if not commit_folders:
            print("未找到任何 commit 文件夹！")
            return []

        analyses = []
        for commit in tqdm(commit_folders, desc="分析 commit 文件夹"):
            analysis = self.analyze_commit_folder(commit)
            analyses.append(analysis)

        return analyses

    def rename_commit_samples(self, commit: str, rename_plan: List[Dict]) -> bool:
        """重命名单个 commit 文件夹下的样本"""
        try:
            commit_path = os.path.join(self.root_dir, commit)

            # 使用临时目录避免命名冲突
            with tempfile.TemporaryDirectory() as temp_dir:
                # 第一步：将所有需要重命名的文件夹移动到临时目录
                temp_mapping = {}
                for plan in rename_plan:
                    if plan['needs_change']:
                        old_path = os.path.join(commit_path, plan['old_name'])
                        temp_path = os.path.join(temp_dir, plan['old_name'])
                        shutil.move(old_path, temp_path)
                        temp_mapping[plan['old_name']] = plan['new_name']

                # 第二步：从临时目录移动到新名称
                for old_name, new_name in temp_mapping.items():
                    temp_path = os.path.join(temp_dir, old_name)
                    new_path = os.path.join(commit_path, new_name)
                    shutil.move(temp_path, new_path)

                    self.rename_log.append({
                        'commit': commit,
                        'old_name': old_name,
                        'new_name': new_name
                    })
                    self.renamed_count += 1

            return True

        except Exception as e:
            error_info = {
                'commit': commit,
                'error': str(e)
            }
            self.errors.append(error_info)
            print(f"Error renaming samples in {commit}: {e}")
            self.error_count += 1
            return False

    def preview_changes(self):
        """预览所有需要的更改"""
        analyses = self.analyze_all_commits()

        if not analyses:
            return

        print("\n" + "=" * 60)
        print("重命名预览")
        print("=" * 60)

        total_commits_need_rename = 0
        total_samples_need_rename = 0

        for analysis in analyses:
            if analysis['needs_rename']:
                total_commits_need_rename += 1
                print(f"\nCommit: {analysis['commit']} (共 {analysis['sample_count']} 个样本)")
                print("-" * 40)

                for plan in analysis['rename_plan']:
                    if plan['needs_change']:
                        print(f"  {plan['old_name']} -> {plan['new_name']}")
                        total_samples_need_rename += 1
                    else:
                        print(f"  {plan['old_name']} (无需更改)")

        if total_commits_need_rename == 0:
            print("所有 commit 文件夹的样本编号都已正确，无需重命名！")
        else:
            print(f"\n总计: {total_commits_need_rename} 个 commit 需要重命名")
            print(f"总计: {total_samples_need_rename} 个样本需要重命名")

    def execute_renaming(self):
        """执行重命名操作"""
        analyses = self.analyze_all_commits()

        if not analyses:
            return

        # 统计需要重命名的 commit
        commits_need_rename = [a for a in analyses if a['needs_rename']]

        if not commits_need_rename:
            print("所有 commit 文件夹的样本编号都已正确，无需重命名！")
            return

        print(f"\n找到 {len(commits_need_rename)} 个 commit 需要重命名样本")

        # 确认操作
        confirm = input(f"确认要执行重命名操作吗？(y/N): ")
        if confirm.lower() != 'y':
            print("操作已取消")
            return

        print("\n开始重命名...")

        # 执行重命名
        for analysis in tqdm(commits_need_rename, desc="重命名样本"):
            self.rename_commit_samples(analysis['commit'], analysis['rename_plan'])

    def print_summary(self):
        """打印操作摘要"""
        print("\n" + "=" * 50)
        print("样本重命名完成！操作摘要：")
        print("=" * 50)
        print(f"成功重命名: {self.renamed_count} 个样本文件夹")
        print(f"错误数量: {self.error_count} 个")

        if self.rename_log:
            print(f"\n重命名详情:")
            for log in self.rename_log:
                print(f"  {log['commit']}: {log['old_name']} -> {log['new_name']}")

        if self.errors:
            print("\n错误详情:")
            for error in self.errors:
                print(f"  {error['commit']}: {error['error']}")


def main():
    # 配置路径 - 在这里修改项目路径
    root_dir = r"D:\identification_update\build_dataset\reviewed_data _final_reset_numbers\biojava\positive_selected\bug_fixing"

    # 检查路径是否存在
    if not os.path.exists(root_dir):
        print(f"错误: 路径不存在 - {root_dir}")
        return

    if not os.path.isdir(root_dir):
        print(f"错误: 路径不是目录 - {root_dir}")
        return

    print(f"目标项目目录: {root_dir}")

    # 创建重命名器
    renumberer = SampleRenumberer(root_dir)

    # 选择操作模式
    print("\n请选择操作模式:")
    print("1. 预览模式 (查看哪些文件夹需要重命名，不实际修改)")
    print("2. 执行模式 (实际重命名文件夹)")

    choice = input("请输入选择 (1/2): ").strip()

    if choice == "1":
        # 预览模式
        renumberer.preview_changes()
    elif choice == "2":
        # 执行模式
        renumberer.execute_renaming()
        renumberer.print_summary()
    else:
        print("无效选择，程序退出")


if __name__ == "__main__":
    main()