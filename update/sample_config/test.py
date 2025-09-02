from sample_base_info import SAMPLE_BASE_INFO

if __name__ == "__main__":
    info = SAMPLE_BASE_INFO()

    print("测试提交ID:", info.test_commit_id)
    print("测试包名:", info.test_package)
    print("测试类名:", info.test_classname)