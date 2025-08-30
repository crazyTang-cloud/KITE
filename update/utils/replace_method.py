import re
from pathlib import Path
from typing import Optional, Tuple


def replace_test_function_regex(
        original_function_text: str,
        updated_function_text: str,
        test_file_path: str,
        repo_root: Optional[str] = None
) -> bool:
    try:
        # Determine complete file path
        if repo_root:
            file_path = Path(repo_root) / test_file_path
        else:
            print("Error: repo_root not provided, cannot determine test file path")
            return False

        if not file_path.exists():
            print(f"Error: Test file does not exist in repository: {file_path}")
            return False

        with open(file_path, 'r', encoding='utf-8') as f:
            content = f.read()

        function_name = _extract_function_name(original_function_text)
        if not function_name:
            print("Error: Unable to extract function name from original function text")
            return False

        # Simple Java method matching and replacement
        replacement_result = _simple_function_match(content, function_name, updated_function_text)

        if not replacement_result:
            print(f"Error: Unable to find function {function_name}")
            return False

        new_content, match_info = replacement_result

        # Write back to file
        with open(file_path, 'w', encoding='utf-8') as f:
            f.write(new_content)

        print(f"Successfully replaced function {function_name} in {file_path} {match_info}")
        return True

    except Exception as e:
        print(f"Function replacement failed: {str(e)}")
        return False


def _extract_function_name(function_text: str) -> Optional[str]:
    """Extract function name from Java function text"""
    # Simplified Java method name extraction
    match = re.search(r'\b(\w+)\s*\(', function_text)
    return match.group(1) if match else None


def _simple_function_match(content: str, function_name: str, updated_text: str) -> Optional[Tuple[str, str]]:
    """
    Simple Java method matching and replacement, preserving annotations
    """
    # Match annotation part and function signature part separately
    pattern = rf'((?:@\w+(?:\([^)]*\))?\s*)*)((?:(?:public|private|protected)\s+)?(?:(?:static|final|abstract|synchronized)\s+)*(?:\w+(?:<[^>]*>)?(?:\[\])?\s+)?{re.escape(function_name)}\s*\([^)]*\)\s*(?:throws\s+[^{{]+)?\s*\{{)'

    match = re.search(pattern, content)
    if not match:
        return None

    # Extract annotation part and function signature part
    annotations = match.group(1)  # Annotation part
    function_signature = match.group(2)  # Function signature part

    # Find method start position
    method_start = match.start()
    method_signature_end = match.end()

    # Simple brace matching to find method end
    brace_count = 1
    pos = method_signature_end

    while pos < len(content) and brace_count > 0:
        char = content[pos]
        if char == '{':
            brace_count += 1
        elif char == '}':
            brace_count -= 1
        pos += 1

    if brace_count > 0:
        print(f"Warning: Unable to find closing brace for function {function_name}")
        return None

    method_end = pos

    # Preserve annotations, only replace function part
    new_content = content[:method_start] + annotations + updated_text + content[method_end:]

    return new_content, f"(match position: {method_start}-{method_end}, preserved annotations: {annotations.strip()})"