from pathlib import Path
import pandas as pd
import shutil
import os

LOG_DIR = "../identification_results"
project_name = "ta4j"
CSV_PATH = Path(LOG_DIR) / project_name / f"{project_name}_positive" / "batch_results.csv"
DATA_PATH = Path(".") / project_name / "positive_selected" / "bug_fixing"

# 读取CSV文件
df = pd.read_csv(CSV_PATH)

# 确保数据类型为字符串
df['project'] = df['project'].astype(str)
df['commit'] = df['commit'].astype(str)
df['sample_id'] = df['sample_id'].astype(str)
df['predicted_label'] = df['predicted_label'].astype(str)

# 提取predicted_label为"1"的行，获取三元组列表
positive_samples = df[df['predicted_label'] == '1']
triplet_list = list(positive_samples[['project', 'commit', 'sample_id']].itertuples(index=False, name=None))

print(f"找到 {len(triplet_list)} 个positive样本")

# 创建需要保留的样本集合，用于快速查找
keep_samples = set()
for project, commit, sample_id in triplet_list:
    keep_samples.add((str(commit), str(sample_id)))

print(f"需要保留的样本: {len(keep_samples)}")

# 遍历DATA_PATH下的所有commit文件夹
deleted_count = 0
kept_count = 0

if DATA_PATH.exists():
    for commit_dir in DATA_PATH.iterdir():
        if commit_dir.is_dir():
            commit_id = commit_dir.name

            # 遍历commit文件夹下的sample_id文件夹
            for sample_dir in commit_dir.iterdir():
                if sample_dir.is_dir():
                    sample_id = sample_dir.name

                    # 检查这个样本是否需要保留
                    if (commit_id, sample_id) in keep_samples:
                        kept_count += 1
                        print(f"保留: {commit_id}/{sample_id}")
                    else:
                        # 删除不需要的样本
                        try:
                            shutil.rmtree(sample_dir)
                            deleted_count += 1
                            print(f"删除: {commit_id}/{sample_id}")
                        except Exception as e:
                            print(f"删除失败 {commit_id}/{sample_id}: {e}")

            # 检查commit文件夹是否为空，如果为空则删除
            try:
                if not any(commit_dir.iterdir()):
                    commit_dir.rmdir()
                    print(f"删除空的commit文件夹: {commit_id}")
            except Exception as e:
                print(f"删除空文件夹失败 {commit_id}: {e}")

print(f"\n处理完成:")
print(f"保留的样本数: {kept_count}")
print(f"删除的样本数: {deleted_count}")

# 验证结果
remaining_samples = []
if DATA_PATH.exists():
    for commit_dir in DATA_PATH.iterdir():
        if commit_dir.is_dir():
            for sample_dir in commit_dir.iterdir():
                if sample_dir.is_dir():
                    remaining_samples.append((commit_dir.name, sample_dir.name))

print(f"最终剩余样本数: {len(remaining_samples)}")