from pathlib import Path
import logging

logger = logging.getLogger(__name__)
class ErrorMessage:
    def __init__(self, base_dir:str, project_name:str, commit_id:str, sample_id:str):
        self.project_name = project_name
        self.commit_id = commit_id
        self.sample_id = sample_id
        self.sample_path = Path(base_dir) / project_name / commit_id / sample_id
        self.error_message_path = self.sample_path / "error.txt"
        self.error_message = self.read_content(self.error_message_path)
        self.error_line_dependency = self.sample_path / "ErrorLineDependency.txt"
        self.error_line_dependency_content = self.read_content(self.error_line_dependency)

    def read_content(self, file_path: Path, encoding='utf-8') -> str:
        try:
            return file_path.read_text(encoding=encoding)
        except Exception as e:
            logger.info(f"Failed to read file {file_path}: {e}")
            return ""



