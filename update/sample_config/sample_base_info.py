import json
from pathlib import Path
from dataclasses import dataclass, field
from typing import Optional, Dict, Any
import re

@dataclass
class SAMPLE_BASE_INFO:
    project_name: str = "geode"
    commit_id: str = "5eca6f0393c1a05804a4c4b7f97203ee2ec226a2"
    sample_id: str = "1"
    json_path: Optional[Path] = None
    json_data: Optional[Dict[str, Any]] = field(default=None, init=False, repr=False)

    def __post_init__(self) -> None:
        if self.json_path is None:
            self.json_path = self.build_json_path(self.project_name, self.commit_id, self.sample_id)

        self.json_data = self.load_json(self.json_path)
        self._parse_json()

    # —— 工具方法 —— #
    @staticmethod
    def build_json_path(project_name: str, commit_id: str, sample_id: str) -> Path:
        base = Path(r"D:\identification_update\update\reviewed_data")
        return base / project_name / "positive_selected" / "bug_fixing" / commit_id / sample_id / "setting.json"

    @staticmethod
    def load_json(path: Path) -> Dict[str, Any]:
        with open(path, "r", encoding="utf-8") as f:
            return json.load(f)

    def _parse_json(self) -> None:
        self.parent_commit_id = self.json_data["parent_commit_id"]
        self.test_commit_id = self.json_data["test_commit_id"]
        self.parent_test_commit_id = self.json_data["parent_test_commit_id"]


        pattern = re.compile(r"""
        (?:^|/|\\)src/(?:main|test)/java/        
        (?P<package>(?:[A-Za-z_]\w*(?:[/\\][A-Za-z_]\w*)*)?)  
        [/\\](?P<classname>[A-Za-z_]\w*)          
        \.java$                                  
        """, re.VERBOSE)

        match = pattern.search(self.json_data["test_file_path"])
        if match:
            self.test_package = match.group("package")
            self.test_classname = match.group("classname")
        else:
            raise ValueError(f"Invalid regex match in sample_base_info for test_file_path: {self.json_data['test_file_path']}")


        self.test_file_path = self.json_data["test_file_path"]
        self.test_method_name = self.json_data["test_method_name"]

