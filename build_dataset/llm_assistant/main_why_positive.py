from config.settings import OPENAI_API_KEY, LLM_MODEL, PROMPT_PATH2
from llm.openai_llm import get_llm
from core.schema import CodeChangeInput2
from core.chains import OutdatedTestChain2

import os


def main():
    path = r"D:\reaccept\REACCEPT\identification\data\source\method\class\my_data\extracted_method_pairs_positive_enhanced\geode"
    commit = "1e97dbb6848fa76663a56900ed8a869d749ba9db"
    path_to_commit = os.path.join(path, commit)
    sample_id = "1"
    path_to_sample = os.path.join(path_to_commit, sample_id)

    path_old_product = os.path.join(path_to_sample, "old_product.java")
    path_new_product = os.path.join(path_to_sample, "new_product.java")
    path_old_test = os.path.join(path_to_sample, "old_test.java")
    path_new_test = os.path.join(path_to_sample, "new_test.java")

    prod_before = open(path_old_product).read()
    prod_after = open(path_new_product).read()
    test_func = open(path_old_test).read()
    test_after = open(path_new_test).read()

    data = CodeChangeInput2(
        prod_before=prod_before,
        prod_after=prod_after,
        test_func=test_func,
        test_after=test_after
    )

    llm = get_llm(api_key=OPENAI_API_KEY, model=LLM_MODEL)
    chain = OutdatedTestChain2(llm, PROMPT_PATH2).as_chain(debug=False)

    result = chain.invoke(data)

    print("Modification Required:", "Yes" if result.needs_update else "No" if result.needs_update is False else "Undetermined")
    print("Reason:\n", result.reason)
    print("Nature:\n", result.intention)
    print("Relevance:", "Related" if result.is_related else "Not Related" if result.is_related is False else "Undetermined")


if __name__ == "__main__":
    main()
