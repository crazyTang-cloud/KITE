import os
import subprocess
from typing import Set, List, Dict
import javalang
import json
import re


def get_file_at_commit(repo_basedir: str, commit_hash: str, file_path: str) -> str:
    """
    获取指定commit状态下的文件内容
    """
    try:
        cmd = f"git show {commit_hash}:{file_path}"
        result = subprocess.run(
            cmd,
            shell=True,
            cwd=repo_basedir,
            capture_output=True,
            text=False,  # 改为获取字节数据
        )

        if result.returncode == 0:
            raw_content = result.stdout
            if not raw_content:
                return ""

            # 尝试多种编码
            encodings_to_try = ['utf-8', 'latin-1', 'cp1252', 'iso-8859-1', 'gbk']

            for encoding in encodings_to_try:
                try:
                    return raw_content.decode(encoding)
                except UnicodeDecodeError:
                    continue

            # 如果所有编码都失败，使用utf-8并忽略错误
            return raw_content.decode('utf-8', errors='ignore')

        else:
            print(f"Error getting file at commit {commit_hash}: {result.stderr}")
            return ""
    except Exception as e:
        print(f"Exception occurred while getting file: {e}")
        return ""


def read_test_method(test_method_path: str) -> str:
    """
    读取测试方法内容
    """
    try:
        # 尝试多种编码读取文件
        encodings_to_try = ['utf-8', 'latin-1', 'cp1252', 'iso-8859-1', 'gbk']

        for encoding in encodings_to_try:
            try:
                with open(test_method_path, 'r', encoding=encoding) as f:
                    return f.read()
            except UnicodeDecodeError:
                continue

        # 如果所有编码都失败，使用utf-8并忽略错误
        with open(test_method_path, 'r', encoding='utf-8', errors='ignore') as f:
            return f.read()

    except Exception as e:
        print(f"Error reading test method file: {e}")
        return ""


def extract_fields_with_original_code(java_code: str) -> Dict[str, str]:
    """
    使用javalang解析Java代码，提取字段名和对应的原始代码
    """
    fields = {}
    lines = java_code.split('\n')

    try:
        # 解析Java代码生成AST
        tree = javalang.parse.parse(java_code)

        # 遍历AST查找字段声明
        for path, node in tree:
            if isinstance(node, javalang.tree.FieldDeclaration):
                # 获取字段在源码中的行号
                if hasattr(node, 'position') and node.position:
                    start_line = node.position.line - 1  # AST行号从1开始，数组索引从0开始

                    # 找到字段声明的完整代码（可能跨多行）
                    field_code_lines = []
                    current_line = start_line

                    # 收集字段声明的所有行，直到遇到分号
                    while current_line < len(lines):
                        line = lines[current_line].rstrip()
                        field_code_lines.append(line)

                        # 如果行以分号结尾，说明字段声明结束
                        if line.endswith(';'):
                            break
                        current_line += 1

                    # 获取完整的字段声明代码
                    original_field_code = '\n'.join(field_code_lines)

                    # 遍历该声明中的所有变量名
                    for declarator in node.declarators:
                        field_name = declarator.name
                        fields[field_name] = original_field_code

    except Exception as e:
        print(f"Error parsing Java code: {e}")

    return fields


def find_used_fields(method_code: str, field_names: Set[str]) -> Set[str]:
    """
    使用正则表达式在方法代码中精确查找字段使用
    如果字段名以"非字母+字段名+非字母"的形式出现，则认为测试函数使用了该字段
    """
    used_fields = set()

    for field_name in field_names:
        # 构建正则表达式：非字母 + 字段名 + 非字母
        # (?<![a-zA-Z]) - 负向后顾断言，确保前面不是字母
        # (?![a-zA-Z]) - 负向前瞻断言，确保后面不是字母
        pattern = rf'(?<![a-zA-Z]){re.escape(field_name)}(?![a-zA-Z])'

        if re.search(pattern, method_code):
            used_fields.add(field_name)

    return used_fields


def extract_commit_id(url):
    match = re.search(r'([0-9a-f]{40})', url)
    return match.group(1) if match else exit("Invalid commit URL format")


def main():
    project_name = "kafka"
    path_tail = "negative_selected"

    base_dir = f"./reviewed_data_final/{project_name}/{path_tail}"
    for commit_id in os.listdir(base_dir):
        commit_path = os.path.join(base_dir, commit_id)
        if os.path.isdir(commit_path):
            print(f"Processing commit: {commit_id}")
            for sample_id in os.listdir(commit_path):
                sample_path = os.path.join(commit_path, sample_id)
                if os.path.isdir(sample_path):
                    print(f"  Processing sample: {sample_id}")

                    setting_path = os.path.join(sample_path, "setting.json")
                    with open(setting_path, 'r', encoding='utf-8') as f:
                        settings = json.load(f)
                    test_file_path = settings['test_file_path']
                    old_test_commit = extract_commit_id(settings['test_file_old_url'])
                    test_method_path = os.path.join(sample_path, "old_test.java")
                    repo_base_dir = rf"D:\identification_update\update\repository\{project_name}"
                    output_dir = sample_path

                    print(f"Getting test file content at commit {old_test_commit}...")
                    test_file_content = get_file_at_commit(repo_base_dir, old_test_commit, test_file_path)

                    if not test_file_content:
                        print("Failed to get test file content")
                        return

                    print(f"Reading test method from {test_method_path}...")
                    test_method_content = read_test_method(test_method_path)

                    if not test_method_content:
                        print("Failed to read test method content")
                        return

                    print("Extracting field definitions...")
                    all_fields = extract_fields_with_original_code(test_file_content)
                    print(f"Found {len(all_fields)} fields")

                    print("Finding used fields...")
                    field_names = set(all_fields.keys())
                    used_field_names = find_used_fields(test_method_content, field_names)

                    output_file = os.path.join(output_dir, "field_aligned.txt")
                    print(f"Writing results to {output_file}...")

                    with open(output_file, 'w', encoding='utf-8') as f:
                        if used_field_names:
                            for field_name in sorted(used_field_names):
                                f.write(all_fields[field_name] + '\n')
                        else:
                            f.write("// No field dependencies found\n")

                    print(f"Analysis completed!")
                    print(f"Total fields in class: {len(all_fields)}")
                    print(f"Fields used by test method: {len(used_field_names)}")
                    print(f"Results written to: {output_file}")

                    if used_field_names:
                        print("Used fields:")
                        for field_name in sorted(used_field_names):
                            print(f"  - {field_name}")


if __name__ == "__main__":
    main()