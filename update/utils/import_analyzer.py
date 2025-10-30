import javalang
import subprocess
import os
import sys
from typing import Dict, Any, List, Optional, Set
from pathlib import Path

BASE_SEARCH_DIR = str(Path(__file__).resolve().parents[2])
print(BASE_SEARCH_DIR)
if BASE_SEARCH_DIR not in sys.path:
    sys.path.insert(0, BASE_SEARCH_DIR)

from update.sample_config.sample_base_info import SAMPLE_BASE_INFO


class SingleFileJavaImportAnalyzer:
    """Single-file Java commit import difference analyzer - Analyzes import statement changes for specified file"""

    def __init__(self, basedir: str):
        self.repo_path = Path(basedir).resolve()
        if not self._is_git_repo():
            raise ValueError(f"Path {basedir} is not a valid Git repository")

    def _is_git_repo(self) -> bool:
        return (self.repo_path / '.git').exists()

    def _run_git_command(self, command: List[str]) -> str:
        """Execute Git command and return result"""
        try:
            env = os.environ.copy()
            env['LC_ALL'] = 'C.UTF-8'
            env['LANG'] = 'C.UTF-8'

            result = subprocess.run(
                ['git'] + command,
                cwd=self.repo_path,
                capture_output=True,
                text=True,
                encoding='utf-8',
                errors='ignore',
                check=True,
                env=env
            )
            return result.stdout.strip()
        except subprocess.CalledProcessError as e:
            stderr_msg = e.stderr if e.stderr else "Unknown error"
            raise RuntimeError(f"Git command execution failed: {stderr_msg}")
        except UnicodeDecodeError as e:
            return self._run_git_command_fallback(command)

    def _run_git_command_fallback(self, command: List[str]) -> str:
        """Fallback Git command execution method"""
        try:
            result = subprocess.run(
                ['git'] + command,
                cwd=self.repo_path,
                capture_output=True,
                check=True
            )
            for encoding in ['utf-8', 'gbk', 'latin1']:
                try:
                    return result.stdout.decode(encoding).strip()
                except UnicodeDecodeError:
                    continue
            return result.stdout.decode('utf-8', errors='ignore').strip()
        except subprocess.CalledProcessError as e:
            raise RuntimeError(f"Git command execution failed: {e}")

    def analyze_single_file(self, file_path: str, old_commit_id: str, new_commit_id: str,
                            output_dir: str = None) -> str:
        """
        Analyze import statement changes for specified file between two commits

        Args:
            file_path: Relative path of file in repository (e.g., src/main/java/MyClass.java)
            old_commit_id: Old commit ID
            new_commit_id: New commit ID
            output_dir: Output directory, use current directory if None

        Returns:
            Formatted analysis result string
        """
        print(f"Starting analysis of single file import changes...")
        print(f"File path: {file_path}")
        print(f"Old commit: {old_commit_id}")
        print(f"New commit: {new_commit_id}")
        print(f"Repository path: {self.repo_path}")

        # Check if file is a Java file
        if not file_path.endswith('.java'):
            result = f"Error: File {file_path} is not a Java file"
            print(result)
            return result

        # Check if file has changes in this commit
        if not self._is_file_changed(file_path, old_commit_id, new_commit_id):
            result = f"File {file_path} has no changes between commit {old_commit_id} and {new_commit_id}"
            print(result)
            self._save_results(result, "", file_path, old_commit_id, new_commit_id, output_dir)
            return result

        print(f"File indeed has changes, starting import analysis...")

        try:
            # Analyze file changes
            file_analysis = self._analyze_file_changes(file_path, old_commit_id, new_commit_id)

            # Generate complete report
            result_lines = []
            result_lines.append("=" * 80)
            result_lines.append("Single-file JAVA Import Statement Change Analysis Report")
            result_lines.append("=" * 80)
            result_lines.append(f"File: {file_path}")
            result_lines.append(f"Old commit: {old_commit_id}")
            result_lines.append(f"New commit: {new_commit_id}")
            result_lines.append("")
            result_lines.append(file_analysis)

            full_report = '\n'.join(result_lines)

            # Generate simplified report
            simplified_report = self._generate_simplified_report(file_path, old_commit_id, new_commit_id)

            # Save results to file
            self._save_results(full_report, simplified_report, file_path, old_commit_id, new_commit_id, output_dir)

            return full_report

        except Exception as e:
            error_msg = f"Error analyzing file {file_path}: {e}"
            print(error_msg)
            return error_msg

    def _is_file_changed(self, file_path: str, old_commit: str, new_commit: str) -> bool:
        """Check if file has changes between two commits"""
        try:
            changed_files = self._run_git_command([
                'diff', '--name-only', f'{old_commit}..{new_commit}'
            ])

            changed_file_list = [f.strip() for f in changed_files.split('\n') if f.strip()]
            return file_path in changed_file_list
        except Exception as e:
            print(f"Failed to check file change status: {e}")
            return False

    def _get_file_content(self, file_path: str, commit: str) -> Optional[str]:
        """Get file content from specified commit"""
        try:
            content = self._run_git_command(['show', f'{commit}:{file_path}'])
            return content
        except Exception:
            return None

    def _analyze_file_changes(self, file_path: str, old_commit: str, new_commit: str) -> str:
        """Analyze import statement changes in a single file"""
        result_lines = []

        # Get file content
        old_content = self._get_file_content(file_path, old_commit)
        new_content = self._get_file_content(file_path, new_commit)

        # Determine file status
        if old_content is None and new_content is not None:
            result_lines.append("File status: New file")
        elif old_content is not None and new_content is None:
            result_lines.append("File status: Deleted file")
        else:
            result_lines.append("File status: Modified file")

        result_lines.append("")

        # Parse old version
        old_imports = set()
        if old_content:
            old_imports = self._extract_imports(old_content)

        # Parse new version
        new_imports = set()
        if new_content:
            new_imports = self._extract_imports(new_content)

        # Compare differences
        diff_info = self._compare_imports(old_imports, new_imports)

        # Generate change statistics
        result_lines.append("Import statement change statistics:")
        result_lines.append(f"  Added[ADD]: {len(diff_info['added'])} imports")
        result_lines.append(f"  Deleted[DELETE]: {len(diff_info['deleted'])} imports")
        result_lines.append(f"  Unchanged: {len(diff_info['unchanged'])} imports")
        result_lines.append("")

        # Show specific changed imports (only if there are changes)
        if diff_info['added']:
            result_lines.append("Added imports:")
            for import_stmt in sorted(diff_info['added']):
                result_lines.append(f"  + {import_stmt}")
            result_lines.append("")

        if diff_info['deleted']:
            result_lines.append("Deleted imports:")
            for import_stmt in sorted(diff_info['deleted']):
                result_lines.append(f"  - {import_stmt}")
            result_lines.append("")

        # Always generate old version imports (if file exists)
        if old_content is not None:
            result_lines.append("【Old Version Import Statements】")
            result_lines.append("-" * 50)
            if old_imports:
                old_import_list = self._generate_import_list_with_diff(old_imports, diff_info, 'old')
                result_lines.append(old_import_list)
            else:
                result_lines.append("No import statements")
            result_lines.append("")

        # Always generate new version imports (if file exists)
        if new_content is not None:
            result_lines.append("【New Version Import Statements】")
            result_lines.append("-" * 50)
            if new_imports:
                new_import_list = self._generate_import_list_with_diff(new_imports, diff_info, 'new')
                result_lines.append(new_import_list)
            else:
                result_lines.append("No import statements")

        return '\n'.join(result_lines)

    def _generate_simplified_report(self, file_path: str, old_commit: str, new_commit: str) -> str:
        """Generate simplified report, showing only changed imports"""
        try:
            # Get file content
            old_content = self._get_file_content(file_path, old_commit)
            new_content = self._get_file_content(file_path, new_commit)

            # Extract imports
            old_imports = set()
            if old_content:
                old_imports = self._extract_imports(old_content)

            new_imports = set()
            if new_content:
                new_imports = self._extract_imports(new_content)

            # Compare differences
            diff_info = self._compare_imports(old_imports, new_imports)

            # If no changes, return simple description
            if not (diff_info['added'] or diff_info['deleted']):
                return f"File {file_path} has no import statement changes"

            # Build simplified report
            lines = []
            lines.append("=" * 60)
            lines.append("Simplified Import Changes Report")
            lines.append("=" * 60)
            lines.append(f"File: {file_path}")

            # Determine file status
            if old_content is None and new_content is not None:
                lines.append("Status: New file")
            elif old_content is not None and new_content is None:
                lines.append("Status: Deleted file")
            else:
                lines.append("Status: Modified file")

            lines.append("")

            # Change statistics
            lines.append("Import change statistics:")
            lines.append(f"  Added[ADD]: {len(diff_info['added'])} imports")
            lines.append(f"  Deleted[DELETE]: {len(diff_info['deleted'])} imports")
            lines.append("")

            # Show change details
            if diff_info['added']:
                lines.append("Added imports:")
                for import_stmt in sorted(diff_info['added']):
                    lines.append(f"  + {import_stmt}")
                lines.append("")

            if diff_info['deleted']:
                lines.append("Deleted imports:")
                for import_stmt in sorted(diff_info['deleted']):
                    lines.append(f"  - {import_stmt}")

            return '\n'.join(lines)

        except Exception as e:
            return f"Failed to generate simplified report: {e}"

    def _extract_imports(self, content: str) -> Set[str]:
        """Extract import statements from Java content"""
        imports = set()
        try:
            tree = javalang.parse.parse(content)
            if tree.imports:
                for imp in tree.imports:
                    if imp.static:
                        imports.add(f"static {imp.path}")
                    else:
                        imports.add(imp.path)
        except Exception as e:
            print(f"Warning: Failed to parse Java file for imports: {e}")
            # Fallback to regex-based parsing
            imports = self._extract_imports_regex(content)

        return imports

    def _extract_imports_regex(self, content: str) -> Set[str]:
        """Fallback method to extract imports using regex"""
        import re
        imports = set()

        # Match import statements
        import_pattern = r'^\s*import\s+(static\s+)?([a-zA-Z_$][a-zA-Z\d_$]*(?:\.[a-zA-Z_$][a-zA-Z\d_$]*)*(?:\.\*)?);\s*$'

        for line in content.split('\n'):
            match = re.match(import_pattern, line)
            if match:
                static_part = match.group(1)
                import_path = match.group(2)
                if static_part:
                    imports.add(f"static {import_path}")
                else:
                    imports.add(import_path)

        return imports

    def _compare_imports(self, old_imports: Set[str], new_imports: Set[str]) -> Dict[str, Set[str]]:
        """Compare import statements between two versions"""
        result = {
            'added': set(),  # Added imports
            'deleted': set(),  # Deleted imports
            'unchanged': set()  # Unchanged imports
        }

        # Calculate differences
        result['unchanged'] = old_imports & new_imports
        result['deleted'] = old_imports - new_imports
        result['added'] = new_imports - old_imports

        return result

    def _generate_import_list_with_diff(self, imports: Set[str], diff_info: Dict[str, Set[str]], version: str) -> str:
        """Generate import list with difference annotations"""
        if not imports:
            return "No import statements"

        lines = []

        # Group imports by type (static vs regular)
        static_imports = sorted([imp for imp in imports if imp.startswith('static ')])
        regular_imports = sorted([imp for imp in imports if not imp.startswith('static ')])

        if static_imports:
            lines.append("Static imports:")
            for import_stmt in static_imports:
                diff_marker = self._get_import_diff_marker(import_stmt, diff_info, version)
                lines.append(f"  import {import_stmt};{diff_marker}")
            lines.append("")

        if regular_imports:
            lines.append("Regular imports:")
            for import_stmt in regular_imports:
                diff_marker = self._get_import_diff_marker(import_stmt, diff_info, version)
                lines.append(f"  import {import_stmt};{diff_marker}")

        return '\n'.join(lines)

    def _get_import_diff_marker(self, import_stmt: str, diff_info: Dict[str, Set[str]], version: str) -> str:
        """Get difference marker for import statement"""
        if import_stmt in diff_info['deleted']:
            return " [DELETE]"
        elif import_stmt in diff_info['added']:
            return " [ADD]"
        else:
            return ""

    def _get_project_name(self) -> str:
        """Get project name from repository path"""
        return self.repo_path.name

    def _extract_class_name_from_path(self, file_path: str) -> str:
        """Extract class name from file path"""
        filename = os.path.basename(file_path)
        if filename.endswith('.java'):
            return filename[:-5]  # Remove .java
        return filename

    def _save_results(self, full_report: str, simplified_report: str, file_path: str,
                      old_commit: str, new_commit: str, output_dir: str = None):
        """Save analysis results to file"""
        try:
            # Determine output directory
            if output_dir is None:
                output_dir = os.getcwd()
            else:
                os.makedirs(output_dir, exist_ok=True)

            # Generate filename
            base_filename = "TEST_IMPORT_CHANGES"

            # Save full report
            full_report_path = os.path.join(output_dir, f"{base_filename}_full.txt")
            with open(full_report_path, 'w', encoding='utf-8') as f:
                f.write(full_report)
            print(f"Full import analysis report saved to: {full_report_path}")

            # Save simplified report
            if simplified_report.strip():
                simplified_report_path = os.path.join(output_dir, f"{base_filename}_simplified.txt")
                with open(simplified_report_path, 'w', encoding='utf-8') as f:
                    f.write(simplified_report)
                print(f"Simplified import report saved to: {simplified_report_path}")

        except Exception as e:
            print(f"Error saving result files: {e}")


# New single file import analysis function
def analyze_single_java_file_import_diff(basedir: str, file_path: str, old_commit_id: str, new_commit_id: str,
                                         output_dir: str = None) -> str:
    """
    Analyze import statement changes for specified Java file between two commits

    Args:
        basedir: Local path of Git repository
        file_path: Relative path of file in repository (e.g., src/main/java/MyClass.java)
        old_commit_id: Old commit ID
        new_commit_id: New commit ID
        output_dir: Output directory (optional, defaults to current directory)

    Returns:
        Analysis result string
    """
    try:
        analyzer = SingleFileJavaImportAnalyzer(basedir)
        return analyzer.analyze_single_file(file_path, old_commit_id, new_commit_id, output_dir)
    except Exception as e:
        return f"Import analysis failed: {e}"


# Usage example
if __name__ == "__main__":
    # Example usage
    sample_base_info = SAMPLE_BASE_INFO()
    project_name = sample_base_info.project_name
    basedir = rf"{sample_base_info.project_base}\update\repository\{project_name}"
    file_path = sample_base_info.test_file_path  # Test path
    old_commit = sample_base_info.parent_test_commit_id  # Old test commit ID
    new_commit = sample_base_info.test_commit_id  # New test commit ID
    sample_commit = sample_base_info.commit_id # Sample commit ID for output directory
    sample_id = sample_base_info.sample_id

    # Can specify output directory, or set to None to use current directory
    output_directory = rf"{sample_base_info.project_base}\update\utils\file_import_changes\{project_name}\{sample_commit}\{sample_id}"

    result = analyze_single_java_file_import_diff(basedir, file_path, old_commit, new_commit, output_directory)
    print(result)