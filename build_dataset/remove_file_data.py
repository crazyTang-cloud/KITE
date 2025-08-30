import os

root_dir = "./reviewed_data/commons-math/negative_selected"  # 设置你的根目录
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
        masked_test_diff = os.path.join(sample_path, "masked_test_diff.diff")

        if os.path.exists(old_product):
            print(f"Removing file: {old_product}")
            os.remove(old_product)

        if os.path.exists(new_product):
            print(f"Removing file: {new_product}")
            os.remove(new_product)

        if os.path.exists(old_test):
            print(f"Removing file: {old_test}")
            os.remove(old_test)
        if os.path.exists(masked_test_diff):
            print(f"Removing file: {masked_test_diff}")
            os.remove(masked_test_diff)