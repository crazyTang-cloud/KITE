import difflib
from typing import Tuple, List, Optional


def generate_function_diff(
        old_function: str,
        new_function: str,
        old_filename: str = "old_function.java",
        new_filename: str = "new_function.java"
) -> str:
    """
    生成两个函数字符串之间的完整diff

    Args:
        old_function: 旧函数的字符串内容
        new_function: 新函数的字符串内容
        old_filename: 旧文件名（可选，默认为old_function.java）
        new_filename: 新文件名（可选，默认为new_function.java）

    Returns:
        str: 生成的diff字符串
    """
    # 将字符串分割为行，保留换行符
    old_lines = old_function.splitlines(keepends=True)
    new_lines = new_function.splitlines(keepends=True)

    # 如果函数不以换行符结尾，为最后一行添加换行符
    if old_function and not old_function.endswith('\n') and old_lines:
        old_lines[-1] += '\n'

    if new_function and not new_function.endswith('\n') and new_lines:
        new_lines[-1] += '\n'

    # 生成完整的diff
    diff_lines = _generate_custom_full_diff(old_lines, new_lines, old_filename, new_filename)

    # 将diff行列表转换为字符串
    return ''.join(diff_lines)


def _generate_custom_full_diff(
        old_lines: List[str],
        new_lines: List[str],
        old_filename: str,
        new_filename: str
) -> List[str]:
    """生成自定义的完整diff格式"""
    # 使用difflib.SequenceMatcher来获取详细的差异信息
    matcher = difflib.SequenceMatcher(None, old_lines, new_lines)

    diff_lines = []
    diff_lines.append(f"--- a/{old_filename}\n")
    diff_lines.append(f"+++ b/{new_filename}\n")

    # 计算总的变更块
    old_start, old_count = 1, len(old_lines)
    new_start, new_count = 1, len(new_lines)
    diff_lines.append(f"@@ -{old_start},{old_count} +{new_start},{new_count} @@\n")

    # 遍历所有操作，显示完整内容
    for tag, i1, i2, j1, j2 in matcher.get_opcodes():
        if tag == 'equal':
            # 未变更的行，前缀空格
            for line in old_lines[i1:i2]:
                diff_lines.append(f" {line}")
        elif tag == 'delete':
            # 删除的行，前缀减号
            for line in old_lines[i1:i2]:
                diff_lines.append(f"-{line}")
        elif tag == 'insert':
            # 插入的行，前缀加号
            for line in new_lines[j1:j2]:
                diff_lines.append(f"+{line}")
        elif tag == 'replace':
            # 替换的行，先显示删除，再显示插入
            for line in old_lines[i1:i2]:
                diff_lines.append(f"-{line}")
            for line in new_lines[j1:j2]:
                diff_lines.append(f"+{line}")

    return diff_lines


def generate_function_diff_simple(
        old_function: str,
        new_function: str,
        context_lines: int = 3,
        old_filename: str = "old_function.java",
        new_filename: str = "new_function.java"
) -> str:
    """
    使用difflib的unified_diff生成简化版diff（可指定上下文行数）

    Args:
        old_function: 旧函数的字符串内容
        new_function: 新函数的字符串内容
        context_lines: 上下文行数（默认3行）
        old_filename: 旧文件名（可选）
        new_filename: 新文件名（可选）

    Returns:
        str: 生成的diff字符串
    """
    # 将字符串分割为行
    old_lines = old_function.splitlines(keepends=True)
    new_lines = new_function.splitlines(keepends=True)

    # 如果函数不以换行符结尾，为最后一行添加换行符
    if old_function and not old_function.endswith('\n') and old_lines:
        old_lines[-1] += '\n'

    if new_function and not new_function.endswith('\n') and new_lines:
        new_lines[-1] += '\n'

    # 生成unified diff
    diff_lines = list(difflib.unified_diff(
        old_lines,
        new_lines,
        fromfile=f"a/{old_filename}",
        tofile=f"b/{new_filename}",
        lineterm='',
        n=context_lines
    ))

    # 如果没有差异，返回空diff
    if not diff_lines:
        return f"--- a/{old_filename}\n+++ b/{new_filename}\n"

    # 将diff行列表转换为字符串
    result = []
    for line in diff_lines:
        if not line.endswith('\n'):
            line += '\n'
        result.append(line)

    return ''.join(result)


def save_diff_to_file(diff_content: str, output_path: str) -> None:
    """
    将diff内容保存到文件

    Args:
        diff_content: diff字符串内容
        output_path: 输出文件路径
    """
    with open(output_path, 'w', encoding='utf-8') as f:
        f.write(diff_content)


# 使用示例
if __name__ == "__main__":

    old_func = """public void oldMethod() {
    System.out.println("Hello");
    int x = 1;
    return x;
}"""

    new_func = """public void newMethod() {
    System.out.println("Hello World");
    int x = 2;
    int y = 3;
    return x + y;
}"""

    # 生成完整diff
    print("=== 完整diff ===")
    full_diff = generate_function_diff(old_func, new_func)
    print(full_diff)

    print("\n=== 简化diff (3行上下文) ===")
    simple_diff = generate_function_diff_simple(old_func, new_func, context_lines=3)
    print(simple_diff)

    # 保存到文件
    save_diff_to_file(full_diff, "function_diff.patch")
    print("\n已保存完整diff到 function_diff.patch")