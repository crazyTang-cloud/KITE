from dataclasses import dataclass

@dataclass
class CodeChangeInput:
    prod_before: str
    prod_after: str
    test_func: str

@dataclass
class CodeTestEvaluation:
    needs_update: bool
    reason: str

@dataclass
class CodeChangeInput2:
    prod_before: str
    prod_after: str
    test_func: str
    test_after: str

@dataclass
class CodeTestEvaluation2:
    needs_update: bool
    reason: str
    intention: str
    is_related: bool

@dataclass
class CodeTestEvaluation3:
    needs_update: bool
    reason: str
    reason2: str
