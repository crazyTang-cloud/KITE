from pathlib import Path
import os


class Logger:
    def __init__(self, LOG_BASE_DIR, project_name, commitID, sampleID):
        self.project_name = project_name
        self.commitID = commitID
        self.sampleID = sampleID
        self.log_dir = Path(LOG_BASE_DIR) / project_name / commitID / sampleID
        self.log_file = self.log_dir / "log.txt"
        self.log_file.parent.mkdir(parents=True, exist_ok=True)
        self.round = 0

    def write_log(self, message, title=None):
        """
        写入日志，支持标题和内容分离显示

        Args:
            message (str): 要写入的日志内容
            title (str, optional): 内容的简介/标题
        """
        with open(self.log_file, 'a', encoding='utf-8') as f:
            if title:
                # 写入带标题的格式化日志块
                separator = "=" * 60
                f.write(f"\n{separator}\n")
                f.write(f"Round {self.round} - {title}\n")
                f.write(f"{separator}\n")
                f.write(f"{message}\n")
                f.write(f"{'=' * 60}\n\n")
            else:
                # 简单写入，不带格式化
                f.write(f"Round {self.round}: {message}\n")

    def write_section(self, title, content):
        """
        写入一个完整的段落，使用更明显的分隔符

        Args:
            title (str): 段落标题
            content (str): 段落内容
        """
        with open(self.log_file, 'a', encoding='utf-8') as f:
            f.write(f"\n{'#' * 80}\n")
            f.write(f"# Round {self.round} - {title.upper()}\n")
            f.write(f"{'#' * 80}\n")
            f.write(f"{content}\n")
            f.write(f"{'#' * 80}\n\n")

    def round_increase(self):
        self.round += 1
        with open(self.log_file, 'a', encoding='utf-8') as f:
            f.write(f"\n{'*' * 100}\n")
            f.write(f"{'*' * 40} ROUND {self.round} STARTED {'*' * 40}\n")
            f.write(f"{'*' * 100}\n\n")

    def print_round(self):
        print("Now in round", self.round)