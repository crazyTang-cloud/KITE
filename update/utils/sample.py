from pathlib import Path
import logging
import os

logger = logging.getLogger(__name__)

class Sample:
    def __init__(self, base_dir:str,repo_base:str, project_name:str, commit_id:str, sample_id:str):
        self.base_dir = Path(base_dir)
        self.repo_base = repo_base
        self.project_name = project_name
        self.commit_id = commit_id
        self.sample_id = sample_id
        # for out dataset
        self.sample_path = self.base_dir / project_name /"positive_selected" / "bug_fixing"/ commit_id / sample_id
        # for reaccept dataset
        # self.sample_path = self.base_dir / project_name / commit_id / sample_id
        self.check_data_exist()
        self.old_product = self.read_content(self.sample_path / "old_product.java")
        self.new_product = self.read_content(self.sample_path / "new_product.java")
        self.old_test = self.read_content(self.sample_path / "old_test.java")
        self.new_test = self.read_content(self.sample_path / "new_test.java")
        self.field_aligned = self.read_content(self.sample_path / "field_aligned.txt")
        self.file_prodiff = self.read_content(self.sample_path / "file_diff_product.diff")
        self.file_old_product = self.read_content(self.sample_path / "file_old_product.java")
        self.file_old_test = self.read_content(self.sample_path / "file_old_test.java")
        self.parent_commit_id,self.test_commit_id, self.parent_test_commit_id,self.prod_file_path, self.test_file_path, self.test_method_name = self.parse_settings(self.sample_path / "setting.json")
        self.module_name, self.test_class = self.parse_test_file(self.test_file_path) # ta4j-core   # org.cactoos.list.ImmutableTest
        self.module_dir = Path(repo_base) / project_name / self.module_name     # repo_base/ta4j/ta4j-core
        self.method_diff_product = self.read_content(self.sample_path / "method_diff_product.diff")


    @property
    def path(self):
        """获取样本路径"""
        return self.sample_path

    def exists(self) -> bool:
        """检查样本目录是否存在"""
        return self.sample_path.exists() and self.sample_path.is_dir()

    def read_content(self, file_path : Path , encoding='utf-8') -> str:
        if not file_path.exists():
            logger.warning(f"File does not exist in this sample: {file_path}")
            return ""
        try:
            return file_path.read_text(encoding=encoding)
        except Exception as e:
            logger.error(f"Failed to read file {file_path}: {e}")

    def check_data_exist(self):
        required_files = [
            self.sample_path / "old_product.java",
            self.sample_path / "new_product.java",
            self.sample_path / "old_test.java",
            self.sample_path / "new_test.java" ,
            self.sample_path / "setting.json",
        ]

        for file in required_files:
            if not file.exists():
                logger.error(f"Required file does not exist: {file} in sample {self.sample_path}")
                raise FileNotFoundError(f"Missing required file: {file}")

    def parse_settings(self, settings_path: Path) -> tuple:
        try:
            import json
            with settings_path.open(encoding='utf-8') as f:
                settings = json.load(f)
            return settings.get("parent_commit_id"),settings.get("test_commit_id"), settings.get("parent_test_commit_id"),settings.get("prod_file_path"), settings.get("test_file_path"),settings.get("test_method_name")
        except Exception as e:
            logger.error(f"Failed to parse settings file {settings_path}: {e}")
            raise ValueError(f"Invalid settings file: {settings_path}") from e

    def parse_test_file(self,test_file_path):

        path_norm = test_file_path.replace('\\', '/')
        parts = path_norm.split('/')
        try:
            idx = parts.index('src')
            if idx == 0:
                module_dir = '.'
            else:
                module_dir = '/'.join(parts[:idx])
            test_class_path = '/'.join(parts[idx + 3:])
            if test_class_path.endswith('.java'):
                test_class_path = test_class_path[:-5]
            test_class = test_class_path.replace('/', '.')
            return module_dir, test_class
        except ValueError:
            raise ValueError('Invalid path format: src directory not found')

