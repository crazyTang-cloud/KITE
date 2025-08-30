import os
import json
import requests
import time
import base64
import difflib
from pathlib import Path
from datetime import datetime
from typing import Optional, Dict, Any


class GitHubFileFetcher:
    def __init__(self, token: Optional[str] = None):
        self.session = requests.Session()
        if token:
            # 修复认证方式：使用Bearer而不是token
            self.session.headers.update({'Authorization': f'Bearer {token}'})

        # 设置User-Agent避免被限制
        self.session.headers.update({'User-Agent': 'GitHub-File-Fetcher/1.0'})

    def get_file_diff(self, repo_name: str, commit_id: str, file_path: str) -> Optional[str]:
        """获取特定文件在特定commit的diff"""
        url = f"https://api.github.com/repos/{repo_name}/commits/{commit_id}"

        try:
            response = self.session.get(url, timeout=30)
            response.raise_for_status()
            commit_data = response.json()

            # 查找目标文件的diff
            for file_info in commit_data.get('files', []):
                # 修复文件路径匹配：使用精确匹配而不是包含匹配
                if file_info['filename'] == file_path:
                    patch = file_info.get('patch', '')
                    if patch:
                        # 构建完整的diff格式（保持原有逻辑）
                        full_diff = self._create_complete_diff(
                            file_path,
                            file_info.get('status', 'modified'),
                            patch,
                            commit_data.get('commit', {}).get('committer', {}).get('date', '')
                        )
                        return full_diff
                    else:
                        print(f"      No patch found for {file_path} (file might be binary or too large)")
                        return None

            print(f"      File {file_path} not found in commit {commit_id}")
            return None

        except requests.exceptions.RequestException as e:
            print(f"      Request error fetching diff for {file_path}: {e}")
            return None
        except Exception as e:
            print(f"      Error fetching diff for {file_path}: {e}")
            return None

    def _create_complete_diff(self, file_path: str, status: str, patch: str, commit_date: str) -> str:
        """创建完整的diff格式"""
        # 解析commit日期或使用当前时间
        if commit_date:
            try:
                dt = datetime.fromisoformat(commit_date.replace('Z', '+00:00'))
                timestamp = dt.strftime('%Y-%m-%d %H:%M:%S.%f')[:-3] + ' +0000'
            except:
                timestamp = datetime.now().strftime('%Y-%m-%d %H:%M:%S.000 +0000')
        else:
            timestamp = datetime.now().strftime('%Y-%m-%d %H:%M:%S.000 +0000')

        # 根据状态确定文件路径
        if status == 'added':
            old_path = '/dev/null'
            new_path = f'b/{file_path}'
        elif status == 'removed':
            old_path = f'a/{file_path}'
            new_path = '/dev/null'
        else:  # modified
            old_path = f'a/{file_path}'
            new_path = f'b/{file_path}'

        # 构建完整的diff
        diff_header = f"""diff --git a/{file_path} b/{file_path}
index 0000000..1111111 100644
--- {old_path}
+++ {new_path}
"""

        return diff_header + patch

    def get_file_content(self, repo_name: str, commit_id: str, file_path: str) -> Optional[str]:
        """获取特定commit时的文件内容"""
        url = f"https://api.github.com/repos/{repo_name}/contents/{file_path}"
        params = {'ref': commit_id}

        try:
            response = self.session.get(url, params=params, timeout=30)
            response.raise_for_status()
            file_data = response.json()

            if file_data.get('encoding') == 'base64':
                content = base64.b64decode(file_data['content']).decode('utf-8')
                return content
            else:
                return file_data.get('content', '')

        except requests.exceptions.RequestException as e:
            print(f"      Request error fetching file content for {file_path}: {e}")
            return None
        except Exception as e:
            print(f"      Error fetching file content for {file_path}: {e}")
            return None

    def get_commit_diff_raw(self, repo_name: str, commit_id: str, file_path: str) -> Optional[str]:
        """获取原始的commit diff (备用方法)"""
        url = f"https://api.github.com/repos/{repo_name}/commits/{commit_id}"
        headers = {'Accept': 'application/vnd.github.v3.diff'}

        try:
            response = self.session.get(url, headers=headers, timeout=30)
            response.raise_for_status()
            full_diff = response.text

            # 从完整diff中提取特定文件的diff
            file_diff = self._extract_file_diff_from_raw(full_diff, file_path)
            return file_diff

        except requests.exceptions.RequestException as e:
            print(f"      Request error fetching raw diff: {e}")
            return None
        except Exception as e:
            print(f"      Error fetching raw diff: {e}")
            return None

    def _extract_file_diff_from_raw(self, full_diff: str, target_file: str) -> Optional[str]:
        """从完整的raw diff中提取特定文件的diff"""
        lines = full_diff.split('\n')
        file_diff_lines = []
        in_target_file = False

        for i, line in enumerate(lines):
            # 修复文件匹配逻辑：更精确的匹配
            if line.startswith('diff --git') and f'a/{target_file} b/{target_file}' in line:
                in_target_file = True
                file_diff_lines.append(line)
            elif in_target_file and line.startswith('diff --git'):
                # 开始了下一个文件的diff
                break
            elif in_target_file:
                file_diff_lines.append(line)

        return '\n'.join(file_diff_lines) if file_diff_lines else None

    def generate_masked_test_diff(self, sample_dir: Path, repo_name: str, test_file_path: str,
                                  parent_test_commit_id: str, test_commit_id: str) -> bool:
        """生成遮盖测试函数后的diff文件，保证diff工具可读"""
        try:
            old_test_snippet_file = sample_dir / 'old_test.java'
            new_test_snippet_file = sample_dir / 'new_test.java'

            if not old_test_snippet_file.exists():
                print(f"      ✗ old_test.java not found in sample directory")
                return False
            if not new_test_snippet_file.exists():
                print(f"      ✗ new_test.java not found in sample directory")
                return False

            with open(old_test_snippet_file, 'r', encoding='utf-8') as f:
                old_test_snippet = f.read().strip()
            with open(new_test_snippet_file, 'r', encoding='utf-8') as f:
                new_test_snippet = f.read().strip()

            # 获取测试文件的完整内容（变更前）
            old_full_content = self.get_file_content(repo_name, parent_test_commit_id, test_file_path)
            if old_full_content is None:
                print(f"      ✗ Failed to get old test file content")
                return False

            # 获取测试文件的完整内容（变更后）
            new_full_content = self.get_file_content(repo_name, test_commit_id, test_file_path)
            if new_full_content is None:
                print(f"      ✗ Failed to get new test file content")
                return False

            # 从完整内容中移除对应的代码片段
            masked_old_content = old_full_content.replace(old_test_snippet, '')
            masked_new_content = new_full_content.replace(new_test_snippet, '')

            old_lines = masked_old_content.splitlines(keepends=True)
            new_lines = masked_new_content.splitlines(keepends=True)

            diff_body = ''.join(difflib.unified_diff(
                old_lines,
                new_lines,
                fromfile=f'a/{test_file_path}',
                tofile=f'b/{test_file_path}',
                lineterm='\n'
            ))

            # 标准diff头
            diff_header = f'diff --git a/{test_file_path} b/{test_file_path}\n'
            diff_header += f'index 0000000..1111111 100644\n'
            diff_header += f'--- a/{test_file_path}\n'
            diff_header += f'+++ b/{test_file_path}\n'

            # difflib.unified_diff已经包含了---/+++，所以只加diff --git/index头即可
            if diff_body.strip():
                # diff_body已经有---/+++头
                full_diff = diff_header + diff_body.split('\n', 3)[-1]  # 跳过difflib生成的---/+++头
            else:
                # 空diff也要有完整头部
                full_diff = diff_header

            masked_diff_file = sample_dir / 'masked_test_diff.diff'
            with open(masked_diff_file, 'w', encoding='utf-8') as f:
                f.write(full_diff)
            return True
        except Exception as e:
            print(f"      Error generating masked test diff: {e}")
            return False

    def check_rate_limit(self) -> Dict[str, Any]:
        """检查API速率限制状态"""
        try:
            response = self.session.get("https://api.github.com/rate_limit", timeout=10)
            response.raise_for_status()
            return response.json()
        except Exception as e:
            print(f"Error checking rate limit: {e}")
            return {}


def process_samples(root_dir: str, github_token: Optional[str] = None, use_raw_diff: bool = True):
    """处理所有样本文件夹"""
    fetcher = GitHubFileFetcher(github_token)

    # 检查API速率限制
    rate_limit = fetcher.check_rate_limit()
    if rate_limit:
        core_limit = rate_limit.get('rate', {})
        print(f"API Rate Limit: {core_limit.get('remaining', 'unknown')}/{core_limit.get('limit', 'unknown')}")

    root_path = Path(root_dir)
    processed_count = 0
    found_samples = 0
    error_count = 0

    for commit_dir in root_path.iterdir():
        if not commit_dir.is_dir():
            continue

        print(f"  Processing commit: {commit_dir.name}")

        for sample_dir in commit_dir.iterdir():
            if not sample_dir.is_dir():
                continue

            # 检查是否包含setting.json
            setting_file = sample_dir / 'setting.json'
            if not setting_file.exists():
                continue

            found_samples += 1
            print(f"    Processing sample: {sample_dir.name}")

            try:
                # 读取setting.json
                with open(setting_file, 'r', encoding='utf-8') as f:
                    settings = json.load(f)

                repo_name = settings.get('repo_name')
                commit_id = settings.get('commit_id')
                parent_commit_id = settings.get('parent_commit_id')
                prod_file_path = settings.get('prod_file_path')
                test_file_path = settings.get('test_file_path')
                test_commit_id = settings.get('test_commit_id')
                parent_test_commit_id = settings.get('parent_test_commit_id')

                if not all([repo_name, commit_id, parent_commit_id, prod_file_path, test_file_path]):
                    print(f"      Missing required fields in setting.json")
                    error_count += 1
                    continue

                # 检查文件是否已经存在
                diff_file = sample_dir / 'file_diff_product.diff'
                old_file = sample_dir / 'file_old_product.java'
                old_test = sample_dir / 'file_old_test.java'
                masked_diff_file = sample_dir / 'masked_test_diff.diff'

                if diff_file.exists() and old_file.exists() and old_test.exists() and masked_diff_file.exists():
                    print(f"      All files already exist, skipping...")
                    processed_count += 1
                    continue

                success = True

                # 获取文件diff
                if not diff_file.exists():
                    print(f"      Fetching diff for {prod_file_path}")

                    if use_raw_diff:
                        # 尝试使用raw diff API
                        diff_content = fetcher.get_commit_diff_raw(repo_name, commit_id, prod_file_path)
                    else:
                        # 使用标准API并格式化
                        diff_content = fetcher.get_file_diff(repo_name, commit_id, prod_file_path)

                    if diff_content:
                        with open(diff_file, 'w', encoding='utf-8') as f:
                            f.write(diff_content)
                        print(f"      ✓ Saved diff to {diff_file}")
                    else:
                        print(f"      ✗ No diff found for {prod_file_path}")
                        success = False

                # 获取变更前的文件内容
                if not old_file.exists():
                    print(f"      Fetching old content for {prod_file_path}")
                    old_content = fetcher.get_file_content(repo_name, parent_commit_id, prod_file_path)

                    if old_content:
                        with open(old_file, 'w', encoding='utf-8') as f:
                            f.write(old_content)
                        print(f"      ✓ Saved old content to {old_file}")
                    else:
                        print(f"      ✗ No old content found for {prod_file_path}")
                        success = False

                # 获取变更前的测试文件内容
                if not old_test.exists():
                    print(f"      Fetching old test content for {test_file_path}")
                    # 使用parent_test_commit_id，如果不存在则使用parent_commit_id
                    test_parent_commit = parent_test_commit_id if parent_test_commit_id else parent_commit_id
                    old_test_content = fetcher.get_file_content(repo_name, test_parent_commit, test_file_path)

                    if old_test_content:
                        with open(old_test, 'w', encoding='utf-8') as f:
                            f.write(old_test_content)
                        print(f"      ✓ Saved old test content to {old_test}")
                    else:
                        print(f"      ✗ No old test content found for {test_file_path}")
                        success = False

                # 生成遮盖测试函数的diff
                if not masked_diff_file.exists():
                    print(f"      Generating masked test diff...")
                    # 使用test_commit_id，如果不存在则使用commit_id
                    actual_test_commit_id = test_commit_id if test_commit_id else commit_id
                    # 使用parent_test_commit_id，如果不存在则使用parent_commit_id
                    actual_parent_test_commit_id = parent_test_commit_id if parent_test_commit_id else parent_commit_id

                    if fetcher.generate_masked_test_diff(
                            sample_dir, repo_name, test_file_path,
                            actual_parent_test_commit_id, actual_test_commit_id
                    ):
                        print(f"      ✓ Saved masked test diff")
                    else:
                        print(f"      ✗ Failed to generate masked test diff")
                        success = False

                if success:
                    processed_count += 1
                else:
                    error_count += 1

                # 添加延迟以避免API限制
                if (processed_count + error_count) % 20 == 0:
                    print(f"      Processed {processed_count + error_count} samples, sleeping...")
                    time.sleep(2)
                else:
                    time.sleep(0.5)

            except json.JSONDecodeError as e:
                print(f"      Error parsing setting.json: {e}")
                error_count += 1
                continue
            except Exception as e:
                print(f"      Error processing sample {sample_dir.name}: {e}")
                error_count += 1
                continue

    print(f"\nProcessing completed.")
    print(f"Total samples found: {found_samples}")
    print(f"Total samples processed: {processed_count}")
    print(f"Total samples with errors: {error_count}")

    # 最终检查API速率限制
    final_rate_limit = fetcher.check_rate_limit()
    if final_rate_limit:
        core_limit = final_rate_limit.get('rate', {})
        print(f"Final API Rate Limit: {core_limit.get('remaining', 'unknown')}/{core_limit.get('limit', 'unknown')}")


def main():
    # 配置参数
    ROOT_DIR = "./reviewed_data/dubbo/negative_selected"  # 设置你的根目录
    GITHUB_TOKEN = os.getenv("GITHUB_TOKEN")  # 设置你的GitHub token

    # 如果你有GitHub token，取消下面这行的注释并设置你的token
    # GITHUB_TOKEN = "your_github_token_here"

    if not GITHUB_TOKEN:
        print("Warning: No GITHUB_TOKEN found. You may encounter rate limiting issues.")

    if not os.path.exists(ROOT_DIR):
        print(f"Error: Root directory {ROOT_DIR} does not exist")
        return

    print(f"Starting to process samples in {ROOT_DIR}")
    # use_raw_diff=True 会获取更完整的diff格式
    process_samples(ROOT_DIR, GITHUB_TOKEN, use_raw_diff=True)


if __name__ == "__main__":
    main()