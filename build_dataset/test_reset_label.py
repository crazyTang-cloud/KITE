import os

project_name = "kafka"

negative_root_path = f"./reviewed_data _final_reset_numbers/{project_name}/negative_selected"
positive_root_path = f"./reviewed_data _final_reset_numbers/{project_name}/positive_selected/bug_fixing"

for commit in os.listdir(negative_root_path):
    commit_path = os.path.join(negative_root_path, commit)
    if not os.path.isdir(commit_path):
        print(f"Skipping non-directory: {commit_path}")
        continue

    for sample in os.listdir(commit_path):
        sample_path = os.path.join(commit_path, sample)
        if not os.path.isdir(sample_path):
            print(f"Skipping non-directory: {sample_path}")
            continue
        sample_label_path = os.path.join(sample_path, "label.txt")
        if os.path.exists(sample_label_path):
            with open(sample_label_path, 'r') as f:
                content = f.read().strip()
            if content != "0":
                print(f"excepted negative sample: {sample_path} with label {content}")


for commit in os.listdir(positive_root_path):
    commit_path = os.path.join(positive_root_path, commit)
    if not os.path.isdir(commit_path):
        continue

    for sample in os.listdir(commit_path):
        sample_path = os.path.join(commit_path, sample)
        if not os.path.isdir(sample_path):
            continue
        sample_label_path = os.path.join(sample_path, "label.txt")
        if os.path.exists(sample_label_path):
            with open(sample_label_path, 'r') as f:
                content = f.read().strip()
            if content != "1":
                print(f"excepted positive sample: {sample_path} with label {content}")










