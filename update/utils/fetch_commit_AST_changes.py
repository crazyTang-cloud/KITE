import sys

import javalang
import subprocess
import os
from typing import Dict, Any, List, Optional, Set
from pathlib import Path


BASE_SEARCH_DIR = str(Path(__file__).resolve().parents[2])
print(BASE_SEARCH_DIR)
if BASE_SEARCH_DIR not in sys.path:
    sys.path.insert(0, BASE_SEARCH_DIR)

from update.sample_config.sample_base_info import SAMPLE_BASE_INFO


class SimplifiedJavaCommitAnalyzer:
    """Simplified Java commit difference analyzer - Uses only ADD/DELETE markers, maintains text output"""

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

    def analyze_commits(self, old_commit_id: str, new_commit_id: str, output_dir: str = None) -> str:
        """
        Analyze Java file changes between two commits, return text format results and save to file

        Args:
            old_commit_id: Old commit ID
            new_commit_id: New commit ID
            output_dir: Output directory, use current directory if None

        Returns:
            Formatted analysis result string
        """
        print(f"Starting commit difference analysis...")
        print(f"Old commit: {old_commit_id}")
        print(f"New commit: {new_commit_id}")
        print(f"Repository path: {self.repo_path}")

        # Get changed Java files
        changed_files = self._get_changed_java_files(old_commit_id, new_commit_id)

        if not changed_files:
            result = f"No Java file changes found between commit {old_commit_id} and {new_commit_id}"
            self._save_results(result, "", old_commit_id, new_commit_id, output_dir)
            return result

        print(f"Found {len(changed_files)} Java files with changes")

        # Analyze changes for each file
        result_lines = []
        result_lines.append("=" * 80)
        result_lines.append("JAVA FILE COMMIT DIFFERENCE ANALYSIS REPORT")
        result_lines.append("=" * 80)
        result_lines.append(f"Old commit: {old_commit_id}")
        result_lines.append(f"New commit: {new_commit_id}")
        result_lines.append(f"Scanned file count: {len(changed_files)}")
        result_lines.append("")

        # Store content for simplified report
        simplified_report_lines = []
        simplified_report_lines.append("=" * 80)
        simplified_report_lines.append("JAVA FILE CHANGE AST NODE SIMPLIFIED REPORT")
        simplified_report_lines.append("=" * 80)
        simplified_report_lines.append(f"Old commit: {old_commit_id}")
        simplified_report_lines.append(f"New commit: {new_commit_id}")
        simplified_report_lines.append("")

        files_with_changes = 0

        for i, file_path in enumerate(changed_files, 1):
            print(f"Analyzing file {i}/{len(changed_files)}: {file_path}")

            try:
                file_analysis = self._analyze_single_file(file_path, old_commit_id, new_commit_id)

                # Check if there are AST changes
                if self._has_ast_changes(file_analysis):
                    result_lines.append(file_analysis)
                    result_lines.append("")

                    # Extract simplified report for changed nodes
                    simplified_content = self._extract_simplified_report(file_path, old_commit_id, new_commit_id)
                    if simplified_content:
                        simplified_report_lines.append(simplified_content)
                        simplified_report_lines.append("")

                    files_with_changes += 1
                    print(f"  ✓ File has AST changes, added to results")
                else:
                    print(f"  - File has no AST structural changes, skipped")

            except Exception as e:
                print(f"Error analyzing file {file_path}: {e}")
                error_msg = f"File {file_path} analysis failed: {e}"
                result_lines.append(error_msg)
                result_lines.append("")
                simplified_report_lines.append(error_msg)
                simplified_report_lines.append("")
                files_with_changes += 1

        # Update title with actual changed file count
        title_index = 2  # Index of "JAVA FILE COMMIT DIFFERENCE ANALYSIS REPORT"
        result_lines.insert(title_index + 4, f"Files with AST changes: {files_with_changes}")
        simplified_report_lines.insert(title_index + 3, f"Files with AST changes: {files_with_changes}")
        simplified_report_lines.insert(title_index + 4, "")

        if files_with_changes == 0:
            no_changes_msg = "No AST structural changes found in any Java files."
            result_lines.append(no_changes_msg)
            simplified_report_lines.append(no_changes_msg)

        # Generate final report
        full_report = '\n'.join(result_lines)
        simplified_report = '\n'.join(simplified_report_lines)

        # Save results to file
        self._save_results(full_report, simplified_report, old_commit_id, new_commit_id, output_dir)

        return full_report

    def _extract_simplified_report(self, file_path: str, old_commit: str, new_commit: str) -> str:
        """Extract simplified report content, only including source info and changed AST nodes"""
        try:
            # Get file content
            old_content = self._get_file_content(file_path, old_commit)
            new_content = self._get_file_content(file_path, new_commit)

            # Parse files
            old_analysis = None
            if old_content:
                old_analysis = self._parse_java_content(old_content)

            new_analysis = None
            if new_content:
                new_analysis = self._parse_java_content(new_content)

            # Compare differences
            diff_info = self._compare_versions_simple(old_analysis, new_analysis)

            # If no changes, return empty
            if not (diff_info['added'] or diff_info['deleted']):
                return ""

            # Build simplified report
            lines = []
            lines.append("=" * 60)
            lines.append(f"File: {file_path}")
            lines.append("=" * 60)

            # Determine file status
            if old_content is None and new_content is not None:
                lines.append("Status: New file")
            elif old_content is not None and new_content is None:
                lines.append("Status: Deleted file")
            else:
                lines.append("Status: Modified file")

            # Add source information (package or class info)
            if new_analysis and not new_analysis.get('error'):
                if new_analysis.get('package'):
                    lines.append(f"Package: {new_analysis['package']}")
                if new_analysis.get('class'):
                    class_info = new_analysis['class']
                    lines.append(f"Class: {class_info.get('name', 'Unknown')}")
            elif old_analysis and not old_analysis.get('error'):
                if old_analysis.get('package'):
                    lines.append(f"Package: {old_analysis['package']}")
                if old_analysis.get('class'):
                    class_info = old_analysis['class']
                    lines.append(f"Class: {class_info.get('name', 'Unknown')}")

            lines.append("")

            # Change statistics
            lines.append("Change statistics:")
            lines.append(f"  Added[ADD]: {len(diff_info['added'])} members")
            lines.append(f"  Deleted[DELETE]: {len(diff_info['deleted'])} members")
            lines.append("")

            # Only list changed nodes
            changed_signatures = diff_info['added'] | diff_info['deleted']

            if changed_signatures:
                lines.append("Changed AST nodes:")

                # Get member information from new or old version
                all_members = {}
                if new_analysis and not new_analysis.get('error'):
                    all_members.update(self._extract_detailed_members(new_analysis))
                if old_analysis and not old_analysis.get('error'):
                    all_members.update(self._extract_detailed_members(old_analysis))

                # Display changed members grouped by type
                for member_type in ['field', 'constructor', 'method']:
                    type_changes = []
                    for signature in changed_signatures:
                        member = all_members.get(signature)
                        if member and member.get('type') == member_type:
                            diff_marker = self._get_simple_diff_marker_for_signature(signature, diff_info)
                            type_changes.append(f"    {signature}{diff_marker}")

                    if type_changes:
                        type_name = member_type.upper() + "S:"
                        lines.append(f"  {type_name}")
                        lines.extend(type_changes)

            return '\n'.join(lines)

        except Exception as e:
            return f"File {file_path} simplified report generation failed: {e}"

    def _get_simple_diff_marker_for_signature(self, signature: str, diff_info: Dict[str, Set[str]]) -> str:
        """Get difference marker for specified signature - use square brackets to avoid confusion with code"""
        if signature in diff_info['deleted']:
            return " [DELETE]"
        elif signature in diff_info['added']:
            return " [ADD]"
        else:
            return ""

    def _get_project_name(self) -> str:
        """Get project name from repository path"""
        return self.repo_path.name

    def _save_results(self, full_report: str, simplified_report: str, old_commit: str, new_commit: str,
                      output_dir: str = None):
        """Save analysis results to file"""
        try:
            # Determine output directory
            if output_dir is None:
                output_dir = os.getcwd()
            else:
                os.makedirs(output_dir, exist_ok=True)



            base_filename = "AST"

            # Save full report
            full_report_path = os.path.join(output_dir, f"{base_filename}_full.txt")
            with open(full_report_path, 'w', encoding='utf-8') as f:
                f.write(full_report)
            print(f"Full analysis report saved to: {full_report_path}")

            # Save simplified report
            if simplified_report.strip():
                simplified_report_path = os.path.join(output_dir, f"{base_filename}_changes_only.txt")
                with open(simplified_report_path, 'w', encoding='utf-8') as f:
                    f.write(simplified_report)
                print(f"Changed nodes simplified report saved to: {simplified_report_path}")
            else:
                print("No changed nodes, skipping simplified report save")

        except Exception as e:
            print(f"Error saving result files: {e}")

    def _get_changed_java_files(self, old_commit: str, new_commit: str) -> List[str]:
        """Get list of changed Java files"""
        try:
            changed_files = self._run_git_command([
                'diff', '--name-only', f'{old_commit}..{new_commit}'
            ])

            java_files = []
            for file_path in changed_files.split('\n'):
                if file_path.strip() and file_path.endswith('.java'):
                    java_files.append(file_path.strip())

            return java_files
        except Exception as e:
            print(f"Failed to get changed files list: {e}")
            return []

    def _get_file_content(self, file_path: str, commit: str) -> Optional[str]:
        """Get file content from specified commit"""
        try:
            content = self._run_git_command(['show', f'{commit}:{file_path}'])
            return content
        except Exception:
            return None

    def _analyze_single_file(self, file_path: str, old_commit: str, new_commit: str) -> str:
        """Analyze changes in a single file"""
        result_lines = []
        result_lines.append("=" * 60)
        result_lines.append(f"File: {file_path}")
        result_lines.append("=" * 60)

        # Get file content
        old_content = self._get_file_content(file_path, old_commit)
        new_content = self._get_file_content(file_path, new_commit)

        # Determine file status
        if old_content is None and new_content is not None:
            result_lines.append("Status: New file")
        elif old_content is not None and new_content is None:
            result_lines.append("Status: Deleted file")
        else:
            result_lines.append("Status: Modified file")

        result_lines.append("")

        # Parse old version
        old_analysis = None
        if old_content:
            old_analysis = self._parse_java_content(old_content)

        # Parse new version
        new_analysis = None
        if new_content:
            new_analysis = self._parse_java_content(new_content)

        # Compare differences - simplified difference detection logic
        diff_info = self._compare_versions_simple(old_analysis, new_analysis)

        # Generate change statistics
        if diff_info['added'] or diff_info['deleted']:
            result_lines.append("Change statistics:")
            result_lines.append(f"  Added[ADD]: {len(diff_info['added'])} members")
            result_lines.append(f"  Deleted[DELETE]: {len(diff_info['deleted'])} members")
            result_lines.append("")

        # Generate old version AST (if exists)
        if old_content and old_analysis:
            result_lines.append("【Old Version AST Structure】")
            result_lines.append("-" * 40)
            old_ast = self._generate_ast_with_diff(old_analysis, diff_info, 'old')
            result_lines.append(old_ast)
            result_lines.append("")

        # Generate new version AST (if exists)
        if new_content and new_analysis:
            result_lines.append("【New Version AST Structure】")
            result_lines.append("-" * 40)
            new_ast = self._generate_ast_with_diff(new_analysis, diff_info, 'new')
            result_lines.append(new_ast)

        # Store change information for later judgment
        self._current_file_diff = diff_info

        return '\n'.join(result_lines)

    def _parse_java_content(self, content: str) -> Optional[Dict[str, Any]]:
        """Parse Java content to generate AST information"""
        try:
            analyzer = JavaLangAnalyzer()
            return analyzer.parse_content(content)
        except Exception as e:
            print(f"Failed to parse Java content: {e}")
            return None

    def _compare_versions_simple(self, old_analysis: Optional[Dict],
                                 new_analysis: Optional[Dict]) -> Dict[str, Set[str]]:
        """Simplified version comparison, only distinguishing ADD/DELETE"""
        result = {
            'added': set(),  # Added members
            'deleted': set(),  # Deleted members
            'unchanged': set()  # Unchanged members
        }

        if not old_analysis and not new_analysis:
            return result

        if not old_analysis:
            # New file, all members are added
            result['added'] = self._extract_signatures_set(new_analysis)
            return result

        if not new_analysis:
            # File deleted, all members are deleted
            result['deleted'] = self._extract_signatures_set(old_analysis)
            return result

        # Get signature sets
        old_signatures = self._extract_signatures_set(old_analysis)
        new_signatures = self._extract_signatures_set(new_analysis)

        # Calculate differences
        result['unchanged'] = old_signatures & new_signatures
        result['deleted'] = old_signatures - new_signatures
        result['added'] = new_signatures - old_signatures

        return result

    def _extract_signatures_set(self, analysis: Dict[str, Any]) -> Set[str]:
        """Extract all member signature sets from analysis result"""
        if not analysis or analysis.get('error'):
            return set()

        signatures = set()
        structure = analysis.get('structure', {})

        for member_type in ['fields', 'methods', 'constructors']:
            members = structure.get(member_type, [])
            for member in members:
                signature = member.get('signature', '')
                if signature:
                    signatures.add(signature)

        return signatures

    def _extract_detailed_members(self, analysis: Dict[str, Any]) -> Dict[str, Dict[str, Any]]:
        """Extract detailed member information, keyed by signature"""
        if not analysis or analysis.get('error'):
            return {}

        members = {}
        structure = analysis.get('structure', {})

        for member_type in ['fields', 'methods', 'constructors']:
            for member in structure.get(member_type, []):
                signature = member.get('signature', '')
                if signature:
                    members[signature] = member

        return members

    def _generate_ast_with_diff(self, analysis: Dict[str, Any], diff_info: Dict[str, Set[str]], version: str) -> str:
        """Generate AST structure with difference annotations"""
        if analysis.get('error'):
            return "AST parsing exception, unable to provide valid file-level information"

        lines = []

        # Basic information
        if analysis.get('package'):
            lines.append(f"Package: {analysis['package']}")

        # Class information
        if analysis.get('class'):
            class_info = analysis['class']
            class_parts = []

            if class_info.get('visibility') != 'package':
                class_parts.append(class_info['visibility'])

            if class_info.get('modifiers'):
                class_parts.extend(class_info['modifiers'])

            class_parts.append(class_info.get('type', 'class'))
            class_parts.append(class_info.get('name', 'Unknown'))

            class_line = f"Class: {' '.join(class_parts)}"

            if class_info.get('extends'):
                class_line += f" extends {', '.join(class_info['extends'])}"
            if class_info.get('implements'):
                class_line += f" implements {', '.join(class_info['implements'])}"

            lines.append(class_line)

        lines.append("")

        # Statistics overview
        metrics = analysis.get('metrics', {})
        lines.append("OVERVIEW:")
        lines.append(f"  Total Fields: {metrics.get('total_fields', 0)}")
        lines.append(f"  Total Constructors: {metrics.get('total_constructors', 0)}")
        lines.append(f"  Total Methods: {metrics.get('total_methods', 0)}")
        lines.append(f"    - Public: {metrics.get('public_methods', 0)}")
        lines.append(f"    - Private: {metrics.get('private_methods', 0)}")
        lines.append(f"    - Protected: {metrics.get('protected_methods', 0)}")
        lines.append(f"    - Package: {metrics.get('package_methods', 0)}")
        lines.append("")

        # Member details (with difference annotations)
        structure = analysis.get('structure', {})

        # Fields
        if structure.get('fields'):
            lines.append("FIELDS:")
            for field in structure['fields']:
                signature = field.get('signature', 'unknown signature')
                diff_marker = self._get_simple_diff_marker(signature, diff_info, version)
                lines.append(f"  {signature}{diff_marker}")
            lines.append("")

        # Constructors
        if structure.get('constructors'):
            lines.append("CONSTRUCTORS:")
            for ctor in structure['constructors']:
                signature = ctor.get('signature', 'unknown signature')
                diff_marker = self._get_simple_diff_marker(signature, diff_info, version)
                lines.append(f"  [{signature}]{diff_marker}")
            lines.append("")

        # Methods (grouped by visibility)
        if structure.get('methods'):
            methods = structure['methods']

            for visibility, group_name in [
                ('public', 'PUBLIC METHODS'),
                ('protected', 'PROTECTED METHODS'),
                ('package', 'PACKAGE METHODS'),
                ('private', 'PRIVATE METHODS')
            ]:
                visibility_methods = [m for m in methods if m.get('visibility') == visibility]
                if visibility_methods:
                    lines.append(f"{group_name}:")
                    for method in visibility_methods:
                        signature = method.get('signature', 'unknown signature')
                        diff_marker = self._get_simple_diff_marker(signature, diff_info, version)
                        lines.append(f"  [{signature}]{diff_marker}")
                    lines.append("")

        return '\n'.join(lines)

    def _get_simple_diff_marker(self, signature: str, diff_info: Dict[str, Set[str]], version: str) -> str:
        """Get simplified difference marker (only ADD/DELETE) - use square brackets to avoid confusion with code"""
        if signature in diff_info['deleted']:
            return " [DELETE]"
        elif signature in diff_info['added']:
            return " [ADD]"
        else:
            return ""

    def _has_ast_changes(self, file_analysis_text: str) -> bool:
        """Check if file has AST changes (by checking for change statistics)"""
        return "Change statistics:" in file_analysis_text and (
                "[ADD]" in file_analysis_text or
                "[DELETE]" in file_analysis_text
        )


# Keep the original JavaLangAnalyzer class unchanged
class JavaLangAnalyzer:
    def __init__(self):
        self.nodes = []
        self.package_name = None
        self.imports = []
        self.class_info = None

    def parse_content(self, content: str) -> Dict[str, Any]:
        """Parse Java code content"""
        try:
            self.nodes = []
            self.package_name = None
            self.imports = []
            self.class_info = None

            tree = javalang.parse.parse(content)
            self._extract_from_ast(tree)
            return self._generate_summary()
        except Exception:
            return {'error': True}

    def _extract_from_ast(self, tree: javalang.tree.CompilationUnit):
        """Extract information from AST"""
        try:
            if tree.package:
                self.package_name = tree.package.name
        except Exception:
            pass

        try:
            for imp in tree.imports:
                self.imports.append(imp.path)
        except Exception:
            pass

        try:
            for type_decl in tree.types:
                self._extract_type_declaration(type_decl)
        except Exception:
            pass

    def _extract_type_declaration(self, type_decl):
        """Extract type declarations (class, interface, enum, etc.)"""
        try:
            if isinstance(type_decl, javalang.tree.ClassDeclaration):
                node_type = "class"
            elif isinstance(type_decl, javalang.tree.InterfaceDeclaration):
                node_type = "interface"
            elif isinstance(type_decl, javalang.tree.EnumDeclaration):
                node_type = "enum"
            else:
                node_type = "class"

            modifiers = list(type_decl.modifiers) if type_decl.modifiers else []
            visibility = self._extract_visibility(modifiers)
            other_modifiers = [m for m in modifiers if m not in ['public', 'private', 'protected']]

            extends = []
            if hasattr(type_decl, 'extends') and type_decl.extends:
                if isinstance(type_decl.extends, list):
                    extends = [e.name for e in type_decl.extends if hasattr(e, "name")]
                else:
                    if hasattr(type_decl.extends, "name"):
                        extends = [type_decl.extends.name]
            implements = []
            if hasattr(type_decl, 'implements') and type_decl.implements:
                implements = [impl.name for impl in type_decl.implements if hasattr(impl, "name")]

            self.class_info = {
                'name': type_decl.name,
                'type': node_type,
                'visibility': visibility,
                'modifiers': other_modifiers,
                'extends': extends,
                'implements': implements
            }

            if hasattr(type_decl, 'body') and type_decl.body:
                self._extract_class_body(type_decl.body)
        except Exception:
            pass

    def _extract_class_body(self, body):
        """Extract class body content"""
        for member in body:
            try:
                if isinstance(member, javalang.tree.FieldDeclaration):
                    self._extract_field(member)
                elif isinstance(member, javalang.tree.MethodDeclaration):
                    self._extract_method(member)
                elif isinstance(member, javalang.tree.ConstructorDeclaration):
                    self._extract_constructor(member)
            except Exception:
                continue

    def _extract_field(self, field_decl):
        """Extract fields"""
        try:
            for declarator in field_decl.declarators:
                modifiers = list(field_decl.modifiers) if field_decl.modifiers else []
                visibility = self._extract_visibility(modifiers)
                other_modifiers = [m for m in modifiers if m not in ['public', 'private', 'protected']]
                return_type = self._type_to_string(field_decl.type)

                modifier_str = ' '.join(filter(None, other_modifiers))
                if modifier_str:
                    signature = f"{visibility} {modifier_str} {return_type} {declarator.name}"
                else:
                    signature = f"{visibility} {return_type} {declarator.name}"

                node = {
                    "type": "field",
                    "name": declarator.name,
                    "visibility": visibility,
                    "modifiers": other_modifiers,
                    "return_type": return_type,
                    "signature": signature
                }
                self.nodes.append(node)
        except Exception:
            pass

    def _extract_method(self, method_decl):
        """Extract methods"""
        try:
            modifiers = list(method_decl.modifiers) if method_decl.modifiers else []
            visibility = self._extract_visibility(modifiers)
            other_modifiers = [m for m in modifiers if m not in ['public', 'private', 'protected']]
            parameters = [{"type": self._type_to_string(param.type), "name": param.name} for param in
                          method_decl.parameters] if method_decl.parameters else []
            return_type = self._type_to_string(method_decl.return_type) if method_decl.return_type else 'void'
            param_str = ", ".join([f"{p['type']} {p['name']}" for p in parameters])

            modifier_str = ' '.join(filter(None, other_modifiers))
            if modifier_str:
                signature = f"{visibility} {modifier_str} {return_type} {method_decl.name}({param_str})"
            else:
                signature = f"{visibility} {return_type} {method_decl.name}({param_str})"

            node = {
                "type": "method",
                "name": method_decl.name,
                "visibility": visibility,
                "modifiers": other_modifiers,
                "return_type": return_type,
                "parameters": parameters,
                "signature": signature
            }
            self.nodes.append(node)
        except Exception:
            pass

    def _extract_constructor(self, ctor_decl):
        """Extract constructors"""
        try:
            modifiers = list(ctor_decl.modifiers) if ctor_decl.modifiers else []
            visibility = self._extract_visibility(modifiers)
            other_modifiers = [m for m in modifiers if m not in ['public', 'private', 'protected']]
            parameters = [{"type": self._type_to_string(param.type), "name": param.name} for param in
                          ctor_decl.parameters] if ctor_decl.parameters else []
            param_str = ", ".join([f"{p['type']} {p['name']}" for p in parameters])

            modifier_str = ' '.join(filter(None, other_modifiers))
            if modifier_str:
                signature = f"{visibility} {modifier_str} {ctor_decl.name}({param_str})"
            else:
                signature = f"{visibility} {ctor_decl.name}({param_str})"

            node = {
                "type": "constructor",
                "name": ctor_decl.name,
                "visibility": visibility,
                "modifiers": other_modifiers,
                "parameters": parameters,
                "signature": signature
            }
            self.nodes.append(node)
        except Exception:
            pass

    def _type_to_string(self, type_node):
        """Convert type node to string"""
        if type_node is None:
            return 'void'
        return type_node.name if hasattr(type_node, 'name') else str(type_node)

    def _extract_visibility(self, modifiers):
        """Extract visibility modifier"""
        for modifier in modifiers:
            if modifier in ['public', 'private', 'protected']:
                return modifier
        return 'package'

    def _generate_summary(self) -> Dict[str, Any]:
        """Generate code structure summary"""
        fields = [node for node in self.nodes if node['type'] == 'field']
        methods = [node for node in self.nodes if node['type'] == 'method']
        constructors = [node for node in self.nodes if node['type'] == 'constructor']

        public_methods = [m for m in methods if m.get('visibility') == 'public']
        private_methods = [m for m in methods if m.get('visibility') == 'private']
        protected_methods = [m for m in methods if m.get('visibility') == 'protected']
        package_methods = [m for m in methods if m.get('visibility') == 'package']

        summary = {
            'package': self.package_name,
            'imports': self.imports,
            'class': self.class_info,
            'structure': {
                'fields': fields,
                'methods': methods,
                'constructors': constructors
            },
            'metrics': {
                'total_fields': len(fields),
                'total_constructors': len(constructors),
                'total_methods': len(methods),
                'public_methods': len(public_methods),
                'private_methods': len(private_methods),
                'protected_methods': len(protected_methods),
                'package_methods': len(package_methods)
            }
        }
        return summary


# Modified usage function with added output directory parameter
def analyze_java_commit_diff_simple(basedir: str, old_commit_id: str, new_commit_id: str,
                                    output_dir: str = None) -> str:
    """
    Simplified Java commit difference analysis function

    Args:
        basedir: Local path of Git repository
        old_commit_id: Old commit ID
        new_commit_id: New commit ID
        output_dir: Output directory (optional, defaults to current directory)

    Returns:
        Analysis result string
    """
    try:
        analyzer = SimplifiedJavaCommitAnalyzer(basedir)
        return analyzer.analyze_commits(old_commit_id, new_commit_id, output_dir)
    except Exception as e:
        return f"Analysis failed: {e}"


# Usage example
if __name__ == "__main__":
    # Example usage
    sample_base_info = SAMPLE_BASE_INFO()
    project_name =  sample_base_info.project_name
    basedir = rf"{sample_base_info.project_base}\update\repository\{project_name}"
    old_commit = sample_base_info.parent_commit_id
    new_commit = sample_base_info.commit_id

    # Can specify output directory, or set to None to use current directory
    output_directory =  rf"{sample_base_info.project_base}\update\utils\commit_AST_changes\{project_name}\{new_commit}"  # Or set to None to use current directory

    result = analyze_java_commit_diff_simple(basedir, old_commit, new_commit, output_directory)
    print(result)