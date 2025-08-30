import re
from core.schema import CodeTestEvaluation

def simple_output_parser(llm_output: str) -> CodeTestEvaluation:
    m = re.search(r"Conclusion[：:]\s*(Modification Required|Modification Not Required)", llm_output, re.IGNORECASE)
    needs_update = m.group(1).lower() == "modification required" if m else None

    m2 = re.search(r"Reason[：:]\s*(.*)", llm_output, re.DOTALL | re.IGNORECASE)
    reason = m2.group(1).strip() if m2 else llm_output.strip()

    return CodeTestEvaluation(needs_update=needs_update, reason=reason)



