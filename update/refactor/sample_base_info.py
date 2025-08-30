import json
from pathlib import Path

class SAMPLE_BASE_INFO:
    def __init__(self, json_path: str):

        self.json_path = Path(json_path)
        self.json_data = None
        self._load_json()

    def _load_json(self) -> None:
        with open(self.json_path, 'r', encoding='utf-8') as f:
            self.json_data = json.load(f)

if __name__ == "__main__":
    sample_setting_path = r"D:\identification_update\update\reviewed_data\biojava\positive_selected\bug_fixing\0f4983ccc4d72289ad6439e8351167b44a39e7e7\1\setting.json"
    sample_base_info = SAMPLE_BASE_INFO(sample_setting_path)
    print(sample_base_info.json_data.get("prod_method_name"))