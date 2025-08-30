from config.settings import OPENAI_API_KEY, LLM_MODEL, PROMPT_PATH3
from llm.openai_llm import get_llm
from core.schema import CodeChangeInput
from core.chains import OutdatedTestChain2
from core.chains import OutdatedTestChain3

import os


def main():
    # 假设你有这些输入
    path = r"D:\reaccept\REACCEPT\identification\data\source\method\class\my_data\extracted_method_pairs_negative_enhanced\commons-collections"
    commit = "0ba5e75432717181296459b9bdc98f9cc3cb2c7d"
    # commit = os.listdir(path)[0]main.py
    path_to_commit = os.path.join(path, commit)
    sample_id = "1"
    # sample_id = os.listdir(path_to_commit)[0]
    path_to_sample = os.path.join(path_to_commit, sample_id)

    path_old_product = os.path.join(path_to_sample, "old_product.java")
    path_new_product = os.path.join(path_to_sample, "new_product.java")
    path_old_test = os.path.join(path_to_sample, "old_test.java")


    prod_before = open(path_old_product).read()
    prod_after = open(path_new_product).read()
    test_func = open(path_old_test).read()
    # test_after = open(path_new_test).read()

    data = CodeChangeInput(
        prod_before=prod_before,
        prod_after=prod_after,
        test_func=test_func,
    )

    llm = get_llm(api_key=OPENAI_API_KEY, model=LLM_MODEL)
    chain = OutdatedTestChain3(llm, PROMPT_PATH3).as_chain(debug=False)

    result = chain.invoke(data)
    print("Modification Required:", "Yes" if result.needs_update else "No" if result.needs_update is False else "Undetermined")
    print("reason：\n", result.reason)
    print("reason2：\n", result.reason2)


if __name__ == "__main__":
    main()
