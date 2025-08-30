import re
from core.schema import CodeTestEvaluation, CodeTestEvaluation2, CodeTestEvaluation3

def simple_output_parser(llm_output: str) -> CodeTestEvaluation:
    m = re.search(r"Conclusion[：:]\s*(Modification Required|Modification Not Required)", llm_output, re.IGNORECASE)
    needs_update = m.group(1).lower() == "modification required" if m else None

    m2 = re.search(r"Reason[：:]\s*(.*)", llm_output, re.DOTALL | re.IGNORECASE)
    reason = m2.group(1).strip() if m2 else llm_output.strip()

    return CodeTestEvaluation(needs_update=needs_update, reason=reason)


def simple_output_parser2(llm_output: str) -> CodeTestEvaluation2:
    m = re.search(r"Conclusion[：:]\s*(Modification Required|Modification Not Required)", llm_output, re.IGNORECASE)
    needs_update = m.group(1).lower() == "modification required" if m else None

    m2 = re.search(r"Reason[：:]\s*(.*?)(?:\nNature[：:]|\nRelevance[：:]|\Z)", llm_output, re.DOTALL | re.IGNORECASE)
    reason = m2.group(1).strip() if m2 else ""

    m3 = re.search(r"Nature[：:]\s*(.*?)(?:\nRelevance[：:]|\Z)", llm_output, re.DOTALL | re.IGNORECASE)
    intention = m3.group(1).strip() if m3 else ""

    m4 = re.search(r"Relevance[：:]\s*(Related|Not Related)", llm_output, re.IGNORECASE)
    is_related = True if m4 and m4.group(1).lower() == "related" else False if m4 else None

    return CodeTestEvaluation2(needs_update=needs_update, reason=reason, intention=intention, is_related=is_related)


def simple_output_parser3(llm_output: str) -> CodeTestEvaluation3:
    m = re.search(r"Conclusion[：:]\s*(Modification Required|Modification Not Required)", llm_output, re.IGNORECASE)
    needs_update = m.group(1).lower() == "modification required" if m else None

    m2 = re.search(r"Reason[：:]\s*(.*?)(?:\nCause[：:]|\Z)", llm_output, re.DOTALL | re.IGNORECASE)
    reason = m2.group(1).strip() if m2 else ""

    m3 = re.search(r"Cause[：:]\s*(.*)", llm_output, re.DOTALL | re.IGNORECASE)
    reason2 = m3.group(1).strip() if m3 else ""

    return CodeTestEvaluation3(needs_update=needs_update, reason=reason, reason2=reason2)
