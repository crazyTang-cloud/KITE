import re
import os
from typing import List, Dict, Optional
import sys
from pathlib import Path

BASE_SEARCH_DIR = str(Path(__file__).resolve().parents[2])
print(BASE_SEARCH_DIR)
if BASE_SEARCH_DIR not in sys.path:
    sys.path.insert(0, BASE_SEARCH_DIR)

from update.sample_config.sample_base_info import SAMPLE_BASE_INFO


class DependencyAnalyzer:
    """依赖分析工具类"""

    @staticmethod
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

    @staticmethod
    def extract_imports(text: str) -> List[str]:
        """
        提取import语句的内容，先去掉[ADD]和[DELETE]标记，然后提取import后的内容
        对于静态导入，也要去掉static关键字
        """
        # 步骤1: 去掉所有的[ADD]和[DELETE]标记
        cleaned_text = re.sub(r'\s*\[(?:ADD|DELETE)\]', '', text)

        # 步骤2: 提取所有import行的内容，包括静态导入处理
        import_pattern = r'import\s+(?:static\s+)?(.*?);'
        imports = re.findall(import_pattern, cleaned_text)

        return imports

    @staticmethod
    def parse_dependency(import_list: List[str]) -> List[Dict[str, str]]:
        """解析导入列表，提取包名和类名"""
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


class TextBlockProcessor:
    """文本块处理器"""

    def __init__(self):
        self.block_pattern = r'\n?={50,}\n(.+?)\n={50,}\n'

    def _should_keep_block(self, content: str, target_package: Optional[str], target_class: Optional[str],
                           parsed_imports: List[Dict[str, str]]) -> bool:
        """判断是否应该保留当前块"""
        # 条件1：如果指定了目标包名，检查包名匹配且类名不匹配
        if target_package:
            dot_package = target_package.replace('/', '.')
            package_pattern = f'Package: {re.escape(dot_package)}(?=\s|$)'

            # 检查包名是否匹配
            if re.search(package_pattern, content, re.MULTILINE):
                # 如果指定了目标类名，检查类名是否不匹配
                if target_class:
                    class_pattern = f'Class: {re.escape(target_class)}(?=\s|$)'
                    # 包名匹配但类名不匹配时才保留
                    if not re.search(class_pattern, content, re.MULTILINE):
                        return True
                else:
                    # 如果没有指定目标类名，只要包名匹配就保留
                    return True

        # 条件2：检查导入列表中的包名和类名是否同时匹配
        if parsed_imports:
            for import_info in parsed_imports:
                package_pattern = f'Package: {re.escape(import_info["package"])}(?=\s|$)'
                class_pattern = f'Class: {re.escape(import_info["class"])}(?=\s|$)'

                if (re.search(package_pattern, content, re.MULTILINE) and
                        re.search(class_pattern, content, re.MULTILINE)):
                    return True

        return False

    def _clean_content(self, content: str) -> str:
        """清理内容，删除Change statistics栏目及多余空行"""
        # 删除 Change statistics: 栏目及其内容
        content = re.sub(r'Change statistics:.*?(?=\n[A-Z][a-zA-Z\s]+:|\Z)',
                         '', content, flags=re.DOTALL)

        # 清理多余的空行
        content = re.sub(r'\n\s*\n\s*\n', '\n\n', content)
        return content.strip()

    def split_blocks_simple(self, text: str, target_package: Optional[str] = None, target_class: Optional[str] = None,
                            import_list: Optional[List[str]] = None) -> str:
        """分割文本块并根据条件过滤"""
        splits = list(re.finditer(self.block_pattern, text))

        # 解析导入列表
        parsed_imports = []
        if import_list:
            parsed_imports = DependencyAnalyzer.parse_dependency(import_list)

        blocks = []
        for i, match in enumerate(splits):
            header = match.group(1).strip()

            # 获取当前块的内容
            start = match.end()
            end = splits[i + 1].start() if i + 1 < len(splits) else len(text)
            content = text[start:end].strip()

            # 检查是否匹配条件
            should_keep = self._should_keep_block(content, target_package, target_class, parsed_imports)

            # 如果没有指定任何过滤条件，保留所有块
            if not target_package and not import_list:
                should_keep = True

            if not should_keep:
                continue

            # 清理内容
            content = self._clean_content(content)

            blocks.append({
                'header': header,
                'content': content
            })

        return self._format_output(blocks, target_package, target_class, import_list)

    def _format_output(self, blocks: List[Dict[str, str]], target_package: Optional[str], target_class: Optional[str],
                       import_list: Optional[List[str]]) -> str:
        """格式化输出结果"""
        output_lines = []

        # 构建过滤信息
        filter_info = []
        if target_package:
            filter_info.append(f"包名: {target_package}")
        if target_class:
            filter_info.append(f"排除类名: {target_class}")
        if import_list:
            filter_info.append(f"导入类: {len(import_list)} 个")

        if filter_info:
            print(f"过滤条件 - {', '.join(filter_info)}")
        print(f"找到 {len(blocks)} 个匹配的块:")

        output_lines.append("-" * 50)

        for i, block in enumerate(blocks):
            output_lines.append(f"Block {i + 1}:")
            output_lines.append(f"Path: {block['header']}")
            output_lines.append(f"Content: {block['content']}")
            output_lines.append("-" * 50)

        return "\n".join(output_lines)


class FileManager:
    """文件管理器"""

    @staticmethod
    def read_file(file_path: str) -> str:
        """读取文件内容"""
        with open(file_path, 'r', encoding='utf-8') as f:
            return f.read()

    @staticmethod
    def write_file(file_path: str, content: str) -> None:
        """写入文件内容"""
        # 确保目录存在
        os.makedirs(os.path.dirname(file_path), exist_ok=True)
        with open(file_path, 'w', encoding='utf-8') as f:
            f.write(content)


def main():
    sample_base_info = SAMPLE_BASE_INFO()
    target_package = sample_base_info.test_package  # 会转换为 org.apache.commons.compress.archivers.cpio这样以点分隔的格式
    target_class = sample_base_info.test_classname  # 新增：指定要排除的类名
    project_name = sample_base_info.project_name
    commit_id = sample_base_info.commit_id
    sample_id = sample_base_info.sample_id

    # 文件路径
    ast_changes_path = rf"{sample_base_info.project_base}/update/utils/commit_AST_changes/{project_name}/{commit_id}/AST_changes_only.txt"
    dependency_path = rf"{sample_base_info.project_base}/update/Sootup-analyzer/result/{project_name}/{commit_id}/{sample_id}/dependency_analysis.txt"
    import_changes_path = rf"{sample_base_info.project_base}/update/utils/file_import_changes/{project_name}/{commit_id}/{sample_id}/TEST_IMPORT_CHANGES_full.txt"
    output_path = rf"{sample_base_info.project_base}/update/processed_data/{project_name}/{commit_id}/{sample_id}/accessible_analysis.txt"

    try:

        text = FileManager.read_file(ast_changes_path)
        dependency_text = FileManager.read_file(dependency_path)
        test_import_changes = FileManager.read_file(import_changes_path)

        # 创建分析器实例
        analyzer = DependencyAnalyzer()
        processor = TextBlockProcessor()

        # 提取依赖和导入信息
        dependency_list = analyzer.extract_class_dependencies(dependency_text)
        import_list = analyzer.extract_imports(test_import_changes)

        # 打印调试信息
        print_debug_info(target_package, target_class, dependency_list, import_list, analyzer)

        # 合并列表并去重
        whole_list = list(set(dependency_list + import_list))

        # 处理文本块
        result = processor.split_blocks_simple(text, target_package, target_class, whole_list)
        print("\n" + result)

        # 保存结果
        FileManager.write_file(output_path, result)
        print(f"结果已保存到: {output_path}")

    except FileNotFoundError as e:
        print(f"文件未找到: {e}")
    except Exception as e:
        print(f"处理过程中发生错误: {e}")


def print_debug_info(target_package: str, target_class: str, dependency_list: List[str],
                     import_list: List[str], analyzer: DependencyAnalyzer):
    """打印调试信息"""
    print(f"输入的包名: {target_package}")
    print(f"转换为点格式: {target_package.replace('/', '.')}")
    print(f"要排除的类名: {target_class}")
    print(f"测试函数依赖列表包含 {len(dependency_list)} 个类")
    print(f"测试函数导入列表包含 {len(import_list)} 个导入")

    # 解析导入列表（调试信息）
    parsed_dependency = analyzer.parse_dependency(dependency_list)
    parsed_import = analyzer.parse_dependency(import_list)

    print("测试函数依赖类解析后的成分:")
    for imp in parsed_dependency:
        print(f"  包名: {imp['package']}, 类名: {imp['class']}")

    print("测试函数导入类解析后的成分:")
    for imp in parsed_import:
        print(f"  包名: {imp['package']}, 类名: {imp['class']}")


if __name__ == "__main__":
    main()