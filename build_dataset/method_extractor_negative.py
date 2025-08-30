import requests
import javalang
import json
from typing import Dict, List, Tuple, Optional
from dataclasses import dataclass, asdict
import difflib
from datetime import datetime
import base64
import os
import re
import time
import random
from urllib3.util.retry import Retry
from requests.adapters import HTTPAdapter


@dataclass
class SingleMethod:
    name: str
    signature: str
    start_line: int
    end_line: int
    raw_content: str  # 包含注释的原始内容
    clean_content: str  # 去除注释的纯净内容
    parameters: List[str]
    return_type: str
    modifiers: List[str]
    is_test: bool = False


@dataclass
class MethodPair:
    prod_old: Optional[SingleMethod]
    prod_new: Optional[SingleMethod]
    test_old: Optional[SingleMethod]
    test_new: Optional[SingleMethod]
    match_reason: str
    match_score: float


@dataclass
class MethodPairMetadata:
    """方法对的详细元数据信息"""
    repo_name: str
    commit_id: str
    parent_commit_id: str
    prod_file_path: str
    test_file_path: str

    # GitHub查看链接（行级定位）
    commit_url: str
    prod_file_old_url: str
    prod_file_new_url: str
    test_file_old_url: str
    test_file_new_url: str
    diff_url: str

    # 生产方法信息
    prod_method_name: str
    prod_method_signature: str
    prod_old_start_line: Optional[int]
    prod_old_end_line: Optional[int]
    prod_new_start_line: Optional[int]
    prod_new_end_line: Optional[int]
    prod_parameters: List[str]
    prod_return_type: str
    prod_modifiers: List[str]

    # 测试方法信息
    test_method_name: str
    test_method_signature: str
    test_old_start_line: Optional[int]
    test_old_end_line: Optional[int]
    test_new_start_line: Optional[int]
    test_new_end_line: Optional[int]
    test_parameters: List[str]
    test_return_type: str
    test_modifiers: List[str]

    # 匹配信息
    match_score: float
    match_reason: str

    # 变更类型
    prod_change_type: str  # "modified", "added", "removed"
    test_change_type: str  # "unchanged" for negative samples

    # Negative样本特殊标识
    sample_type: str  # "negative"
    isfound_reason: str  # "not found test change"


def ensure_json_serializable(obj):
    """确保对象可以JSON序列化"""
    if isinstance(obj, set):
        return list(obj)
    elif isinstance(obj, dict):
        return {k: ensure_json_serializable(v) for k, v in obj.items()}
    elif isinstance(obj, list):
        return [ensure_json_serializable(item) for item in obj]
    elif hasattr(obj, '__dict__'):
        return ensure_json_serializable(asdict(obj))
    else:
        return obj


class JavalangMethodExtractor:
    """使用javalang进行精确的Java方法提取"""

    def __init__(self):
        pass

    def extract_methods_from_code(self, java_code: str) -> List[SingleMethod]:
        """使用javalang提取所有方法"""
        try:
            # 解析Java代码
            tree = javalang.parse.parse(java_code)
            methods = []

            # 遍历AST找到所有方法
            for path, node in tree.filter(javalang.tree.MethodDeclaration):
                method = self._extract_single_method(java_code, node)
                if method:
                    methods.append(method)

            return methods

        except javalang.parser.JavaSyntaxError as e:
            print(f"⚠️  Java syntax error: {e}")
            return []
        except Exception as e:
            print(f"⚠️  Parsing error: {e}")
            return []

    def _extract_single_method(self, java_code: str, method_node: javalang.tree.MethodDeclaration) -> Optional[
        SingleMethod]:
        """从AST节点提取单个方法"""
        try:
            lines = java_code.split('\n')

            # 获取方法的位置信息
            start_line = method_node.position.line if method_node.position else 1

            # 找到方法结束行（通过大括号匹配）
            end_line = self._find_method_end_line(lines, start_line, method_node.name)

            if end_line == -1:
                return None

            # 提取原始方法内容（包含注释）
            raw_content = '\n'.join(lines[start_line - 1:end_line])

            # 生成无注释的干净内容
            clean_content = self._remove_comments_from_method(raw_content)

            # 构建方法签名
            signature = self._build_method_signature(method_node)

            # 提取参数信息
            parameters = []
            if method_node.parameters:
                for param in method_node.parameters:
                    param_type = self._get_type_name(param.type)
                    parameters.append(f"{param_type} {param.name}")

            # 获取返回类型
            return_type = self._get_type_name(method_node.return_type) if method_node.return_type else "void"

            # 获取修饰符 - 确保转换为list
            modifiers = list(method_node.modifiers) if method_node.modifiers else []

            # 判断是否为测试方法
            is_test = self._is_test_method_ast(method_node, raw_content)

            return SingleMethod(
                name=method_node.name,
                signature=signature,
                start_line=start_line,
                end_line=end_line,
                raw_content=raw_content,
                clean_content=clean_content,
                parameters=parameters,
                return_type=return_type,
                modifiers=modifiers,
                is_test=is_test
            )

        except Exception as e:
            print(f"⚠️  Failed to extract method: {e}")
            return None

    def _find_method_end_line(self, lines: List[str], start_line: int, method_name: str) -> int:
        """找到方法的结束行"""
        brace_count = 0
        found_opening_brace = False

        for i in range(start_line - 1, len(lines)):
            line = lines[i]

            # 计算大括号
            for char in line:
                if char == '{':
                    brace_count += 1
                    found_opening_brace = True
                elif char == '}':
                    brace_count -= 1
                    if found_opening_brace and brace_count == 0:
                        return i + 1

        return -1

    def _remove_comments_from_method(self, method_code: str) -> str:
        """从方法代码中移除注释"""
        # 简单实现：移除单行和多行注释
        lines = method_code.split('\n')
        clean_lines = []

        in_block_comment = False

        for line in lines:
            if in_block_comment:
                # 检查是否有块注释结束
                if '*/' in line:
                    end_pos = line.find('*/') + 2
                    line = line[end_pos:]
                    in_block_comment = False
                else:
                    clean_lines.append('')
                    continue

            # 移除单行注释
            if '//' in line:
                line = line[:line.find('//')]

            # 检查块注释开始
            if '/*' in line:
                start_pos = line.find('/*')
                if '*/' in line[start_pos:]:
                    # 同一行内的块注释
                    end_pos = line.find('*/', start_pos) + 2
                    line = line[:start_pos] + line[end_pos:]
                else:
                    # 跨行块注释开始
                    line = line[:start_pos]
                    in_block_comment = True

            clean_lines.append(line)

        return '\n'.join(clean_lines)

    def _build_method_signature(self, method_node: javalang.tree.MethodDeclaration) -> str:
        """构建方法签名"""
        modifiers = ' '.join(method_node.modifiers) if method_node.modifiers else ''
        return_type = self._get_type_name(method_node.return_type) if method_node.return_type else 'void'
        method_name = method_node.name

        params = []
        if method_node.parameters:
            for param in method_node.parameters:
                param_type = self._get_type_name(param.type)
                params.append(param_type)

        param_str = ', '.join(params)

        return f"{modifiers} {return_type} {method_name}({param_str})".strip()

    def _get_type_name(self, type_node) -> str:
        """获取类型名称"""
        if type_node is None:
            return "void"

        if hasattr(type_node, 'name'):
            return type_node.name
        elif hasattr(type_node, 'element_type'):
            # 数组类型
            return self._get_type_name(type_node.element_type) + '[]'
        else:
            return str(type_node)

    def _is_test_method_ast(self, method_node: javalang.tree.MethodDeclaration, raw_content: str) -> bool:
        """基于AST和内容判断是否为测试方法"""
        # 检查注解
        if method_node.annotations:
            for annotation in method_node.annotations:
                if hasattr(annotation, 'name') and annotation.name in ['Test', 'ParameterizedTest', 'RepeatedTest']:
                    return True

        # 检查原始内容中的注解（以防AST解析不完整）
        if '@Test' in raw_content or '@ParameterizedTest' in raw_content:
            return True

        # 检查方法名模式
        name_lower = method_node.name.lower()
        test_patterns = ['test', 'should', 'when', 'given']
        return any(pattern in name_lower for pattern in test_patterns)


class GitHubAPIClient:
    def __init__(self, tokens=None):  # 改为复数形式，支持单个或多个token
        self.base_url = "https://api.github.com"

        # 处理token输入 - 兼容原有的单token和新的多token
        if tokens is None:
            self.tokens = []
        elif isinstance(tokens, str):
            # 如果传入的是单个token字符串，转换为列表
            self.tokens = [tokens]
        elif isinstance(tokens, list):
            # 如果传入的是token列表
            self.tokens = tokens
        else:
            raise ValueError("The 'tokens' parameter must be a string or a list of strings")

        # 初始化token统计信息
        self.token_stats = {}
        for i, token in enumerate(self.tokens):
            self.token_stats[i] = {
                'token': token,
                'remaining': 5000,  # GitHub默认限制
                'reset_time': None,
                'used_count': 0,
                'error_count': 0,
                'last_used': None
            }

        self.current_token_index = 0

        # 设置重试会话
        self.session = self._create_session_with_retries()

    # 保持原有的_create_session_with_retries方法不变
    def _create_session_with_retries(self):
        """创建带有重试机制的会话"""
        session = requests.Session()

        retry_strategy = Retry(
            total=5,
            backoff_factor=2,
            status_forcelist=[429, 500, 502, 503, 504],
            allowed_methods=["HEAD", "GET", "OPTIONS"],
            raise_on_status=False
        )

        adapter = HTTPAdapter(max_retries=retry_strategy)
        session.mount("http://", adapter)
        session.mount("https://", adapter)

        return session

    def _make_request_with_retry(self, url: str, params: dict = None, max_retries: int = 3):
        """带有token轮换的请求重试机制"""

        for attempt in range(max_retries + 1):
            try:
                # 获取最佳token
                if self.tokens:
                    token_id, token = self._get_best_token()
                    headers = {
                        'Accept': 'application/vnd.github.v3+json',
                        'User-Agent': 'javalang-method-extractor',
                        'Authorization': f'token {token}'
                    }
                else:
                    # 兼容无token的情况
                    token_id = None
                    headers = {
                        'Accept': 'application/vnd.github.v3+json',
                        'User-Agent': 'javalang-method-extractor'
                    }

                if len(self.tokens) > 1:
                    print(f"🔍 Request attempt {attempt + 1}/{max_retries + 1} (using Token {token_id + 1}): {url}")
                else:
                    print(f"🔍 Request attempt {attempt + 1}/{max_retries + 1}: {url}")

                response = self.session.get(url, headers=headers, params=params, timeout=30)

                # 更新token统计
                if token_id is not None:
                    self._update_token_stats(token_id, response.headers)

                # 检查速率限制
                if response.status_code == 429:
                    if token_id is not None:
                        print(f"⚠️ Token {token_id + 1} has hit the rate limit")
                        # 标记当前token为耗尽状态
                        self.token_stats[token_id]['remaining'] = 0

                        # 如果有多个token，尝试下一个
                        if len(self.tokens) > 1:
                            continue

                    # 单token情况下的处理
                    reset_time = int(response.headers.get('X-RateLimit-Reset', 0))
                    current_time = int(time.time())
                    wait_time = max(reset_time - current_time, 60)
                    print(f"⏳ Rate limit encountered, waiting {wait_time} seconds...")
                    time.sleep(wait_time)
                    continue

                response.raise_for_status()
                return response


            except requests.exceptions.SSLError as e:
                print(f"⚠️  SSL Error (Attempt {attempt + 1}/{max_retries + 1}): {e}")
                if attempt < max_retries:
                    wait_time = (2 ** attempt) * (1 + random.random() * 0.1)
                    print(f"⏳ Waiting {wait_time:.1f} seconds before retrying...")
                    time.sleep(wait_time)
                else:
                    print(f"❌ SSL error retry failed, skipping this request")
                    raise

            except requests.exceptions.ConnectionError as e:
                print(f"⚠️  Connection error (Attempt {attempt + 1}/{max_retries + 1}): {e}")
                if attempt < max_retries:
                    wait_time = (2 ** attempt) * (1 + random.random() * 0.1)
                    print(f"⏳ Waiting {wait_time:.1f} seconds before retrying...")
                    time.sleep(wait_time)
                else:
                    print(f"❌ Connection error retry failed, skipping this request")
                    raise

            except requests.exceptions.Timeout as e:
                print(f"⚠️  Request timeout (Attempt {attempt + 1}/{max_retries + 1}): {e}")
                if attempt < max_retries:
                    wait_time = (2 ** attempt) * (1 + random.random() * 0.1)
                    print(f"⏳ Waiting {wait_time:.1f} seconds before retrying...")
                    time.sleep(wait_time)
                else:
                    print(f"❌ Timeout retry failed, skipping this request")
                    raise

            except requests.exceptions.RequestException as e:
                print(f"⚠️  Request exception (Attempt {attempt + 1}/{max_retries + 1}): {e}")
                if attempt < max_retries:
                    wait_time = (2 ** attempt) * (1 + random.random() * 0.1)
                    print(f"⏳ Waiting {wait_time:.1f} seconds before retrying...")
                    time.sleep(wait_time)
                else:
                    print(f"❌ Request exception retry failed, skipping this request")
                    raise

        raise Exception("All retry attempts have failed")

    def get_commit_info(self, repo: str, commit_id: str) -> dict:
        """获取commit信息"""
        url = f"{self.base_url}/repos/{repo}/commits/{commit_id}"
        response = self._make_request_with_retry(url)
        return response.json()

    def get_file_content(self, repo: str, path: str, ref: str) -> str:
        """获取文件内容"""
        url = f"{self.base_url}/repos/{repo}/contents/{path}"
        params = {'ref': ref}

        print(f"🔍 Requesting file: {repo}/{path} @ {ref}")

        response = self._make_request_with_retry(url, params)
        data = response.json()

        # 检查返回的是否为列表（目录）
        if isinstance(data, list):
            file_names = [item.get('name', 'unknown') for item in data if item.get('type') == 'file']
            raise ValueError(
                f"❌ The path '{path}' is a directory, not a file.\n"
                f"The directory contains {len(data)} items.\n"
                f"File list: {file_names[:10]}{'...' if len(file_names) > 10 else ''}"
            )

        # 检查是否为文件类型
        file_type = data.get('type')
        if file_type != 'file':
            raise ValueError(f"❌ The path '{path}' is not a file. Type: {file_type}")

        # 检查文件大小
        size = data.get('size', 0)
        if size > 1024 * 1024:  # 1MB
            print(f"⚠️ Warning: File '{path}' size is {size} bytes")

        # 检查是否有content字段
        if 'content' not in data:
            if size > 1024 * 1024:  # 1MB
                raise ValueError(
                    f"❌ File '{path}' is too large ({size} bytes), GitHub API does not return the 'content' field.\n"
                    f"Download URL: {data.get('download_url', 'N/A')}"
                )
            else:
                raise ValueError(f"❌ File '{path}' does not contain the 'content' field")

        # 检查编码
        encoding = data.get('encoding')
        if encoding != 'base64':
            raise ValueError(f"❌ Unsupported encoding for file '{path}': {encoding}")

        try:
            content = data['content']
            return base64.b64decode(content).decode('utf-8')
        except Exception as e:
            raise ValueError(f"❌ Failed to decode content of file '{path}': {e}")

    def _get_best_token(self):
        """选择最佳可用的token"""
        if not self.tokens:
            raise ValueError("No available token")

        # 如果只有一个token，直接返回
        if len(self.tokens) == 1:
            return 0, self.tokens[0]

        current_time = time.time()

        # 检查是否有token的限制已重置
        for token_id, stats in self.token_stats.items():
            if stats['reset_time'] and current_time >= stats['reset_time']:
                stats['remaining'] = 5000
                stats['reset_time'] = None
                print(f"🔄 Token {token_id + 1} rate limit has been reset")


        # 选择剩余请求数最多的token
        best_token_id = max(
            self.token_stats.keys(),
            key=lambda tid: self.token_stats[tid]['remaining']
        )

        best_token = self.token_stats[best_token_id]['token']

        # 如果最佳token也没有剩余请求，计算等待时间
        if self.token_stats[best_token_id]['remaining'] <= 0:
            self._wait_for_rate_limit_reset()
            return self._get_best_token()  # 递归调用

        return best_token_id, best_token

    def _wait_for_rate_limit_reset(self):
        """等待速率限制重置"""
        current_time = time.time()
        reset_times = [
            stats['reset_time'] for stats in self.token_stats.values()
            if stats['reset_time'] is not None
        ]

        if reset_times:
            min_reset_time = min(reset_times)
            wait_time = max(0, min_reset_time - current_time)
            if wait_time > 0:
                print(f"⏳ All tokens have been exhausted, waiting {wait_time:.0f} seconds...")
                time.sleep(wait_time + 1)

    def _update_token_stats(self, token_id, response_headers):
        """根据响应头更新token统计信息"""
        if token_id not in self.token_stats:
            return

        stats = self.token_stats[token_id]

        # 更新剩余请求数
        if 'X-RateLimit-Remaining' in response_headers:
            stats['remaining'] = int(response_headers['X-RateLimit-Remaining'])

        # 更新重置时间
        if 'X-RateLimit-Reset' in response_headers:
            stats['reset_time'] = int(response_headers['X-RateLimit-Reset'])

        # 更新使用统计
        stats['used_count'] += 1
        from datetime import datetime, timezone
        stats['last_used'] = datetime.now(timezone.utc)

        # 打印当前状态（仅在多token时显示）
        if len(self.tokens) > 1:
            print(f"🔑 Token {token_id + 1}: {stats['remaining']} requests remaining")


    def get_usage_summary(self):
        """获取使用统计摘要"""
        if not self.tokens:
            return {"message": "没有token统计信息"}

        total_used = sum(stats['used_count'] for stats in self.token_stats.values())
        total_errors = sum(stats['error_count'] for stats in self.token_stats.values())

        return {
            'total_tokens': len(self.tokens),
            'total_requests': total_used,
            'total_errors': total_errors,
            'token_details': [
                {
                    'token_id': tid + 1,
                    'remaining': stats['remaining'],
                    'used': stats['used_count'],
                    'errors': stats['error_count'],
                    'last_used': stats['last_used'].isoformat() if stats['last_used'] else None
                }
                for tid, stats in self.token_stats.items()
            ]
        }

    def print_usage_summary(self):
        """打印使用统计摘要"""
        summary = self.get_usage_summary()

        if 'message' in summary:
            print(summary['message'])
            return

        print("\n" + "=" * 60)
        print("📊 GitHub API Token Usage Summary")
        print("=" * 60)
        print(f"Total Tokens: {summary['total_tokens']}")
        print(f"Total Requests: {summary['total_requests']}")
        print(f"Total Errors: {summary['total_errors']}")

        if summary['total_tokens'] > 1:
            print("\nToken Details:")
            for token_detail in summary['token_details']:
                print(f"  Token {token_detail['token_id']}:")
                print(f"    Requests Remaining: {token_detail['remaining']}")
                print(f"    Requests Used: {token_detail['used']}")
                print(f"    Error Count: {token_detail['errors']}")
                print(f"    Last Used: {token_detail['last_used'] or 'Never used'}")
        print("=" * 60)


class NegativeMethodMatcher:
    """Negative样本的方法匹配器 - 寻找相关性强但测试未更新的方法对"""

    def find_negative_pairs(self,
                            prod_old_methods: List[SingleMethod],
                            prod_new_methods: List[SingleMethod],
                            test_old_methods: List[SingleMethod],
                            test_new_methods: List[SingleMethod]) -> List[MethodPair]:
        """找到negative样本的方法对：相关性强的生产-测试对，但生产方法变化而测试方法未变化"""

        # 找到发生变更的生产方法
        changed_prod_methods = self._find_changed_methods(prod_old_methods, prod_new_methods)

        print(f"   Changed Production Methods: {len(changed_prod_methods)}")
        print(f"   Total Test Methods (Old): {len(test_old_methods)}")
        print(f"   Total Test Methods (New): {len(test_new_methods)}")

        pairs = []
        used_test_signatures = set()

        # 创建测试方法映射，通过方法签名匹配
        test_old_map = {method.signature: method for method in test_old_methods if method.is_test}
        test_new_map = {method.signature: method for method in test_new_methods if method.is_test}

        # 对于每个变更的生产方法，寻找相关性强的测试方法
        for prod_sig, (prod_old, prod_new) in changed_prod_methods.items():
            # 跳过测试方法
            current_prod = prod_new or prod_old
            if current_prod.is_test:
                continue

            best_match_old = None
            best_match_new = None
            best_score = 0
            best_signature = None

            # 寻找与此生产方法相关性最强的测试方法
            for test_signature in test_old_map.keys():
                if test_signature in used_test_signatures:
                    continue

                test_old = test_old_map[test_signature]
                test_new = test_new_map.get(test_signature)

                # 必须在新旧版本中都存在
                if not test_new:
                    continue

                # 计算匹配分数
                score = self._calculate_strong_match_score(current_prod, test_old)

                # 寻找相关性强的测试方法（分数高于0.5表示强相关）
                if score > best_score and score > 0.5:
                    # 关键检查：确保测试方法内容没有实质性变化（negative样本的核心定义）
                    if not self._has_substantial_change(test_old.clean_content, test_new.clean_content):
                        best_score = score
                        best_match_old = test_old  # 使用旧版本的行号
                        best_match_new = test_new  # 使用新版本的行号
                        best_signature = test_signature

            # 如果找到了相关性强且内容未变化的测试方法，创建negative样本
            if best_match_old and best_match_new:
                pair = MethodPair(
                    prod_old=prod_old,
                    prod_new=prod_new,
                    test_old=best_match_old,  # 包含正确的旧版本行号
                    test_new=best_match_new,  # 包含正确的新版本行号
                    match_reason=self._get_negative_match_reason(current_prod, best_match_old, best_score),
                    match_score=best_score
                )
                pairs.append(pair)
                used_test_signatures.add(best_signature)

        return pairs

    def _find_changed_methods(self, old_methods: List[SingleMethod],
                              new_methods: List[SingleMethod]) -> Dict[
        str, Tuple[Optional[SingleMethod], Optional[SingleMethod]]]:
        """找到真正发生变更的方法 - 简化版本：仅使用方法名作为标识符"""
        changed = {}

        # 仅使用方法名作为唯一标识符
        old_map = {method.name: method for method in old_methods}
        new_map = {method.name: method for method in new_methods}

        # 处理所有方法名
        all_method_names = set(old_map.keys()) | set(new_map.keys())

        for method_name in all_method_names:
            old_method = old_map.get(method_name)
            new_method = new_map.get(method_name)

            if old_method and new_method:
                # 同名方法：检查是否有任何变化
                if self._has_any_change(old_method, new_method):
                    changed[method_name] = (old_method, new_method)
            elif old_method or new_method:
                # 新增或删除的方法
                changed[method_name] = (old_method, new_method)

        return changed

    def _has_any_change(self, old_method: SingleMethod, new_method: SingleMethod) -> bool:
        """检查同名方法是否有任何变化"""

        # 检查方法体内容变化
        def normalize_content(content):
            lines = [line.strip() for line in content.split('\n') if line.strip()]
            return '\n'.join(lines)

        old_norm = normalize_content(old_method.clean_content)
        new_norm = normalize_content(new_method.clean_content)

        # 任何一种变化都算作有变更
        return (old_norm != new_norm or
                old_method.return_type != new_method.return_type or
                set(old_method.modifiers) != set(new_method.modifiers) or
                old_method.parameters != new_method.parameters)

    def _has_substantial_change(self, old_content: str, new_content: str) -> bool:
        """判断是否有实质性变更（忽略空白和注释）"""

        # 规范化：移除多余空白和空行
        def normalize(content):
            lines = [line.strip() for line in content.split('\n') if line.strip()]
            return '\n'.join(lines)

        old_norm = normalize(old_content)
        new_norm = normalize(new_content)

        return old_norm != new_norm

    def _calculate_strong_match_score(self, prod_method: SingleMethod, test_method: SingleMethod) -> float:
        """计算强匹配分数（与positive样本使用相同的逻辑）"""
        score = 0.0

        # 1. 测试方法直接调用生产方法（最强信号）
        if prod_method.name in test_method.clean_content:
            score += 0.6

        # 2. 方法名语义相似度
        name_sim = self._semantic_name_similarity(prod_method.name, test_method.name)
        score += name_sim * 0.3

        # 3. 参数类型相似度
        param_sim = self._parameter_similarity(prod_method.parameters, test_method.parameters)
        score += param_sim * 0.1

        return min(score, 1.0)

    def _semantic_name_similarity(self, prod_name: str, test_name: str) -> float:
        """语义化的方法名相似度计算"""
        # 清理测试方法名
        clean_test = test_name.lower()
        # 移除常见测试前缀/后缀
        clean_test = re.sub(r'^(test|should|when|given|verify)', '', clean_test)
        clean_test = re.sub(r'(test|Test)$', '', clean_test)

        prod_lower = prod_name.lower()

        # 直接包含关系
        if prod_lower in clean_test:
            return 1.0
        if clean_test in prod_lower:
            return 0.9

        # 驼峰命名分解比较
        prod_words = self._split_camel_case(prod_name)
        test_words = self._split_camel_case(clean_test)

        if prod_words and test_words:
            common_words = set(w.lower() for w in prod_words) & set(w.lower() for w in test_words)
            total_words = set(w.lower() for w in prod_words) | set(w.lower() for w in test_words)
            if total_words:
                return len(common_words) / len(total_words)

        # 编辑距离
        return difflib.SequenceMatcher(None, prod_lower, clean_test).ratio()

    def _split_camel_case(self, name: str) -> List[str]:
        """分解驼峰命名"""
        import re
        return re.findall(r'[A-Z]?[a-z]+|[A-Z]+(?=[A-Z][a-z]|\b)', name)

    def _parameter_similarity(self, prod_params: List[str], test_params: List[str]) -> float:
        """参数相似度"""
        if not prod_params and not test_params:
            return 1.0
        if not prod_params or not test_params:
            return 0.0

        # 提取参数类型
        prod_types = [p.split()[0] for p in prod_params]
        test_types = [p.split()[0] for p in test_params]

        common_types = set(prod_types) & set(test_types)
        total_types = set(prod_types) | set(test_types)

        return len(common_types) / len(total_types) if total_types else 0.0

    def _get_negative_match_reason(self, prod_method: SingleMethod, test_method: SingleMethod, score: float) -> str:
        """获取negative匹配原因说明"""
        reasons = []

        if prod_method.name in test_method.clean_content:
            reasons.append(f"测试方法调用生产方法'{prod_method.name}'，但测试未同步更新")

        name_sim = self._semantic_name_similarity(prod_method.name, test_method.name)
        if name_sim > 0.8:
            reasons.append(f"方法名高度相似({name_sim:.2f})，但测试未同步更新")

        if not reasons:
            reasons.append(f"强匹配关系({score:.2f})，但测试未同步更新")

        return "; ".join(reasons)


class NegativeMethodPairExtractor:
    """基于javalang的Negative方法对提取器"""

    def __init__(self, github_tokens=None, output_base_dir: str = "extracted_method_pairs"):
        # 兼容原有的单token参数名
        if github_tokens is None:
            github_tokens = []

        # 使用改进后的GitHubAPIClient
        self.github_client = GitHubAPIClient(github_tokens)
        self.method_extractor = JavalangMethodExtractor()
        self.matcher = NegativeMethodMatcher()
        self.output_base_dir = output_base_dir

        # 创建基础输出目录
        os.makedirs(self.output_base_dir, exist_ok=True)

    def extract_negative_method_pairs(self, repo: str, commit_id: str, commit_id2: str,
                                      prod_file_path: str, test_file_path: str, isfound_reason: str) -> List[
        MethodPair]:
        """提取negative方法对的主函数，增加错误处理"""

        print(f"🔍 Analyzing negative sample commit with javalang: {commit_id[:8]}")

        try:
            # 获取commit信息
            commit_info = self.github_client.get_commit_info(repo, commit_id)
            parent_commit = commit_info['parents'][0]['sha']

            commit_info2 = self.github_client.get_commit_info(repo, commit_id2)
            parent_commit2 = commit_info2['parents'][0]['sha']

            print("📥 Fetching file contents...")

            # 获取文件内容，带错误处理
            try:
                old_prod_content = self.github_client.get_file_content(repo, prod_file_path, parent_commit)
            except Exception as e:
                print(f"❌ Failed to fetch old production file: {e}")
                return []

            try:
                new_prod_content = self.github_client.get_file_content(repo, prod_file_path, commit_id)
            except Exception as e:
                print(f"❌ Failed to fetch new production file: {e}")
                return []

            # 关键修复：分别获取测试文件的新旧版本，以获得准确的行号
            try:
                old_test_content = self.github_client.get_file_content(repo, test_file_path, parent_commit2)
            except Exception as e:
                print(f"❌ Failed to fetch old test file: {e}")
                return []

            try:
                new_test_content = self.github_client.get_file_content(repo, test_file_path, commit_id2)
            except Exception as e:
                print(f"❌ Failed to fetch new test file: {e}")
                return []

            print("🔧 Parsing methods with javalang...")

            # 使用javalang提取方法
            prod_old_methods = self.method_extractor.extract_methods_from_code(old_prod_content)
            prod_new_methods = self.method_extractor.extract_methods_from_code(new_prod_content)

            # 分别解析新旧测试方法以获得正确的行号
            test_old_methods = self.method_extractor.extract_methods_from_code(old_test_content)
            test_new_methods = self.method_extractor.extract_methods_from_code(new_test_content)

            print(f"   Old Production Code: {len(prod_old_methods)} methods")
            print(f"   New Production Code: {len(prod_new_methods)} methods")
            print(f"   Old Test Code: {len(test_old_methods)} methods")
            print(f"   New Test Code: {len(test_new_methods)} methods")

            # 更新匹配器调用
            pairs = self.matcher.find_negative_pairs(
                prod_old_methods, prod_new_methods, test_old_methods, test_new_methods
            )

            print(f"✅ Found {len(pairs)} negative method pairs (production method changed but related test not updated)")

            # 保存到新的文件夹结构
            if pairs:
                try:
                    self._save_negative_method_pairs_to_folders(pairs, repo, commit_id, parent_commit, commit_id2,
                                                                parent_commit2,
                                                                prod_file_path, test_file_path, commit_info,
                                                                isfound_reason)
                except Exception as e:
                    print(f"❌ Failed to save method pairs: {e}")

            return pairs

        except Exception as e:
            print(f"❌ Error occurred while extracting method pairs: {e}")
            import traceback
            traceback.print_exc()
            return []

    def _save_commit_message_file(self, commit_dir: str, repo: str, commit_info: dict):
        """保存commit信息到commitMessage.txt文件"""
        filename = os.path.join(commit_dir, "commitMessage.txt")

        # 提取commit信息
        commit_sha = commit_info['sha']
        author_name = commit_info['commit']['author']['name']
        commit_date = commit_info['commit']['author']['date']
        commit_message = commit_info['commit']['message']

        with open(filename, 'w', encoding='utf-8') as f:
            f.write(f"Repository: {repo}\n")
            f.write(f"Commit SHA: {commit_sha}\n")
            f.write(f"Author: {author_name}\n")
            f.write(f"Date: {commit_date}\n")
            f.write(f"Message:\n")
            f.write(f"{commit_message}")

    def _generate_github_urls(self, repo: str, commit_id: str, parent_commit: str, commit_id2: str, parent_commit2: str,
                              prod_file_path: str, test_file_path: str, pair: MethodPair) -> Dict[str, str]:
        """生成GitHub查看链接（行级定位）"""
        base_url = f"https://github.com/{repo}"

        urls = {
            "commit_url": f"{base_url}/commit/{commit_id}",
            "diff_url": f"{base_url}/commit/{commit_id}"
        }

        # 生产文件URLs（行级定位）
        if pair.prod_old and pair.prod_old.start_line:
            if pair.prod_old.start_line == pair.prod_old.end_line:
                urls[
                    "prod_file_old_url"] = f"{base_url}/blob/{parent_commit}/{prod_file_path}#L{pair.prod_old.start_line}"
            else:
                urls[
                    "prod_file_old_url"] = f"{base_url}/blob/{parent_commit}/{prod_file_path}#L{pair.prod_old.start_line}-L{pair.prod_old.end_line}"
        else:
            urls["prod_file_old_url"] = f"{base_url}/blob/{parent_commit}/{prod_file_path}"

        if pair.prod_new and pair.prod_new.start_line:
            if pair.prod_new.start_line == pair.prod_new.end_line:
                urls["prod_file_new_url"] = f"{base_url}/blob/{commit_id}/{prod_file_path}#L{pair.prod_new.start_line}"
            else:
                urls[
                    "prod_file_new_url"] = f"{base_url}/blob/{commit_id}/{prod_file_path}#L{pair.prod_new.start_line}-L{pair.prod_new.end_line}"
        else:
            urls["prod_file_new_url"] = f"{base_url}/blob/{commit_id}/{prod_file_path}"

        # 测试文件URLs（行级定位）- 现在行号是准确的
        # OLD TEST: 使用 pair.test_old 在 parent_commit2 中的实际行号
        if pair.test_old and pair.test_old.start_line:
            if pair.test_old.start_line == pair.test_old.end_line:
                urls[
                    "test_file_old_url"] = f"{base_url}/blob/{parent_commit2}/{test_file_path}#L{pair.test_old.start_line}"
            else:
                urls[
                    "test_file_old_url"] = f"{base_url}/blob/{parent_commit2}/{test_file_path}#L{pair.test_old.start_line}-L{pair.test_old.end_line}"
        else:
            urls["test_file_old_url"] = f"{base_url}/blob/{parent_commit2}/{test_file_path}"

        # NEW TEST: 使用 pair.test_new 在 commit_id2 中的实际行号
        if pair.test_new and pair.test_new.start_line:
            if pair.test_new.start_line == pair.test_new.end_line:
                urls["test_file_new_url"] = f"{base_url}/blob/{commit_id2}/{test_file_path}#L{pair.test_new.start_line}"
            else:
                urls[
                    "test_file_new_url"] = f"{base_url}/blob/{commit_id2}/{test_file_path}#L{pair.test_new.start_line}-L{pair.test_new.end_line}"
        else:
            urls["test_file_new_url"] = f"{base_url}/blob/{commit_id2}/{test_file_path}"

        return urls

    def _save_negative_method_pairs_to_folders(self, pairs: List[MethodPair], repo: str, commit_id: str,
                                               parent_commit: str, commit_id2: str, parent_commit2: str,
                                               prod_file_path: str, test_file_path: str,
                                               commit_info: dict, isfound_reason: str):
        """保存negative方法对到新的文件夹结构"""

        # 获取项目名称
        project_name = repo.split('/')[-1]

        # 创建项目文件夹
        project_dir = os.path.join(self.output_base_dir, project_name)
        os.makedirs(project_dir, exist_ok=True)

        # 创建commit文件夹 - 使用完整的commitID
        commit_dir = os.path.join(project_dir, commit_id)
        os.makedirs(commit_dir, exist_ok=True)

        # 保存commit信息文件
        self._save_commit_message_file(commit_dir, repo, commit_info)

        # 保存详细分析文件到commit文件夹
        self._save_detailed_analysis_file(commit_dir, pairs, repo, commit_id)

        for i, pair in enumerate(pairs, 1):
            # 创建样本文件夹
            sample_dir = os.path.join(commit_dir, str(i))
            os.makedirs(sample_dir, exist_ok=True)

            # 保存四个Java文件
            self._save_method_content(sample_dir, "old_product.java", pair.prod_old)
            self._save_method_content(sample_dir, "new_product.java", pair.prod_new)
            self._save_method_content(sample_dir, "old_test.java", pair.test_old)
            self._save_method_content(sample_dir, "new_test.java", pair.test_new)  # 内容和old_test.java相同

            # 保存label.txt - Negative样本标记为0
            with open(os.path.join(sample_dir, "label.txt"), 'w', encoding='utf-8') as f:
                f.write("0")

            # 生成GitHub链接（行级定位）
            github_urls = self._generate_github_urls(repo, commit_id, parent_commit, commit_id2, parent_commit2,
                                                     prod_file_path, test_file_path,
                                                     pair)

            # 创建详细的元数据
            metadata = self._create_negative_method_pair_metadata(
                repo, commit_id, parent_commit, prod_file_path, test_file_path,
                pair, github_urls, isfound_reason
            )

            # 保存setting.json (美观的JSON格式，有缩进)
            with open(os.path.join(sample_dir, "setting.json"), 'w', encoding='utf-8') as f:
                # 确保数据可JSON序列化
                metadata_dict = ensure_json_serializable(asdict(metadata))
                json.dump(metadata_dict, f, indent=4, ensure_ascii=False)

        print(f"📁 Negative method pairs saved to folder: {commit_dir}")
        print(f"   Total {len(pairs)} negative samples, each sample contains:")
        print(f"   - old_product.java, new_product.java (production method changed)")
        print(f"   - old_test.java, new_test.java (identical content, test method not updated)")
        print(f"   - label.txt (value = 0)")
        print(f"   - setting.json (detailed metadata with GitHub line-level links)")
        print(f"   - commitMessage.txt (commit information)")
        print(f"   - method_pairs_analysis.java (detailed analysis file)")

    def _save_detailed_analysis_file(self, commit_dir: str, pairs: List[MethodPair], repo: str, commit_id: str):
        """保存详细的分析文件到commit文件夹"""
        filename = os.path.join(commit_dir, "method_pairs_analysis.java")

        with open(filename, 'w', encoding='utf-8') as f:
            f.write(f"""/*
================================================================================
                    JAVALANG-BASED NEGATIVE METHOD PAIR EXTRACTION
================================================================================
Repository: {repo}
Commit: {commit_id}
Negative Method Pairs: {len(pairs)}

使用javalang进行精确的Java AST解析和方法提取
每个对包含一个发生变更的生产方法和一个相关但未同步更新的测试方法
这些是NEGATIVE样本，表示生产代码变更但相关测试代码未相应更新的情况
说明开发者可能忘记了更新相关的测试用例
================================================================================
*/

""")

            for i, pair in enumerate(pairs, 1):
                f.write(self._format_pair(i, pair))

    def _save_method_content(self, sample_dir: str, filename: str, method: Optional[SingleMethod]):
        """保存方法内容到文件"""
        filepath = os.path.join(sample_dir, filename)

        if method is None:
            content = "// Method not found in this version"
        else:
            content = method.raw_content

        with open(filepath, 'w', encoding='utf-8') as f:
            f.write(content)

    def _create_negative_method_pair_metadata(self, repo: str, commit_id: str,
                                              parent_commit: str, prod_file_path: str, test_file_path: str,
                                              pair: MethodPair, github_urls: Dict[str, str],
                                              isfound_reason: str) -> MethodPairMetadata:
        """创建negative方法对的详细元数据"""

        # 获取生产方法信息
        prod_method = pair.prod_new or pair.prod_old
        prod_change_type = self._get_change_type(pair.prod_old, pair.prod_new)

        # 获取测试方法信息
        test_method = pair.test_old  # 对于negative样本，test_old = test_new

        return MethodPairMetadata(
            repo_name=repo,
            commit_id=commit_id,
            parent_commit_id=parent_commit,
            prod_file_path=prod_file_path,
            test_file_path=test_file_path,

            # GitHub查看链接（行级定位）
            commit_url=github_urls["commit_url"],
            prod_file_old_url=github_urls["prod_file_old_url"],
            prod_file_new_url=github_urls["prod_file_new_url"],
            test_file_old_url=github_urls["test_file_old_url"],
            test_file_new_url=github_urls["test_file_new_url"],
            diff_url=github_urls["diff_url"],

            # 生产方法信息
            prod_method_name=prod_method.name,
            prod_method_signature=prod_method.signature,
            prod_old_start_line=pair.prod_old.start_line if pair.prod_old else None,
            prod_old_end_line=pair.prod_old.end_line if pair.prod_old else None,
            prod_new_start_line=pair.prod_new.start_line if pair.prod_new else None,
            prod_new_end_line=pair.prod_new.end_line if pair.prod_new else None,
            prod_parameters=prod_method.parameters,
            prod_return_type=prod_method.return_type,
            prod_modifiers=prod_method.modifiers,

            # 测试方法信息
            test_method_name=test_method.name,
            test_method_signature=test_method.signature,
            test_old_start_line=test_method.start_line,
            test_old_end_line=test_method.end_line,
            test_new_start_line=test_method.start_line,  # 相同内容
            test_new_end_line=test_method.end_line,  # 相同内容
            test_parameters=test_method.parameters,
            test_return_type=test_method.return_type,
            test_modifiers=test_method.modifiers,

            # 匹配信息
            match_score=pair.match_score,
            match_reason=pair.match_reason,

            # 变更类型
            prod_change_type=prod_change_type,
            test_change_type="unchanged",  # 测试方法未变更

            # Negative样本特殊标识
            sample_type="negative",
            isfound_reason=isfound_reason
        )

    def _get_change_type(self, old_method: Optional[SingleMethod],
                         new_method: Optional[SingleMethod]) -> str:
        """确定方法的变更类型"""
        if old_method is None and new_method is not None:
            return "added"
        elif old_method is not None and new_method is None:
            return "removed"
        elif old_method is not None and new_method is not None:
            return "modified"
        else:
            return "unknown"

    def _format_pair(self, pair_num: int, pair: MethodPair) -> str:
        """格式化方法对"""
        prod_name = (pair.prod_new or pair.prod_old).name
        test_name = pair.test_old.name

        return f"""
// ============================================================================
//                       NEGATIVE METHOD PAIR {pair_num}
// ============================================================================
// Production Method: {prod_name} (CHANGED)
// Test Method: {test_name} (UNCHANGED - SHOULD HAVE BEEN UPDATED)
// Match Score: {pair.match_score:.3f} (HIGH SCORE INDICATES STRONG RELATION)
// Match Reason: {pair.match_reason}
// ============================================================================

// OLD PRODUCTION METHOD:
{pair.prod_old.raw_content if pair.prod_old else "// [Method not found in old version]"}

// NEW PRODUCTION METHOD:
{pair.prod_new.raw_content if pair.prod_new else "// [Method removed in new version]"}

// OLD TEST METHOD (UNCHANGED):
{pair.test_old.raw_content}

// NEW TEST METHOD (SAME AS OLD - NOT UPDATED):
{pair.test_new.raw_content}

"""

    def _normalize_repository_name(self, repo_name: str) -> str:
        """标准化repository名称为owner/repo格式"""
        if "/" in repo_name:
            return repo_name  # 已经是完整格式

        # 根据项目名映射到完整的owner/repo格式
        repo_mapping = {
            "commons-math": "apache/commons-math",
            "commons-lang": "apache/commons-lang",
            "commons-collections": "apache/commons-collections",
            "james-project": "apache/james-project",
            "commons-configuration": "apache/commons-configuration",
            "cactoos": "yegor256/cactoos",
            "commons-compress": "apache/commons-compress",
            "biojava": "biojava/biojava",
            "flink" : "apache/flink",
            "ta4j": "ta4j/ta4j",
            "geode": "apache/geode",
            "mockito":"mockito/mockito",
            "commons-lang": "apache/commons-lang",
            "kafka" : "apache/kafka",
            "httpcomponents-client": "apache/httpcomponents-client",
            "checkstyle" : "checkstyle/checkstyle",
            "dubbo" : "apache/dubbo",
            # 可以根据需要添加更多映射
        }

        return repo_mapping.get(repo_name, repo_name)


# 使用示例
if __name__ == "__main__":
    # 配置信息 - 支持双token

    GITHUB_TOKENS = [
        os.getenv("GITHUB_TOKEN"),
        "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",  # 黄
    ]


    import json

    path = "./dubbo/POSITIVE"
    from_positive = True  # 设置为True以处理positive样本

    # 使用双token初始化
    extractor = NegativeMethodPairExtractor(
        github_tokens=GITHUB_TOKENS,  # 传入token列表
        output_base_dir="extracted_method_pairs_negative_enhanced"
    )

    # for file in sorted(os.listdir(path)[:1000]):
    for file in os.listdir(path)[:]:
        if file.endswith(".json"):
            # 修复：指定UTF-8编码读取JSON文件
            try:
                with open(os.path.join(path, file), 'r', encoding='utf-8') as f:
                    data = json.load(f)
            except UnicodeDecodeError:
                # 如果UTF-8失败，尝试其他编码
                print(f"⚠️  UTF-8 decoding failed, trying other encodings: {file}")

                try:
                    with open(os.path.join(path, file), 'r', encoding='gbk') as f:
                        data = json.load(f)
                except UnicodeDecodeError:
                    try:
                        with open(os.path.join(path, file), 'r', encoding='latin-1') as f:
                            data = json.load(f)
                    except Exception as e:
                        print(f"❌ Failed to read file {file}: {e}")
                        continue
            except json.JSONDecodeError as e:
                print(f"❌ JSON parsing error in file {file}: {e}")
                continue
            except Exception as e:
                print(f"❌ Failed to read file {file}: {e}")
                continue

            if from_positive:
                # if (data["prod_commitID"] != data["test_commitID"]):
                #     print(f"Skipping {file} due to different commit IDs")
                #     continue
                pass
            else:
                if data.get("isfound") == "not found test change":
                    print(f"Skipping {file}: isfound = '{data.get('isfound')}'")
                    continue

            print(f"Processing  sample: {file}...")

            # 从JSON中提取信息并修正repository格式
            REPO = extractor._normalize_repository_name(data["repository"])  # 修复repository格式
            COMMIT_ID = data["prod_commitID"]
            COMMIT_ID2 = data["test_commitID"]
            PROD_FILE = data["prod_path"]
            TEST_FILE = data["test_path"]
            ISFOUND_REASON = data["isfound"]

            print(f"Repository: {data['repository']} -> {REPO}")  # 显示格式转换

            try:
                pairs = extractor.extract_negative_method_pairs(REPO, COMMIT_ID, COMMIT_ID2, PROD_FILE, TEST_FILE,
                                                                ISFOUND_REASON)

                if pairs:
                    print(f"\n📋 Found negative method pairs (strongly related but test not updated):")
                    for i, pair in enumerate(pairs, 1):
                        prod_name = (pair.prod_new or pair.prod_old).name
                        test_name = pair.test_old.name
                        print(
                            f"  {i}. {prod_name} ↔ {test_name} (Score: {pair.match_score:.3f} - STRONG RELATION BUT TEST NOT UPDATED)")
                else:
                    print("❌ No valid negative method pairs found")


            except Exception as e:
                print(f"❌ Execution failed: {e}")
                import traceback

                traceback.print_exc()
                # 继续处理下一个文件而不是终止整个程序
                continue