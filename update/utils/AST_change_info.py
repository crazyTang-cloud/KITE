from pathlib import Path
import logging
import re
import sys


BASE_SEARCH_DIR = str(Path(__file__).resolve().parents[2])
print(BASE_SEARCH_DIR)
if BASE_SEARCH_DIR not in sys.path:
    sys.path.insert(0, BASE_SEARCH_DIR)

from update.sample_config.sample_base_info import SAMPLE_BASE_INFO

logger = logging.getLogger(__name__)
class ASTChangeAnalysis:
    def __init__(self, base_dir:str, project_name:str, commit_id:str, sample_id:str, flag:bool=True):
        self.project_name = project_name
        self.commit_id = commit_id
        self.sample_id = sample_id
        self.sample_path = Path(base_dir) / project_name / commit_id / sample_id
        if flag:
            self.change_analysis_path = self.sample_path / "accessible_analysis.txt"
        else:
            self.change_analysis_path = self.sample_path / "dependency_analysis.txt"
        self.change_analysis = self.read_content(self.change_analysis_path)
        # self.imports_analysis_path = Path(rf"{SAMPLE_BASE_INFO.project_base}\update\utils\file_import_changes") / project_name / commit_id / sample_id / "TEST_IMPORT_CHANGES_full.txt"
        self.imports_analysis = self.extract_old_version_imports(self.read_content(self.imports_analysis_path))
        # self.imports_analysis = self.read_content(self.imports_analysis_path)

    def read_content(self, file_path: Path, encoding='utf-8') -> str:
        try:
            return file_path.read_text(encoding=encoding)
        except Exception as e:
            logger.error(f"Failed to read file {file_path}: {e}")

    def extract_old_version_imports(self, text):
        pattern = r'【Old Version Import Statements】[\s\S]*?--+([\s\S]*?)【New Version Import Statements】'

        match = re.search(pattern, text)

        if match:
            content = match.group(1).strip()

            content = re.sub(r'\s*\[DELETE\]', '', content)

            return content
        else:
            return ""