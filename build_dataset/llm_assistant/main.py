from config.settings import OPENAI_API_KEY, LLM_MODEL, PROMPT_PATH
from llm.openai_llm import get_llm
from core.schema import CodeChangeInput
from core.chains import OutdatedTestChain

import os


def main():
    # Example input paths
    path = r"D:\identification_update\build_dataset\new_new_reviewed_data\geode\under_confirm"
    commit = "e6844f5d33134ddacd7282864034c18bb44f9249"
    path_to_commit = os.path.join(path, commit)
    sample_id = "1"
    path_to_sample = os.path.join(path_to_commit, sample_id)

    path_old_product = os.path.join(path_to_sample, "old_product.java")
    path_new_product = os.path.join(path_to_sample, "new_product.java")
    path_old_test = os.path.join(path_to_sample, "old_test.java")

    prod_before = open(path_old_product, encoding='utf-8').read()
    prod_after = open(path_new_product, encoding='utf-8').read()
    test_func = open(path_old_test, encoding='utf-8').read()

    data = CodeChangeInput(
        prod_before=prod_before,
        prod_after=prod_after,
        test_func=test_func
    )

    llm = get_llm(api_key=OPENAI_API_KEY, model=LLM_MODEL)
    chain = OutdatedTestChain(llm, PROMPT_PATH).as_chain(debug=False)

    result = chain.invoke(data)

    print("Modification Required:", "Yes" if result.needs_update else "No" if result.needs_update is False else "Undetermined")
    print("Reason:\n", result.reason)


if __name__ == "__main__":
    main()

