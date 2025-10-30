import os

from utils.sample import Sample
from utils.identification_message import IdentificationMessage
from utils.replace_method import replace_test_function_regex
from utils.environment import Environment
from utils.diff_generator import generate_function_diff
from llm.test_updater import TestFunctionUpdater
from llm.test_updater_v2 import TestFunctionUpdaterV2
from sample_config.sample_base_info import SAMPLE_BASE_INFO



SAMPLE_BASE_DIR = "./reviewed_data"
INFO_BASE_DIR = "./identification_results"
REPO_BASE_DIR = "./repository"
LOG_BASE_DIR = "./results"
sample_base_info = SAMPLE_BASE_INFO()
project_name = sample_base_info.project_name
commitID = sample_base_info.commit_id
sampleID = sample_base_info.sample_id

if __name__ == "__main__":
    sample = Sample(SAMPLE_BASE_DIR, REPO_BASE_DIR, project_name, commitID, sampleID)

    # identification_message = IdentificationMessage(INFO_BASE_DIR, project_name, commitID, sampleID)
    #
    # result = JavaStructureAPI.parse_java_structure(sample.file_old_product)
    # # print(result)
    #
    environment = Environment(project_name,REPO_BASE_DIR )
    #
    # updater = TestFunctionUpdater(
    #     api_key=os.getenv('OPENAI_API_KEY'),
    #     model_name="gpt-4o-ca",
    #     temperature=0,
    # )
    #
    # result = updater.update_test_function(
    #     sample.old_product,
    #     sample.new_product,
    #     sample.old_test
    # )
    # print("=== 更新后的测试代码 ===")
    # print(result.updated_test_code)
    # print("\n=== 更新说明 ===")
    # print(result.explanation)
    #


    environment.reset()
    environment.status()
    environment.checkout(sample.parent_commit_id)
    _ = input("已还原生产代码变更前的仓库状态，请前往执行测试用例。\n任务1：执行测试函数，检查生产函数变更前的环境\n任务2：对于产生的.class做Sootup依赖分析\n按任意字符+回车继续...")
    # print(environment.mvn_test_outcome(sample.module_name, sample.test_class, sample.test_method_name))
    # _ = input("检查自动化效果，按任意字符+回车继续...")


    # environment.reset()
    # environment.status()
    # environment.checkout(sample.test_commit_id)
    # _ = input("已还原测试代码变更后的仓库状态，请前往执行测试用例。\n任务1：检查测试函数变更后的环境")
    # print(environment.mvn_test_outcome(sample.module_name, sample.test_class, sample.test_method_name))
    # _ = input("检查自动化效果，按任意字符+回车继续...")


    environment.reset()
    environment.status()
    environment.checkout(sample.commit_id)

    if sample.commit_id == sample.test_commit_id:
        flag = replace_test_function_regex(
            original_function_text=sample.new_test,
            updated_function_text=sample.old_test,
            test_file_path=sample.test_file_path,
            repo_root=REPO_BASE_DIR + "/" + project_name
        )
    _ = input("已还原/模拟生产代码变更后且测试代码未变更的仓库状态，请前往执行测试用例，\n任务1：执行测试函数，收集报错信息(存下来)及报错行号\n按任意字符+回车继续...")
    # print(environment.mvn_test_outcome(sample.module_name, sample.test_class, sample.test_method_name))
    # _ = input("检查自动化效果，按任意字符+回车继续...")

    environment.reset()
    environment.status()
    environment.checkout(sample.parent_commit_id)
    _ = input("已还原生产代码变更前的仓库状态\n任务1：查看报错行号在此刻的行号映射，并执行报错行上下文依赖分析\n按任意字符+回车继续...")
    _ = input("最后，执行fetch_commit_AST_changes获取接口变更信息，test文件的import分析，filter取两种交集，做实验和消融实验。按任意字符+回车继续...")


    # environment.build_module(sample.module_dir)
    # environment.run_test_class(sample.module_dir, sample.test_class)
    # environment.run_test_method(sample.module_dir, sample.test_class, sample.test_method_name)
    #
    # success = replace_test_function_regex(
    #     original_function_text=sample.old_test,
    #     updated_function_text=result.updated_test_code,
    #     test_file_path=sample.test_file_path,
    #     repo_root=REPO_BASE_DIR + "/" + project_name,
    # )
    # print("\n=== 替换结果 ===")
    # if success:
    #     print("测试函数替换成功！")
    # else:
    #     print("测试函数替换失败！")
    #     exit(1)










