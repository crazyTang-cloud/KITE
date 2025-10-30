import javalang
import os
import sys
from pathlib import Path
from typing import Dict, List, Set, Tuple, Optional
from dataclasses import dataclass

BASE_SEARCH_DIR = str(Path(__file__).resolve().parents[2])
print(BASE_SEARCH_DIR)
if BASE_SEARCH_DIR not in sys.path:
    sys.path.insert(0, BASE_SEARCH_DIR)

from update.sample_config.sample_base_info import SAMPLE_BASE_INFO


@dataclass
class VariableInfo:
    name: str
    declaration_line: int
    type_name: str
    node: any


class FixedJavaLangASTAnalyzer:
    """Fixed version of javalang AST analyzer"""

    def __init__(self):
        sample_base_info = SAMPLE_BASE_INFO()
        self.PROJECT_NAME = sample_base_info.project_name
        self.COMMIT_ID = sample_base_info.commit_id
        self.SAMPLE_ID = sample_base_info.sample_id
        self.BASE_DIR = rf"{sample_base_info.project_base}\update\repository\{self.PROJECT_NAME}"
        self.TARGET_FILE_PATH = sample_base_info.test_file_path
        self.TARGET_METHOD_NAME = sample_base_info.test_method_name
        self.demo_flag = False      #!!!!!!!!!!need to change!!!!!!!!!!!!!!!!!!!
        self.ERROR_LINES = [414]    #!!!!!!!!!!need to change!!!!!!!!!!!!!!!!!!!
        if self.demo_flag:
            self.OUTPUT_FILE = r"D:\identification_update\update\Soot-analyzer\ErrorLineDependency.txt"
        else:
            self.OUTPUT_FILE = rf"{sample_base_info.project_base}\update\processed_data\{self.PROJECT_NAME}\{self.COMMIT_ID}\{self.SAMPLE_ID}\ErrorLineDependency.txt"

        self.source_lines = []
        self.line_content = {}
        self.compilation_unit = None
        self.target_method_node = None
        self.method_start_line = 0
        self.method_end_line = 0

    def load_and_parse_with_javalang(self):
        """Load and parse source code using javalang"""
        file_path = os.path.join(self.BASE_DIR, self.TARGET_FILE_PATH)

        with open(file_path, 'r', encoding='utf-8') as f:
            source_code = f.read()
            self.source_lines = source_code.splitlines()

        # Build line number mapping
        for i, line in enumerate(self.source_lines):
            self.line_content[i + 1] = line

        # Parse AST using javalang
        try:
            self.compilation_unit = javalang.parse.parse(source_code)
            print(f"javalang parsed successfully, total {len(self.source_lines)} lines of code")
        except Exception as e:
            raise Exception(f"javalang parsing failed: {str(e)}")

    def find_target_method_in_ast(self):
        """Find target method in AST"""
        for path, node in self.compilation_unit:
            if isinstance(node, javalang.tree.MethodDeclaration):
                if node.name == self.TARGET_METHOD_NAME:
                    self.target_method_node = node
                    self.estimate_method_line_range()
                    return True
        return False

    def estimate_method_line_range(self):
        """Estimate method line range"""
        for i, line in enumerate(self.source_lines):
            if self.TARGET_METHOD_NAME in line and any(
                    keyword in line for keyword in ['void', 'public', 'private', '@Test']):
                self.method_start_line = i + 1
                break

        if self.method_start_line > 0:
            brace_count = 0
            found_open_brace = False

            for i in range(self.method_start_line - 1, len(self.source_lines)):
                line = self.source_lines[i]
                for char in line:
                    if char == '{':
                        brace_count += 1
                        found_open_brace = True
                    elif char == '}':
                        brace_count -= 1
                        if found_open_brace and brace_count == 0:
                            self.method_end_line = i + 1
                            return

            self.method_end_line = len(self.source_lines)

    def extract_variables_from_ast(self) -> Dict[str, VariableInfo]:
        """Extract variable declarations from AST"""
        variables = {}

        if not self.target_method_node:
            return variables

        # Traverse all nodes in method body
        for path, node in self.target_method_node:
            if isinstance(node, javalang.tree.VariableDeclarator):
                var_name = node.name
                line_num = self.find_node_line_number(node, var_name)

                # Get variable type - simplified handling
                type_name = self.get_variable_type(node, path)

                variables[var_name] = VariableInfo(
                    name=var_name,
                    declaration_line=line_num,
                    type_name=type_name,
                    node=node
                )

        return variables

    def get_variable_type(self, var_node, path) -> str:
        """Get variable type, simplified handling"""
        # Get type information by finding variable declaration line in source code
        var_name = var_node.name
        for line_num in range(self.method_start_line, self.method_end_line + 1):
            if line_num in self.line_content:
                line = self.line_content[line_num]
                if var_name in line and ('final' in line or '=' in line):
                    # Simple type extraction
                    import re
                    # Match final Type varName or Type varName
                    type_match = re.search(r'(?:final\s+)?(\w+(?:<[^>]+>)?)\s+' + re.escape(var_name), line)
                    if type_match:
                        return type_match.group(1)
        return "unknown"

    def find_node_line_number(self, node, identifier: str) -> int:
        """Find line number corresponding to AST node in source code"""
        # First try to get from node's position attribute
        if hasattr(node, 'position') and node.position:
            return node.position.line

        # Search by identifier in source code
        for line_num in range(self.method_start_line, self.method_end_line + 1):
            if line_num in self.line_content:
                line = self.line_content[line_num]
                if identifier in line and ('=' in line or 'final' in line):
                    return line_num

        return 0

    def analyze_method_invocations(self) -> Dict[int, List[str]]:
        """Analyze method invocations, return mapping from line number to invoked variables"""
        invocation_vars = {}

        for path, node in self.target_method_node:
            if isinstance(node, javalang.tree.MethodInvocation):
                line_num = self.find_method_invocation_line(node)
                if line_num > 0:
                    # Extract variables used in method call
                    used_vars = self.extract_vars_from_method_call(node)
                    if used_vars:
                        invocation_vars[line_num] = used_vars

        return invocation_vars

    def find_method_invocation_line(self, method_node) -> int:
        """Find line number of method invocation"""
        if hasattr(method_node, 'position') and method_node.position:
            return method_node.position.line

        # Search by method name
        if hasattr(method_node, 'member'):
            method_name = method_node.member
            for line_num in range(self.method_start_line, self.method_end_line + 1):
                if line_num in self.line_content:
                    line = self.line_content[line_num]
                    if method_name in line and '(' in line:
                        return line_num

        return 0

    def extract_vars_from_method_call(self, method_node) -> List[str]:
        """Extract variables from method call"""
        variables = []

        # Handle caller (qualifier)
        if hasattr(method_node, 'qualifier') and method_node.qualifier:
            qualifier_vars = self.extract_vars_from_expression(method_node.qualifier)
            variables.extend(qualifier_vars)

        # Handle parameters
        if hasattr(method_node, 'arguments') and method_node.arguments:
            for arg in method_node.arguments:
                arg_vars = self.extract_vars_from_expression(arg)
                variables.extend(arg_vars)

        return list(set(variables))  # Remove duplicates

    def extract_vars_from_expression(self, expr_node) -> List[str]:
        """Extract variable names from expression"""
        variables = []

        if isinstance(expr_node, javalang.tree.MemberReference):
            variables.append(expr_node.member)
        elif hasattr(expr_node, 'member'):
            variables.append(expr_node.member)

        # Recursively handle child nodes
        try:
            for path, child_node in expr_node:
                if isinstance(child_node, javalang.tree.MemberReference):
                    variables.append(child_node.member)
                elif hasattr(child_node, 'member'):
                    variables.append(child_node.member)
        except:
            # Some nodes may not support iteration, ignore errors
            pass

        return variables

    def build_dependency_graph_from_ast(self, variables: Dict[str, VariableInfo]) -> Set[int]:
        """Build dependency graph based on AST"""
        related_lines = set()

        # Add error lines and method declaration line
        related_lines.update(self.ERROR_LINES)
        related_lines.add(self.method_start_line)

        # Analyze variable usage in method invocations
        method_invocations = self.analyze_method_invocations()

        # For each error line, analyze its dependencies
        for error_line in self.ERROR_LINES:
            if error_line in self.line_content:
                # 1. Add dependencies of variables declared in this line
                declared_vars = self.find_declared_vars_in_line(error_line)
                for var_name in declared_vars:
                    if var_name in variables:
                        related_lines.add(variables[var_name].declaration_line)

                # 2. Add declaration lines of variables used in this line
                if error_line in method_invocations:
                    used_vars = method_invocations[error_line]
                    for var_name in used_vars:
                        if var_name in variables:
                            related_lines.add(variables[var_name].declaration_line)

                # 3. Supplement through text analysis (handle cases that AST might miss)
                line_content = self.line_content[error_line]
                for var_name in variables:
                    if var_name in line_content:
                        related_lines.add(variables[var_name].declaration_line)

        # Add related assertion lines
        self.add_assertion_lines(related_lines, variables)

        return related_lines

    def find_declared_vars_in_line(self, line_num: int) -> List[str]:
        """Find variables declared in a specific line"""
        declared_vars = []
        if line_num in self.line_content:
            line = self.line_content[line_num]
            import re
            # Match variable declarations
            matches = re.finditer(r'(?:final\s+)?\w+(?:<[^>]+>)?\s+(\w+)\s*=', line)
            for match in matches:
                var_name = match.group(1)
                if var_name[0].islower():  # Simple variable name validation
                    declared_vars.append(var_name)
        return declared_vars

    def add_assertion_lines(self, related_lines: Set[int], variables: Dict[str, VariableInfo]):
        """Add related assertion verification lines"""
        for line_num in range(max(self.ERROR_LINES) + 1, self.method_end_line + 1):
            if line_num in self.line_content:
                line = self.line_content[line_num]
                if 'assertEquals' in line or 'assert' in line:
                    # Check if variables declared in error lines are used
                    for error_line in self.ERROR_LINES:
                        declared_vars = self.find_declared_vars_in_line(error_line)
                        for var_name in declared_vars:
                            if var_name in line:
                                related_lines.add(line_num)
                                break

    def output_results(self, related_lines: Set[int]):
        """Output analysis results"""
        # Ensure output directory exists
        os.makedirs(os.path.dirname(self.OUTPUT_FILE), exist_ok=True)

        with open(self.OUTPUT_FILE, 'w', encoding='utf-8') as f:
            sorted_lines = sorted(list(related_lines))

            def print_both(msg):
                print(msg)
                f.write(msg + '\n')

            print_both("【Related Lines Summary】")
            print_both(f"Related line numbers: {sorted_lines}")
            print_both("")
            print_both("【Related Lines Detailed Content】")

            for line_num in sorted_lines:
                if line_num in self.line_content:
                    marker = " ★" if line_num in self.ERROR_LINES else "  "
                    line_content = self.line_content[line_num]
                    print_both(f"Line {line_num:3d}{marker}: {line_content}")

    def run_ast_analysis(self):
        """Run javalang AST-based analysis"""
        try:
            print("=== javalang AST-based Line-level Error Dependency Analysis ===")

            # 1. Parse source code using javalang
            self.load_and_parse_with_javalang()

            # 2. Find target method in AST
            if not self.find_target_method_in_ast():
                print(f"Error: Cannot find method {self.TARGET_METHOD_NAME} in AST")
                return

            print(f"Found method {self.TARGET_METHOD_NAME} in AST")
            print(f"Estimated method range: lines {self.method_start_line}-{self.method_end_line}")

            # 3. Extract variable information from AST
            variables = self.extract_variables_from_ast()
            print(f"Extracted {len(variables)} variables from AST:")
            for var_name, var_info in variables.items():
                print(f"  {var_name}: {var_info.type_name} (line {var_info.declaration_line})")

            # 4. Build dependency relationships based on AST
            related_lines = self.build_dependency_graph_from_ast(variables)
            print(f"Identified {len(related_lines)} related lines")

            # 5. Output results
            self.output_results(related_lines)

            print(f"\nAST-based analysis completed! Results saved to: {self.OUTPUT_FILE}")

        except Exception as e:
            print(f"AST analysis failed: {str(e)}")
            import traceback
            traceback.print_exc()


def main():
    print("Using javalang AST for Java code dependency analysis")
    print("=" * 50)

    analyzer = FixedJavaLangASTAnalyzer()
    analyzer.run_ast_analysis()


if __name__ == "__main__":
    main()