import os

root_dir = "./reviewed_data/commons-math/positive_selected/bug_fixing"  # 设置你的根目录
for commit_dir in os.listdir(root_dir):
    commit_path = os.path.join(root_dir, commit_dir)
    if not os.path.isdir(commit_path):
        continue

    for sample_dir in os.listdir(commit_path):
        sample_path = os.path.join(commit_path, sample_dir)
        if not os.path.isdir(sample_path):
            continue

        old_product = os.path.join(sample_path, "file_old_product.java")
        new_product = os.path.join(sample_path, "file_diff_product.diff")
        old_test = os.path.join(sample_path, "file_old_test.java")

        if not os.path.exists(old_product):
            print(f"Checking files in sample: {sample_path}")
            print(f"File does not exist: {old_product}")

        if not os.path.exists(new_product):
            print(f"Checking files in sample: {sample_path}")
            print(f"File does not exist: {new_product}")

        if not os.path.exists(old_test):
            print(f"Checking files in sample: {sample_path}")
            print(f"File does not exist: {old_test}")
