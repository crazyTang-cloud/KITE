import os
import subprocess
import sys
from pathlib import Path

BASE_SEARCH_DIR = str(Path(__file__).resolve().parents[2])
if BASE_SEARCH_DIR not in sys.path:
    sys.path.insert(0, BASE_SEARCH_DIR)

from update.sample_config.sample_base_info import SAMPLE_BASE_INFO
from update.utils.sample import Sample

# 把路径切换到D:\identification_update\update\Sootup-analyzer下
os.chdir(r"D:\identification_update\update\Sootup-analyzer")
sample_base_info = SAMPLE_BASE_INFO()

# for our dataset
base_dir = r"D:\identification_update\update\reviewed_data"

# for reaccept dataset
# base_dir = r"D:\identification_update\update\reaccept_test_data"

sample = Sample(base_dir, r"D:\identification_update\update\repository", sample_base_info.project_name, sample_base_info.commit_id, sample_base_info.sample_id)

command = "java -jar target/method-dependency-analyzer-1.0.0.jar"
project_name = sample_base_info.project_name
commitID = sample_base_info.commit_id
sampleID = sample_base_info.sample_id
repo_path = sample.repo_base + "\\" + project_name
src_target_path = sample.module_name + "/target/classes"
test_target_path = sample.module_name + "/target/test-classes"
test_class_in_package = sample_base_info.test_package + "/" + sample_base_info.test_classname
test_method = sample.test_method_name
param = ""
output_dir = "result"

# 打开命令行执行命令，并得知是否执行成功
full_command = " ".join([command, project_name, commitID, sampleID, repo_path, src_target_path, test_target_path, test_class_in_package, test_method, f'"{param}"', output_dir])
print("Executing command:", full_command)

result = subprocess.run(full_command, shell=True, capture_output=True, text=True)

if result.returncode == 0:
    print("Command executed successfully.")
else:
    print(f"Command failed with exit code {result.returncode}")
    print("Error Output:", result.stderr)
    print("Standard Output:", result.stdout)









