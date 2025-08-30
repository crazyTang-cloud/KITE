from langchain.prompts import PromptTemplate
from core.schema import CodeChangeInput_New
from core.eval_parser import simple_output_parser

class OutdatedTestChain:
    def __init__(self, llm, prompt_path: str):
        with open(prompt_path, "r", encoding="utf-8") as f:
            self.prompt_template = PromptTemplate.from_template(f.read())
        self.llm = llm

    def as_chain(self, debug: bool = False):
        # 输入结构 -> prompt填充 -> llm -> 结构化解析
        def input_mapper(inputs: CodeChangeInput_New) -> dict:
            return {
                "prod_before": inputs.prod_before,
                "prod_after": inputs.prod_after,
                "test_func": inputs.test_func,
                "field_aligned": inputs.field_aligned
            }

        def debug_printer(x):
            if debug:
                print("\n=== Prompt to LLM ===\n", x, "\n====================\n")
            return x

        # 3. 串起来，注意加了 debug_printer
        return (
            input_mapper
            | self.prompt_template
            | debug_printer      # 就在这里插入
            | self.llm
            | (lambda x: simple_output_parser(x.content))
        )


