import os
from sklearn.metrics import cohen_kappa_score

project_list = [
    "biojava",
    "cactoos",
    "commons-collections",
    "commons-compress",
    "commons-configuration",
    "commons-lang",
    "commons-math",
    "dubbo",
    "flink",
    "geode",
    "httpcomponents-client",
    "james-project",
    "kafka",
    "mockito",
    "ta4j"
]
# project_list = ["ta4j"]

dir_list = ["negative_selected","positive_selected/bug_fixing"]

base_dir = "./reviewed_data _Zhang"
kappa_list = []

for project in project_list:
    for dir_name in dir_list:
        dir_path = os.path.join(base_dir, project, dir_name)
        if not os.path.exists(dir_path):
            print(f"目录不存在: {dir_path}")
            continue

        # 获取所有commit目录
        commit_dirs = [d for d in os.listdir(dir_path) if os.path.isdir(os.path.join(dir_path, d))]

        for commit in commit_dirs:
            commit_path = os.path.join(dir_path, commit)
            if not os.path.isdir(commit_path):
                print("不是目录:", commit_path)
                continue

            # 获取所有sample_id目录
            sample_dirs = [d for d in os.listdir(commit_path) if os.path.isdir(os.path.join(commit_path, d))]

            for sample_id in sample_dirs:
                sample_path = os.path.join(commit_path, sample_id)
                if not os.path.isdir(sample_path):
                    print("不是目录:", sample_path)
                    continue

                label_path = os.path.join(sample_path, "label.txt")
                if not os.path.exists(label_path):
                    print(f"标签文件不存在: {label_path}")
                    continue
                with open(label_path, 'r', encoding='utf-8') as f:
                    label = int(f.read().strip())
                    kappa_list.append(label)


base_dir_2 = "./reviewed_data _Tian_aligned"
kappa_list_2 = []

for project in project_list:
    for dir_name in dir_list:
        dir_path = os.path.join(base_dir_2, project, dir_name)
        if not os.path.exists(dir_path):
            print(f"目录不存在: {dir_path}")
            continue

        # 获取所有commit目录
        commit_dirs = [d for d in os.listdir(dir_path) if os.path.isdir(os.path.join(dir_path, d))]

        for commit in commit_dirs:
            commit_path = os.path.join(dir_path, commit)
            if not os.path.isdir(commit_path):
                print("不是目录:", commit_path)
                continue

            # 获取所有sample_id目录
            sample_dirs = [d for d in os.listdir(commit_path) if os.path.isdir(os.path.join(commit_path, d))]

            for sample_id in sample_dirs:
                sample_path = os.path.join(commit_path, sample_id)
                if not os.path.isdir(sample_path):
                    print("不是目录:", sample_path)
                    continue

                label_path = os.path.join(sample_path, "label.txt")
                if not os.path.exists(label_path):
                    print(f"标签文件不存在: {label_path}")
                    continue
                with open(label_path, 'r', encoding='utf-8') as f:
                    label = int(f.read().strip())
                    kappa_list_2.append(label)


kappa = cohen_kappa_score(kappa_list, kappa_list_2)
print("Kappa值:", kappa)
