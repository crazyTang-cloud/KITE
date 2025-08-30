from dataclasses import dataclass

@dataclass
class CodeChangeInput:
    prod_before: str
    prod_after: str
    test_func: str

@dataclass
class CodeChangeInput_New:
    prod_before: str
    prod_after: str
    test_func: str
    field_aligned: str

@dataclass
class CodeTestEvaluation:
    needs_update: bool
    reason: str



