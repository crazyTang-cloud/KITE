import re
from typing import List, Dict
import sys
from pathlib import Path


BASE_SEARCH_DIR = str(Path(__file__).resolve().parents[2])
print(BASE_SEARCH_DIR)
if BASE_SEARCH_DIR not in sys.path:
    sys.path.insert(0, BASE_SEARCH_DIR)

from update.sample_config.sample_base_info import SAMPLE_BASE_INFO


def extract_class_dependencies(text: str) -> List[str]:
    """从依赖分析文本中提取类依赖列表"""
    pattern = r'=== Class Dependency Analysis ===.*?This method depends on \d+ external classes:\s*((?:\s*-\s+[^\n]+\n?)*)'

    match = re.search(pattern, text, re.DOTALL)
    if not match:
        return []

    dependencies_section = match.group(1)
    class_pattern = r'-\s+([a-zA-Z0-9_.]+)'
    classes = re.findall(class_pattern, dependencies_section)

    return classes


def parse_dependency(import_list: List[str]) -> List[Dict[str, str]]:
    """解析依赖列表，提取包名和类名"""
    parsed_imports = []

    for import_item in import_list:
        if '.' in import_item:
            parts = import_item.rsplit('.', 1)
            if len(parts) == 2:
                package_name, class_name = parts
                parsed_imports.append({
                    'package': package_name,
                    'class': class_name
                })
        else:
            # 如果没有点，整个就是类名，包名为空
            parsed_imports.append({
                'package': '',
                'class': import_item
            })

    return parsed_imports


def filter_blocks_by_dependencies(text: str, dependency_list: List[str]) -> str:
    """根据依赖列表过滤文本块"""
    if not dependency_list:
        return "没有找到依赖列表，无法进行过滤。"

    # 解析依赖列表
    parsed_dependencies = parse_dependency(dependency_list)

    # 查找所有文本块
    block_pattern = r'\n?={50,}\n(.+?)\n={50,}\n'
    splits = list(re.finditer(block_pattern, text))

    matched_blocks = []

    for i, match in enumerate(splits):
        header = match.group(1).strip()

        # 获取当前块的内容
        start = match.end()
        end = splits[i + 1].start() if i + 1 < len(splits) else len(text)
        content = text[start:end].strip()

        # 检查是否匹配依赖列表中的任何一个类
        should_keep = False
        matched_dependency = None

        for dep_info in parsed_dependencies:
            package_pattern = f'Package: {re.escape(dep_info["package"])}(?=\s|$)'
            class_pattern = f'Class: {re.escape(dep_info["class"])}(?=\s|$)'

            if (re.search(package_pattern, content, re.MULTILINE) and
                    re.search(class_pattern, content, re.MULTILINE)):
                should_keep = True
                matched_dependency = f"{dep_info['package']}.{dep_info['class']}"
                break

        if should_keep:
            # 清理内容：删除Change statistics栏目及多余空行
            content = re.sub(r'Change statistics:.*?(?=\n[A-Z][a-zA-Z\s]+:|\Z)',
                             '', content, flags=re.DOTALL)
            content = re.sub(r'\n\s*\n\s*\n', '\n\n', content)
            content = content.strip()

            matched_blocks.append({
                'header': header,
                'content': content,
                'matched_dependency': matched_dependency
            })

    # 格式化输出
    output_lines = []
    print(f"依赖过滤结果 - 共找到 {len(matched_blocks)} 个匹配的块:")
    output_lines.append("-" * 60)

    for i, block in enumerate(matched_blocks, 1):
        output_lines.append(f"Block {i}: (dependency : {block['matched_dependency']})")
        output_lines.append(f"Path: {block['header']}")
        output_lines.append(f"Content:")
        output_lines.append(block['content'])
        output_lines.append("-" * 60)

    return "\n".join(output_lines)


def main():
    """主函数"""
    # 配置参数
    sample_base_info = SAMPLE_BASE_INFO()
    project_name = sample_base_info.project_name
    commit_id = sample_base_info.commit_id
    sample_id = sample_base_info.sample_id

    # 文件路径
    ast_changes_path = rf"{sample_base_info.project_base}/update/utils/commit_AST_changes/{project_name}/{commit_id}/AST_changes_only.txt"
    dependency_path = rf"{sample_base_info.project_base}/update/Sootup-analyzer/result/{project_name}/{commit_id}/{sample_id}/dependency_analysis.txt"
    output_path = rf"{sample_base_info.project_base}/update/processed_data/{project_name}/{commit_id}/{sample_id}/dependency_analysis.txt"

    try:
        # 读取文件
        with open(ast_changes_path, 'r', encoding='utf-8') as f:
            text = f.read()

        with open(dependency_path, 'r', encoding='utf-8') as f:
            dependency_text = f.read()

        # 提取依赖列表
        dependency_list = extract_class_dependencies(dependency_text)

        # 打印调试信息
        print(f"测试函数依赖列表包含 {len(dependency_list)} 个类:")
        parsed_deps = parse_dependency(dependency_list)
        for dep in parsed_deps:
            print(f"  {dep['package']}.{dep['class']}")

        # 过滤文本块
        result = filter_blocks_by_dependencies(text, dependency_list)
        print(f"\n{result}")

        # 保存结果
        import os
        os.makedirs(os.path.dirname(output_path), exist_ok=True)
        with open(output_path, 'w', encoding='utf-8') as f:
            f.write(result)

        print(f"\n结果已保存到: {output_path}")

    except FileNotFoundError as e:
        print(f"文件未找到: {e}")
    except Exception as e:
        print(f"处理过程中发生错误: {e}")


if __name__ == "__main__":
    main()