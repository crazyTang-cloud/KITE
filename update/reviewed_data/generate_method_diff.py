from pathlib import Path
import difflib
import os

# 配置路径
project_name = "ta4j"  # 替换为你的项目名称
DATA_PATH = Path(".") / project_name / "positive_selected" / "bug_fixing"


def generate_diff_for_sample(sample_dir):
    """为单个样本生成包含完整内容的diff文件"""
    old_file = sample_dir / "old_product.java"
    new_file = sample_dir / "new_product.java"
    diff_file = sample_dir / "method_diff_product.diff"

    # 检查输入文件是否存在
    if not old_file.exists():
        print(f"警告: {sample_dir.relative_to(DATA_PATH)} - old_product.java 不存在")
        return False

    if not new_file.exists():
        print(f"警告: {sample_dir.relative_to(DATA_PATH)} - new_product.java 不存在")
        return False

    try:
        # 读取文件内容
        with open(old_file, 'r', encoding='utf-8') as f:
            old_content = f.read()
            old_lines = old_content.splitlines(keepends=True)
            # 如果文件不以换行符结尾，为最后一行添加换行符
            if old_content and not old_content.endswith('\n'):
                old_lines[-1] += '\n'

        with open(new_file, 'r', encoding='utf-8') as f:
            new_content = f.read()
            new_lines = new_content.splitlines(keepends=True)
            # 如果文件不以换行符结尾，为最后一行添加换行符
            if new_content and not new_content.endswith('\n'):
                new_lines[-1] += '\n'

        # 生成包含全部内容的unified diff，设置n为一个很大的数或文件行数
        max_lines = max(len(old_lines), len(new_lines))
        diff_lines = list(difflib.unified_diff(
            old_lines,
            new_lines,
            fromfile=f"a/{old_file.name}",
            tofile=f"b/{new_file.name}",
            lineterm='',
            n=max_lines  # 设置上下文行数为最大行数，确保显示全部内容
        ))

        # 如果没有差异，创建一个显示完整文件的diff
        if not diff_lines:
            print(f"无差异: {sample_dir.relative_to(DATA_PATH)} - 文件内容相同")
            with open(diff_file, 'w', encoding='utf-8') as f:
                f.write(f"--- a/{old_file.name}\n")
                f.write(f"+++ b/{new_file.name}\n")
                f.write(f"@@ -1,{len(old_lines)} +1,{len(new_lines)} @@\n")
                # 显示所有行作为上下文（前缀空格表示未变更）
                for line in old_lines:
                    f.write(f" {line}")
        else:
            # 写入diff文件
            with open(diff_file, 'w', encoding='utf-8') as f:
                for line in diff_lines:
                    if not line.endswith('\n'):
                        line += '\n'
                    f.write(line)

        print(f"生成: {sample_dir.relative_to(DATA_PATH)} - method_diff_product.diff")
        return True

    except UnicodeDecodeError:
        # 如果UTF-8解码失败，尝试其他编码
        try:
            with open(old_file, 'r', encoding='latin-1') as f:
                old_content = f.read()
                old_lines = old_content.splitlines(keepends=True)
                if old_content and not old_content.endswith('\n'):
                    old_lines[-1] += '\n'

            with open(new_file, 'r', encoding='latin-1') as f:
                new_content = f.read()
                new_lines = new_content.splitlines(keepends=True)
                if new_content and not new_content.endswith('\n'):
                    new_lines[-1] += '\n'

            max_lines = max(len(old_lines), len(new_lines))
            diff_lines = list(difflib.unified_diff(
                old_lines,
                new_lines,
                fromfile=f"a/{old_file.name}",
                tofile=f"b/{new_file.name}",
                lineterm='',
                n=max_lines
            ))

            with open(diff_file, 'w', encoding='utf-8') as f:
                for line in diff_lines:
                    if not line.endswith('\n'):
                        line += '\n'
                    f.write(line)

            print(f"生成 (latin-1编码): {sample_dir.relative_to(DATA_PATH)} - method_diff_product.diff")
            return True

        except Exception as e:
            print(f"错误: {sample_dir.relative_to(DATA_PATH)} - 无法处理文件编码: {e}")
            return False

    except Exception as e:
        print(f"错误: {sample_dir.relative_to(DATA_PATH)} - {e}")
        return False


def generate_custom_full_diff(old_lines, new_lines, old_filename, new_filename):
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


def generate_diff_for_sample_v2(sample_dir):
    """使用自定义方法生成包含完整内容的diff文件"""
    old_file = sample_dir / "old_product.java"
    new_file = sample_dir / "new_product.java"
    diff_file = sample_dir / "method_diff_product.diff"

    # 检查输入文件是否存在
    if not old_file.exists():
        print(f"警告: {sample_dir.relative_to(DATA_PATH)} - old_product.java 不存在")
        return False

    if not new_file.exists():
        print(f"警告: {sample_dir.relative_to(DATA_PATH)} - new_product.java 不存在")
        return False

    try:
        # 读取文件内容
        with open(old_file, 'r', encoding='utf-8') as f:
            old_content = f.read()
            old_lines = old_content.splitlines(keepends=True)
            # 如果文件不以换行符结尾，为最后一行添加换行符
            if old_content and not old_content.endswith('\n'):
                old_lines[-1] += '\n'

        with open(new_file, 'r', encoding='utf-8') as f:
            new_content = f.read()
            new_lines = new_content.splitlines(keepends=True)
            # 如果文件不以换行符结尾，为最后一行添加换行符
            if new_content and not new_content.endswith('\n'):
                new_lines[-1] += '\n'

        # 生成完整的diff
        diff_lines = generate_custom_full_diff(old_lines, new_lines, old_file.name, new_file.name)

        # 写入diff文件
        with open(diff_file, 'w', encoding='utf-8') as f:
            f.writelines(diff_lines)

        print(f"生成: {sample_dir.relative_to(DATA_PATH)} - method_diff_product.diff")
        return True

    except UnicodeDecodeError:
        # 如果UTF-8解码失败，尝试其他编码
        try:
            with open(old_file, 'r', encoding='latin-1') as f:
                old_content = f.read()
                old_lines = old_content.splitlines(keepends=True)
                if old_content and not old_content.endswith('\n'):
                    old_lines[-1] += '\n'

            with open(new_file, 'r', encoding='latin-1') as f:
                new_content = f.read()
                new_lines = new_content.splitlines(keepends=True)
                if new_content and not new_content.endswith('\n'):
                    new_lines[-1] += '\n'

            diff_lines = generate_custom_full_diff(old_lines, new_lines, old_file.name, new_file.name)

            with open(diff_file, 'w', encoding='utf-8') as f:
                f.writelines(diff_lines)

            print(f"生成 (latin-1编码): {sample_dir.relative_to(DATA_PATH)} - method_diff_product.diff")
            return True

        except Exception as e:
            print(f"错误: {sample_dir.relative_to(DATA_PATH)} - 无法处理文件编码: {e}")
            return False

    except Exception as e:
        print(f"错误: {sample_dir.relative_to(DATA_PATH)} - {e}")
        return False


def main():
    """主函数"""
    if not DATA_PATH.exists():
        print(f"错误: 数据路径不存在: {DATA_PATH}")
        return

    total_samples = 0
    success_count = 0

    print(f"开始处理路径: {DATA_PATH}")
    print("使用完整内容diff生成模式")
    print("-" * 50)

    # 遍历所有commit文件夹
    for commit_dir in sorted(DATA_PATH.iterdir()):
        if commit_dir.is_dir():
            commit_id = commit_dir.name
            print(f"\n处理commit: {commit_id}")

            # 遍历commit下的所有sample文件夹
            for sample_dir in sorted(commit_dir.iterdir()):
                if sample_dir.is_dir():
                    sample_id = sample_dir.name
                    total_samples += 1

                    # 为这个样本生成完整diff
                    if generate_diff_for_sample_v2(sample_dir):
                        success_count += 1

    print("\n" + "=" * 50)
    print(f"处理完成:")
    print(f"总样本数: {total_samples}")
    print(f"成功生成diff: {success_count}")
    print(f"失败数: {total_samples - success_count}")

    # 验证结果
    print("\n验证生成的diff文件...")
    diff_count = 0
    for commit_dir in DATA_PATH.iterdir():
        if commit_dir.is_dir():
            for sample_dir in commit_dir.iterdir():
                if sample_dir.is_dir():
                    diff_file = sample_dir / "method_diff_product.diff"
                    if diff_file.exists():
                        diff_count += 1

    print(f"实际生成的diff文件数: {diff_count}")


if __name__ == "__main__":
    main()