from update.sample_config.sample_base_info import SAMPLE_BASE_INFO
from update.utils.sample import Sample

sample_base_info = SAMPLE_BASE_INFO()
project_name = sample_base_info.project_name
commitID = sample_base_info.commit_id
sampleID = sample_base_info.sample_id

SAMPLE_BASE_DIR = "./reaccept_test_data"
REPO_BASE_DIR = "./repository"
sample = Sample(SAMPLE_BASE_DIR, REPO_BASE_DIR, project_name, commitID, sampleID)
print(sample.field_aligned )