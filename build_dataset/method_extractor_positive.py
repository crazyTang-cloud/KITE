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
import requests
from requests.adapters import HTTPAdapter
from urllib3.util.retry import Retry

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
    test_commit_id: str
    parent_test_commit_id: str
    prod_file_path: str
    test_file_path: str
    commit_url: str
    prod_file_old_url: str
    prod_file_new_url: str
    test_file_old_url: str
    test_file_new_url: str
    diff_url: str
    prod_method_name: str
    prod_method_signature: str
    prod_old_start_line: Optional[int]
    prod_old_end_line: Optional[int]
    prod_new_start_line: Optional[int]
    prod_new_end_line: Optional[int]
    prod_parameters: List[str]
    prod_return_type: str
    prod_modifiers: List[str]
    test_method_name: str
    test_method_signature: str
    test_old_start_line: Optional[int]
    test_old_end_line: Optional[int]
    test_new_start_line: Optional[int]
    test_new_end_line: Optional[int]
    test_parameters: List[str]
    test_return_type: str
    test_modifiers: List[str]
    match_score: float
    match_reason: str
    prod_change_type: str
    test_change_type: str
    relevance_score: float  # 测试变更与生产方法的相关性分数
    relevance_reason: str  # 相关性判断的详细原因
    relevance_threshold: float  # 使用的相关性阈值
    is_relevance_related: bool  # 是否通过相关性检查
    relevance_details: List[dict]  # 详细的变更行分析结果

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
    def __init__(self):
        pass
    def extract_methods_from_code(self, java_code: str) -> List[SingleMethod]:

        try:
            tree = javalang.parse.parse(java_code)
            methods = []
            for path, node in tree.filter(javalang.tree.MethodDeclaration):
                method = self._extract_single_method(java_code, node)
                if method:
                    methods.append(method)
            return methods
        except javalang.parser.JavaSyntaxError as e:
            print(f"⚠️  Java Syntax Error: {e}")
            return []
        except Exception as e:
            print(f"⚠️  Parsing Error: {e}")
            return []

    def _extract_single_method(self, java_code: str, method_node: javalang.tree.MethodDeclaration) -> Optional[
        SingleMethod]:
        try:
            lines = java_code.split('\n')
            start_line = method_node.position.line if method_node.position else 1
            end_line = self._find_method_end_line(lines, start_line, method_node.name)
            if end_line == -1:
                return None
            raw_content = '\n'.join(lines[start_line - 1:end_line])
            clean_content = self._remove_comments_from_method(raw_content)
            signature = self._build_method_signature(method_node)
            parameters = []
            if method_node.parameters:
                for param in method_node.parameters:
                    param_type = self._get_type_name(param.type)
                    parameters.append(f"{param_type} {param.name}")
            return_type = self._get_type_name(method_node.return_type) if method_node.return_type else "void"
            modifiers = list(method_node.modifiers) if method_node.modifiers else []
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
    def __init__(self, tokens=None):  # 改为支持多token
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

        # 创建带重试机制的session
        self.session = self._create_session_with_retries()

    def _create_session_with_retries(self):
        """创建带有重试机制的requests session"""
        session = requests.Session()

        # 定义重试策略
        retry_strategy = Retry(
            total=5,  # 总重试次数
            backoff_factor=1,  # 重试间隔倍数
            status_forcelist=[429, 500, 502, 503, 504],  # 需要重试的HTTP状态码
            allowed_methods=["HEAD", "GET", "OPTIONS"]  # 允许重试的HTTP方法
        )

        # 为http和https请求添加重试适配器
        adapter = HTTPAdapter(max_retries=retry_strategy)
        session.mount("http://", adapter)
        session.mount("https://", adapter)

        return session

    def _make_request_with_retry(self, url: str, params: dict = None, max_retries: int = 3):
        """带重试机制和token轮换的请求方法"""

        for attempt in range(max_retries):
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
                    print(f"🌐 Requesting API: {url} (Attempt {attempt + 1}/{max_retries}) [Token {token_id + 1}]")

                else:
                    print(f"🌐 Requesting API: {url} (Attempt {attempt + 1}/{max_retries})")

                response = self.session.get(url, headers=headers, params=params, timeout=30)

                # 更新token统计
                if token_id is not None:
                    self._update_token_stats(token_id, response.headers)

                # 特殊处理速率限制
                if response.status_code == 429:
                    if token_id is not None:
                        print(f"⚠️ Token {token_id + 1} has hit the rate limit")
                        # 标记当前token为耗尽状态
                        self.token_stats[token_id]['remaining'] = 0

                        # 如果有多个token，尝试下一个
                        if len(self.tokens) > 1:
                            print(f"🔄 Switching to the next token...")
                            continue

                    # 单token情况下的处理
                    reset_time = int(response.headers.get('X-RateLimit-Reset', 0))
                    current_time = int(time.time())
                    wait_time = max(reset_time - current_time, 60)
                    print(f"⏳ Rate limit reached, waiting {wait_time} seconds...")
                    time.sleep(wait_time)
                    continue

                response.raise_for_status()

                # 检查API限制（仅在单token或首次使用时显示）
                if len(self.tokens) <= 1:
                    remaining = response.headers.get('X-RateLimit-Remaining', '?')
                    print(f"   ✅ Request successful, remaining API quota: {remaining}")

                return response.json()

            except requests.exceptions.SSLError as e:
                if token_id is not None:
                    self._record_error(token_id)
                print(f"   ⚠️  SSL Error (Attempt {attempt + 1}): {e}")
                if attempt < max_retries - 1:
                    wait_time = (attempt + 1) * 2  # 递增等待时间：2s, 4s, 6s
                    print(f"   ⏳ Waiting {wait_time} seconds before retrying...")
                    time.sleep(wait_time)
                else:
                    raise

            except requests.exceptions.ConnectionError as e:
                if token_id is not None:
                    self._record_error(token_id)
                print(f"   ⚠️  Connection error (Attempt {attempt + 1}): {e}")
                if attempt < max_retries - 1:
                    wait_time = (attempt + 1) * 3  # 递增等待时间：3s, 6s, 9s
                    print(f"   ⏳ Waiting {wait_time} seconds before retrying...")
                    time.sleep(wait_time)
                else:
                    raise

            except requests.exceptions.Timeout as e:
                if token_id is not None:
                    self._record_error(token_id)
                print(f"   ⚠️  Connection Error (Attempt {attempt + 1}): {e}")
                if attempt < max_retries - 1:
                    wait_time = (attempt + 1) * 2
                    print(f"   ⏳ Waiting {wait_time} seconds before retrying...")
                    time.sleep(wait_time)
                else:
                    raise

            except requests.exceptions.HTTPError as e:
                if token_id is not None:
                    self._record_error(token_id)
                status_code = e.response.status_code if e.response else 'Unknown'
                print(f"   ❌ HTTP Error {status_code}: {e}")

                # 特殊处理API限制
                if status_code == 403:
                    reset_time = e.response.headers.get('X-RateLimit-Reset', '')
                    if reset_time:
                        import datetime
                        reset_dt = datetime.datetime.fromtimestamp(int(reset_time))
                        print(f"   ⏰ API rate limit reset time: {reset_dt}")

                raise  # HTTP错误不重试

            except Exception as e:
                if token_id is not None:
                    self._record_error(token_id)
                print(f"   ❌ Unknown error (Attempt {attempt + 1}): {e}")
                if attempt < max_retries - 1:
                    wait_time = (attempt + 1) * 2
                    print(f"   ⏳ Waiting {wait_time} seconds before retrying...")
                    time.sleep(wait_time)
                else:
                    raise

    def get_commit_info(self, repo: str, commit_id: str) -> dict:
        """获取commit信息（带重试）"""
        url = f"{self.base_url}/repos/{repo}/commits/{commit_id}"
        return self._make_request_with_retry(url)

    def get_file_content(self, repo: str, path: str, ref: str) -> str:
        """获取文件内容（带重试）"""
        url = f"{self.base_url}/repos/{repo}/contents/{path}"
        params = {'ref': ref}

        print(f"🔍 Requesting file: {repo}/{path} @ {ref}")

        data = self._make_request_with_retry(url, params)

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
            raise ValueError(f"❌ The path '{path}' is not a file. Detected type: {file_type}")

        # 检查文件大小
        size = data.get('size', 0)
        if size > 1024 * 1024:  # 1MB
            print(f"⚠️ Warning: File '{path}' size is {size} bytes")

        # 检查是否有content字段
        if 'content' not in data:
            if size > 1024 * 1024:  # 1MB
                raise ValueError(
                    f"❌ File '{path}' is too large ({size} bytes), GitHub API does not return the 'content' field.\n"
                    f"Download link: {data.get('download_url', 'N/A')}"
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
                print(f"⏳ All tokens exhausted, waiting {wait_time:.0f} seconds...")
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

    def _record_error(self, token_id):
        """记录token错误"""
        if token_id in self.token_stats:
            self.token_stats[token_id]['error_count'] += 1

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


class PreciseMethodMatcher:
    """精确的一对一方法匹配器"""

    def __init__(self):
        """初始化方法匹配器"""
        pass  # 基础版本不需要特殊初始化

    def find_one_to_one_pairs(self,
                              prod_old_methods: List[SingleMethod],
                              prod_new_methods: List[SingleMethod],
                              test_old_methods: List[SingleMethod],
                              test_new_methods: List[SingleMethod]) -> List[MethodPair]:
        """增强版的一对一精确匹配"""

        # 找到发生变更的方法
        changed_prod_methods = self._find_changed_methods(prod_old_methods, prod_new_methods)
        changed_test_methods = self._find_changed_methods(test_old_methods, test_new_methods)

        if self.debug:
            print(f"   🔍 Changed Methods Statistics:")
            print(f"      - Changed Production Methods: {len(changed_prod_methods)}")
            print(f"      - Changed Test Methods: {len(changed_test_methods)}")

        # 严格的一对一匹配
        pairs = []
        used_test_signatures = set()

        for prod_sig, (prod_old, prod_new) in changed_prod_methods.items():
            # 跳过测试方法
            current_prod = prod_new or prod_old
            if current_prod.is_test:
                continue

            best_match = None
            best_score = 0
            best_test_sig = None

            for test_sig, (test_old, test_new) in changed_test_methods.items():
                if test_sig in used_test_signatures:
                    continue

                # 必须是测试方法
                current_test = test_new or test_old
                if not current_test.is_test:
                    continue

                # 计算匹配分数（使用增强版本）
                score = self._calculate_precise_match_score(
                    current_prod, current_test, test_old, test_new
                )

                if score > best_score and score > 0.5:  # 严格阈值
                    best_score = score
                    best_match = (test_old, test_new)
                    best_test_sig = test_sig

            if best_match:
                pair = MethodPair(
                    prod_old=prod_old,
                    prod_new=prod_new,
                    test_old=best_match[0],
                    test_new=best_match[1],
                    match_reason=self._get_match_reason(current_prod, best_match[1] or best_match[0]),
                    match_score=best_score
                )
                pairs.append(pair)
                used_test_signatures.add(best_test_sig)

                if self.debug:
                    print(
                        f"   ✅ Match Found: {current_prod.name} ↔ {(best_match[1] or best_match[0]).name} (Score: {best_score:.3f})")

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

    def _calculate_precise_match_score(self, prod_method: SingleMethod, test_method: SingleMethod,
                                       test_old: SingleMethod = None, test_new: SingleMethod = None) -> float:
        """增强版的精确匹配分数计算"""
        score = 0.0

        # 1. 基础调用关系检查
        if prod_method.name in test_method.clean_content:
            base_score = 0.6

            # 2. 新增：检查测试变更是否真的与生产方法相关
            if test_old and test_new:
                is_related = self._is_test_change_related_to_prod_method(test_old, test_new, prod_method)

                if is_related:
                    score += base_score  # 真相关，给满分
                else:
                    score += base_score * 0.2  # 假相关，大幅降分
                    if self.debug:
                        print(f"      ⚠️  Test change is not related to production method '{prod_method.name}', lowering match score")

            else:
                score += base_score  # 无法判断时给满分

        # 3. 方法名语义相似度
        name_sim = self._semantic_name_similarity(prod_method.name, test_method.name)
        score += name_sim * 0.3

        # 4. 参数类型相似度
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

    def _get_match_reason(self, prod_method: SingleMethod, test_method: SingleMethod) -> str:
        """获取匹配原因说明"""
        reasons = []

        if prod_method.name in test_method.clean_content:
            reasons.append(f"测试方法调用生产方法'{prod_method.name}'")

        name_sim = self._semantic_name_similarity(prod_method.name, test_method.name)
        if name_sim > 0.8:
            reasons.append(f"方法名高度相似({name_sim:.2f})")

        if not reasons:
            reasons.append("基于启发式匹配")

        return "; ".join(reasons)


class JavalangMethodPairExtractor:
    """基于javalang的方法对提取器"""

    def __init__(self, github_token: str = None, output_base_dir: str = "extracted_method_pairs"):
        self.github_client = GitHubAPIClient(github_token)
        self.method_extractor = JavalangMethodExtractor()
        self.matcher = PreciseMethodMatcher()
        self.output_base_dir = output_base_dir

        # 创建基础输出目录
        os.makedirs(self.output_base_dir, exist_ok=True)

    def extract_method_pairs(self, repo: str, commit_id: str,commit_id2,
                             prod_file_path: str, test_file_path: str) -> List[MethodPair]:
        """提取方法对的主函数"""

        print(f"🔍 Analyzing commit with javalang: {commit_id[:8]}")

        # 获取commit信息
        commit_info = self.github_client.get_commit_info(repo, commit_id)
        parent_commit = commit_info['parents'][0]['sha']

        commit_info2 = self.github_client.get_commit_info(repo, commit_id2)
        parent_commit2 = commit_info2['parents'][0]['sha']

        print("📥 Retrieving file contents...")

        # 获取文件内容
        old_prod_content = self.github_client.get_file_content(repo, prod_file_path, parent_commit)
        new_prod_content = self.github_client.get_file_content(repo, prod_file_path, commit_id)
        old_test_content = self.github_client.get_file_content(repo, test_file_path, parent_commit2)
        new_test_content = self.github_client.get_file_content(repo, test_file_path, commit_id2)

        print("🔧 Parsing methods with javalang...")

        # 使用javalang提取方法
        prod_old_methods = self.method_extractor.extract_methods_from_code(old_prod_content)
        prod_new_methods = self.method_extractor.extract_methods_from_code(new_prod_content)
        test_old_methods = self.method_extractor.extract_methods_from_code(old_test_content)
        test_new_methods = self.method_extractor.extract_methods_from_code(new_test_content)

        print(f"   Old Production Code: {len(prod_old_methods)} methods")
        print(f"   New Production Code: {len(prod_new_methods)} methods")
        print(f"   Old Test Code: {len(test_old_methods)} methods")
        print(f"   New Test Code: {len(test_new_methods)} methods")

        # 精确匹配
        pairs = self.matcher.find_one_to_one_pairs(
            prod_old_methods, prod_new_methods,
            test_old_methods, test_new_methods
        )

        print(f"✅ Found {len(pairs)} precisely matched method pairs")


        # 保存到新的文件夹结构
        if pairs:
            self._save_method_pairs_to_folders(pairs, repo, commit_id, parent_commit,commit_id2,parent_commit2,
                                               prod_file_path, test_file_path, commit_info)

        return pairs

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
        """生成GitHub查看链接（行级定位）- 修复版本"""
        base_url = f"https://github.com/{repo}"

        urls = {
            "commit_url": f"{base_url}/commit/{commit_id}",
            "diff_url": f"{base_url}/commit/{commit_id}"
        }

        # 生产文件URLs（行级定位）- 使用正确的commit引用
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

        # 测试文件URLs（行级定位）- 关键修复：使用正确的测试文件commit引用
        if pair.test_old and pair.test_old.start_line:
            if pair.test_old.start_line == pair.test_old.end_line:
                # 修复：使用 parent_commit2 而不是 parent_commit
                urls[
                    "test_file_old_url"] = f"{base_url}/blob/{parent_commit2}/{test_file_path}#L{pair.test_old.start_line}"
            else:
                urls[
                    "test_file_old_url"] = f"{base_url}/blob/{parent_commit2}/{test_file_path}#L{pair.test_old.start_line}-L{pair.test_old.end_line}"
        else:
            urls["test_file_old_url"] = f"{base_url}/blob/{parent_commit2}/{test_file_path}"

        if pair.test_new and pair.test_new.start_line:
            if pair.test_new.start_line == pair.test_new.end_line:
                # 修复：使用 commit_id2 而不是 commit_id
                urls["test_file_new_url"] = f"{base_url}/blob/{commit_id2}/{test_file_path}#L{pair.test_new.start_line}"
            else:
                urls[
                    "test_file_new_url"] = f"{base_url}/blob/{commit_id2}/{test_file_path}#L{pair.test_new.start_line}-L{pair.test_new.end_line}"
        else:
            urls["test_file_new_url"] = f"{base_url}/blob/{commit_id2}/{test_file_path}"

        return urls

    def _save_method_pairs_to_folders(self, pairs: List[MethodPair], repo: str, commit_id: str,
                                      parent_commit: str, commit_id2: str, parent_commit2: str,
                                      prod_file_path: str, test_file_path: str, commit_info: dict):
        """保存方法对到新的文件夹结构"""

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
            self._save_method_content(sample_dir, "new_test.java", pair.test_new)

            # 保存label.txt
            with open(os.path.join(sample_dir, "label.txt"), 'w', encoding='utf-8') as f:
                f.write("1")

            # 生成GitHub链接（行级定位）- 传入正确的参数
            github_urls = self._generate_github_urls(repo, commit_id, parent_commit, commit_id2, parent_commit2,
                                                     prod_file_path, test_file_path, pair)

            # 创建详细的元数据 - 传入正确的参数
            metadata = self._create_method_pair_metadata(
                repo, commit_id, parent_commit, commit_id2, parent_commit2,
                prod_file_path, test_file_path, pair, github_urls
            )

            # 保存setting.json (美观的JSON格式，有缩进)
            with open(os.path.join(sample_dir, "setting.json"), 'w', encoding='utf-8') as f:
                # 确保数据可JSON序列化
                metadata_dict = ensure_json_serializable(asdict(metadata))
                json.dump(metadata_dict, f, indent=4, ensure_ascii=False)

        print(f"📁 Method pairs saved to folder: {commit_dir}")
        print(f"   Total {len(pairs)} samples, each sample contains:")
        print(f"   - old_product.java, new_product.java")
        print(f"   - old_test.java, new_test.java")
        print(f"   - label.txt (value = 1)")
        print(f"   - setting.json (detailed metadata with GitHub line-level links)")
        print(f"   - commitMessage.txt (commit information)")
        print(f"   - method_pairs_analysis.java (detailed analysis file)")

    def _save_detailed_analysis_file(self, commit_dir: str, pairs: List[MethodPair], repo: str, commit_id: str):
        """保存详细的分析文件到commit文件夹"""
        filename = os.path.join(commit_dir, "method_pairs_analysis.java")

        with open(filename, 'w', encoding='utf-8') as f:
            f.write(f"""/*
================================================================================
                    JAVALANG-BASED METHOD PAIR EXTRACTION
================================================================================
Repository: {repo}
Commit: {commit_id}
Method Pairs: {len(pairs)}

使用javalang进行精确的Java AST解析和方法提取
每个对包含一个生产方法和一个测试方法，都在此commit中发生了变更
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

    def _create_method_pair_metadata(self, repo: str, commit_id: str,
                                     parent_commit: str, commit_id2: str, parent_commit2: str,
                                     prod_file_path: str, test_file_path: str,
                                     pair: MethodPair, github_urls: Dict[str, str]) -> MethodPairMetadata:
        """创建方法对的详细元数据"""

        # 获取生产方法信息
        prod_method = pair.prod_new or pair.prod_old
        prod_change_type = self._get_change_type(pair.prod_old, pair.prod_new)

        # 获取测试方法信息
        test_method = pair.test_new or pair.test_old
        test_change_type = self._get_change_type(pair.test_old, pair.test_new)

        # 获取相关性分析信息
        relevance_info = getattr(pair, 'relevance_analysis', {
            'is_related': True,
            'score': 1.0,
            'reason': '未进行相关性分析',
            'threshold': 0.3,
            'details': []
        })

        return MethodPairMetadata(
            repo_name=repo,
            commit_id=commit_id,
            parent_commit_id=parent_commit,
            test_commit_id=commit_id2,
            parent_test_commit_id=parent_commit2,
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
            test_old_start_line=pair.test_old.start_line if pair.test_old else None,
            test_old_end_line=pair.test_old.end_line if pair.test_old else None,
            test_new_start_line=pair.test_new.start_line if pair.test_new else None,
            test_new_end_line=pair.test_new.end_line if pair.test_new else None,
            test_parameters=test_method.parameters,
            test_return_type=test_method.return_type,
            test_modifiers=test_method.modifiers,

            # 匹配信息
            match_score=pair.match_score,
            match_reason=pair.match_reason,

            # 变更类型
            prod_change_type=prod_change_type,
            test_change_type=test_change_type,

            # === 相关性分析信息 ===
            relevance_score=relevance_info['score'],
            relevance_reason=relevance_info['reason'],
            relevance_threshold=relevance_info['threshold'],
            is_relevance_related=relevance_info['is_related'],
            relevance_details=relevance_info['details']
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
        test_name = (pair.test_new or pair.test_old).name

        return f"""
// ============================================================================
//                            METHOD PAIR {pair_num}
// ============================================================================
// Production Method: {prod_name}
// Test Method: {test_name}
// Match Score: {pair.match_score:.3f}
// Match Reason: {pair.match_reason}
// ============================================================================

// OLD PRODUCTION METHOD:
{pair.prod_old.raw_content if pair.prod_old else "// [Method not found in old version]"}

// NEW PRODUCTION METHOD:
{pair.prod_new.raw_content if pair.prod_new else "// [Method removed in new version]"}

// OLD TEST METHOD:
{pair.test_old.raw_content if pair.test_old else "// [Method not found in old version]"}

// NEW TEST METHOD:
{pair.test_new.raw_content if pair.test_new else "// [Method removed in new version]"}

"""


class EnhancedPreciseMethodMatcher(PreciseMethodMatcher):
    """增强的精确方法匹配器，支持测试变更相关性判断"""

    def __init__(self, debug: bool = False, relevance_threshold: float = 0.3):
        super().__init__()
        self.debug = debug
        self.relevance_threshold = relevance_threshold

    # 保持原有的 _calculate_precise_match_score 方法不变
    def _calculate_precise_match_score(self, prod_method: SingleMethod, test_method: SingleMethod,
                                       test_old: SingleMethod = None, test_new: SingleMethod = None) -> float:
        """保持原有的精确匹配分数计算逻辑"""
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

    def find_one_to_one_pairs(self,
                              prod_old_methods: List[SingleMethod],
                              prod_new_methods: List[SingleMethod],
                              test_old_methods: List[SingleMethod],
                              test_new_methods: List[SingleMethod]) -> List[MethodPair]:
        """增强版的一对一精确匹配：先用原逻辑筛选，再用相关性过滤"""

        # 找到发生变更的方法
        changed_prod_methods = self._find_changed_methods(prod_old_methods, prod_new_methods)
        changed_test_methods = self._find_changed_methods(test_old_methods, test_new_methods)

        if self.debug:
            print(f"   🔍 Changed Methods Statistics:")
            print(f"      - Changed Production Methods: {len(changed_prod_methods)}")
            print(f"      - Changed Test Methods: {len(changed_test_methods)}")
        else:
            print(f"   Changed Production Methods: {len(changed_prod_methods)}")
            print(f"   Changed Test Methods: {len(changed_test_methods)}")

        # 第一轮：使用原有逻辑进行匹配（0.5分阈值）
        initial_pairs = []
        used_test_signatures = set()

        for prod_sig, (prod_old, prod_new) in changed_prod_methods.items():
            # 跳过测试方法
            current_prod = prod_new or prod_old
            if current_prod.is_test:
                continue

            best_match = None
            best_score = 0
            best_test_sig = None

            for test_sig, (test_old, test_new) in changed_test_methods.items():
                if test_sig in used_test_signatures:
                    continue

                # 必须是测试方法
                current_test = test_new or test_old
                if not current_test.is_test:
                    continue

                # 使用原有的匹配分数计算（不传入test_old和test_new）
                score = self._calculate_precise_match_score(current_prod, current_test)

                if score > best_score and score > 0.5:  # 原有的0.5阈值
                    best_score = score
                    best_match = (test_old, test_new)
                    best_test_sig = test_sig

            if best_match:
                # 创建带有占位符相关性信息的方法对
                pair = MethodPair(
                    prod_old=prod_old,
                    prod_new=prod_new,
                    test_old=best_match[0],
                    test_new=best_match[1],
                    match_reason=self._get_match_reason(current_prod, best_match[1] or best_match[0]),
                    match_score=best_score
                )
                # 添加相关性分析信息到pair对象
                pair.relevance_analysis = None  # 暂时占位
                initial_pairs.append(pair)
                used_test_signatures.add(best_test_sig)

        if self.debug:
            print(f"   ✅ First round matching completed: {len(initial_pairs)} candidate method pairs found")

        # 第二轮：对候选方法对进行相关性过滤
        final_pairs = []
        filtered_count = 0

        for pair in initial_pairs:
            current_prod = pair.prod_new or pair.prod_old

            # 检查测试变更是否与生产方法相关
            relevance_analysis = self._is_test_change_related_to_prod_method(
                pair.test_old, pair.test_new, current_prod
            )

            # 将相关性分析结果保存到pair对象中
            pair.relevance_analysis = relevance_analysis

            if relevance_analysis['is_related']:
                final_pairs.append(pair)
                if self.debug:
                    print(f"   ✅ Kept: {current_prod.name} ↔ {(pair.test_new or pair.test_old).name} (Related)")

            else:
                filtered_count += 1
                if self.debug:
                    print(f"   ❌ Filtered out: {current_prod.name} ↔ {(pair.test_new or pair.test_old).name} (Not Related)")


        if self.debug:
            print(f"   📊 Relevance Filtering Result:")
            print(f"      - Candidate Method Pairs: {len(initial_pairs)}")
            print(f"      - Filtered Out: {filtered_count}")
            print(f"      - Final Retained: {len(final_pairs)}")

        else:
            print(f"   📊 Relevance Filtering: {len(initial_pairs)} → {len(final_pairs)} (Filtered out {filtered_count})")


        return final_pairs

    def _get_changed_lines_with_context(self, old_content: str, new_content: str) -> dict:
        """获取发生变更的行，包括上下文信息"""

        old_lines = old_content.split('\n')
        new_lines = new_content.split('\n')

        # 使用difflib获取详细的行级差异
        differ = difflib.unified_diff(old_lines, new_lines, lineterm='', n=1)

        changes = {
            'added_lines': [],  # 新增的行
            'removed_lines': [],  # 删除的行
            'context_lines': []  # 变更周围的上下文行
        }

        for line in differ:
            if line.startswith('+') and not line.startswith('+++'):
                changes['added_lines'].append(line[1:])  # 去掉'+'前缀
            elif line.startswith('-') and not line.startswith('---'):
                changes['removed_lines'].append(line[1:])  # 去掉'-'前缀
            elif line.startswith(' '):  # 上下文行
                changes['context_lines'].append(line[1:])

        return changes

    def _is_direct_method_call(self, line: str, method_name: str) -> bool:
        """判断是否直接调用了方法"""

        # 匹配各种调用模式
        patterns = [
            fr'\b{re.escape(method_name)}\s*\(',  # methodName(
            fr'\.{re.escape(method_name)}\s*\(',  # obj.methodName(
            fr'->{re.escape(method_name)}\s*\(',  # obj->methodName(
            fr'::{re.escape(method_name)}\s*\('  # Class::methodName(
        ]

        for pattern in patterns:
            if re.search(pattern, line, re.IGNORECASE):
                return True

        return False

    def _is_assertion_about_method(self, line: str, method_name: str) -> bool:
        """判断是否是关于方法结果的断言"""

        assertion_keywords = ['assert', 'expect', 'verify', 'should', 'check']

        # 检查是否包含断言关键字
        has_assertion = any(keyword in line.lower() for keyword in assertion_keywords)

        if not has_assertion:
            return False

        # 检查断言是否与方法相关
        # 1. 直接断言方法调用结果
        if f'{method_name}(' in line:
            return True

        # 2. 断言方法相关的变量
        method_root = method_name.lower().replace('get', '').replace('set', '').replace('is', '')
        if len(method_root) > 2 and method_root in line.lower():
            return True

        return False

    def _is_parameter_setup_for_method(self, line: str, prod_method: SingleMethod) -> bool:
        """改进版：判断是否是为方法设置参数"""

        line_clean = line.strip().lower()
        method_name = prod_method.name.lower()

        # 1. 检查是否是直接为该方法准备参数的语句
        # 匹配模式：变量名 = 值; (变量名与方法或参数相关)
        assignment_pattern = r'(\w+)\s*=\s*[^=]'
        assignments = re.findall(assignment_pattern, line_clean)

        for param in prod_method.parameters:
            param_parts = param.split()
            if len(param_parts) >= 2:
                param_type = param_parts[0].lower()
                param_name = param_parts[1].lower()

                # 2. 更精确的参数相关性判断
                for var_name in assignments:
                    # 2.1 变量名直接匹配参数名
                    if var_name == param_name:
                        return True

                    # 2.2 变量名包含方法名相关的词汇
                    method_keywords = self._extract_method_keywords(method_name)
                    if any(keyword in var_name for keyword in method_keywords):
                        return True

                    # 2.3 变量名包含参数名的核心词汇
                    param_keywords = self._extract_param_keywords(param_name)
                    if any(keyword in var_name for keyword in param_keywords):
                        return True

        # 3. 检查是否是配置/设置方法调用
        setup_patterns = [
            rf'set\w*{re.escape(method_name)}',  # setDiscardCount()
            rf'{re.escape(method_name)}\w*config',  # discardConfig()
            rf'config\w*{re.escape(method_name)}',  # configDiscard()
        ]

        for pattern in setup_patterns:
            if re.search(pattern, line_clean):
                return True

        return False

    def _extract_method_keywords(self, method_name: str) -> List[str]:
        """从方法名提取关键词"""
        # 分解驼峰命名并提取有意义的词汇
        words = re.findall(r'[A-Z]?[a-z]+|[A-Z]+(?=[A-Z][a-z]|\b)', method_name)

        # 过滤掉常见的无意义词汇
        stopwords = {'get', 'set', 'is', 'has', 'do', 'make', 'create', 'update', 'delete'}
        keywords = [word.lower() for word in words if word.lower() not in stopwords and len(word) > 2]

        return keywords

    def _extract_param_keywords(self, param_name: str) -> List[str]:
        """从参数名提取关键词"""
        # 分解参数名
        words = re.findall(r'[A-Z]?[a-z]+|[A-Z]+(?=[A-Z][a-z]|\b)', param_name)
        keywords = [word.lower() for word in words if len(word) > 2]

        return keywords

    def _is_variable_assignment_from_method(self, line: str, method_name: str) -> bool:
        """判断是否是从方法调用中赋值变量"""

        # 匹配赋值模式: variable = methodName(...)
        pattern = rf'\w+\s*=.*{re.escape(method_name)}\s*\('
        return bool(re.search(pattern, line, re.IGNORECASE))

    def _is_comment_about_method(self, line: str, method_name: str) -> bool:
        """判断是否是关于方法的注释"""

        comment_indicators = ['//', '/*', '*', '#']
        is_comment = any(indicator in line for indicator in comment_indicators)

        return is_comment and method_name.lower() in line.lower()

    def _calculate_line_relevance(self, line: str, prod_method: SingleMethod) -> float:
        """改进版：计算单行代码与生产方法的相关性"""

        line_clean = line.strip()
        if not line_clean:
            return 0.0

        prod_name = prod_method.name

        # 1. 直接调用生产方法 (最高相关性)
        if self._is_direct_method_call(line_clean, prod_name):
            return 1.0

        # 2. 断言验证生产方法的结果 (高相关性)
        if self._is_assertion_about_method(line_clean, prod_name):
            return 0.9

        # 3. 变量赋值涉及生产方法 (高相关性)
        if self._is_variable_assignment_from_method(line_clean, prod_name):
            return 0.8

        # 4. 真正的参数设置 (中等相关性) - 使用改进后的判断
        if self._is_parameter_setup_for_method(line_clean, prod_method):
            return 0.7

        # 5. 方法相关的配置/初始化
        if self._is_method_related_setup(line_clean, prod_method):
            return 0.6

        # 6. 其他间接关系 - 降低权重
        if prod_name.lower() in line_clean.lower():
            return 0.3  # 从0.4降低到0.3

        # 7. 注释中提到生产方法 (低相关性)
        if self._is_comment_about_method(line_clean, prod_name):
            return 0.2  # 从0.3降低到0.2

        return 0.0  # 无关

    def _is_method_related_setup(self, line: str, prod_method: SingleMethod) -> bool:
        """新增：判断是否是方法相关的配置/初始化"""

        line_lower = line.lower()
        method_name = prod_method.name.lower()

        # 检查是否是测试准备阶段的相关设置
        setup_indicators = [
            'setup', 'init', 'prepare', 'config', 'before',
            'arrange', 'given', 'when'  # BDD风格
        ]

        method_keywords = self._extract_method_keywords(method_name)

        # 如果行中同时包含设置指示词和方法关键词
        has_setup = any(indicator in line_lower for indicator in setup_indicators)
        has_method_keyword = any(keyword in line_lower for keyword in method_keywords)

        return has_setup and has_method_keyword

    def _analyze_change_relevance_detailed(self, changes: dict, prod_method: SingleMethod) -> dict:
        """分析变更与生产方法的相关性，返回详细信息"""

        max_relevance = 0.0
        total_changes = len(changes['added_lines']) + len(changes['removed_lines'])
        relevance_details = []

        if total_changes == 0:
            return {
                'max_score': 0.0,
                'reason': '无变更行',
                'details': []
            }

        # 分析新增和删除的行，找出最大相关性
        for line in changes['added_lines'] + changes['removed_lines']:
            line_clean = line.strip()
            if not line_clean:
                continue

            relevance = self._calculate_line_relevance(line_clean, prod_method)
            reason = self._get_line_relevance_reason(line_clean, prod_method, relevance)

            # 记录详细信息
            relevance_details.append({
                'line': line_clean[:100] + ('...' if len(line_clean) > 100 else ''),  # 限制长度
                'score': relevance,
                'reason': reason
            })

            max_relevance = max(max_relevance, relevance)

        # 生成总体原因说明
        if max_relevance == 0.0:
            overall_reason = "所有变更行都与生产方法无关"
        else:
            # 找到最高分的行和原因
            max_detail = max(relevance_details, key=lambda x: x['score'])
            overall_reason = f"最相关变更: {max_detail['reason']} (分数: {max_relevance:.2f})"

        return {
            'max_score': max_relevance,
            'reason': overall_reason,
            'details': relevance_details
        }

    def _get_line_relevance_reason(self, line: str, prod_method: SingleMethod, score: float) -> str:
        """获取单行相关性的判断原因"""

        prod_name = prod_method.name

        if score == 1.0 and self._is_direct_method_call(line, prod_name):
            return f"直接调用生产方法'{prod_name}'"
        elif score == 0.9 and self._is_assertion_about_method(line, prod_name):
            return f"断言验证生产方法'{prod_name}'的结果"
        elif score == 0.8 and self._is_variable_assignment_from_method(line, prod_name):
            return f"从生产方法'{prod_name}'赋值给变量"
        elif score == 0.7 and self._is_parameter_setup_for_method(line, prod_method):
            return f"设置生产方法'{prod_name}'的参数"
        elif score == 0.4 and prod_name.lower() in line.lower():
            return f"间接提及生产方法'{prod_name}'"
        elif score == 0.3 and self._is_comment_about_method(line, prod_name):
            return f"注释中提到生产方法'{prod_name}'"
        else:
            return "与生产方法无关"

    def _is_test_change_related_to_prod_method(self,
                                               test_old: SingleMethod,
                                               test_new: SingleMethod,
                                               prod_method: SingleMethod) -> dict:
        """主函数：判断测试变更是否与生产方法相关，返回详细信息"""

        if not test_old or not test_new:
            return {
                'is_related': True,
                'score': 1.0,
                'reason': '新增或删除的测试方法，假设相关',
                'threshold': self.relevance_threshold,
                'details': []
            }

        # 1. 获取变更行
        changes = self._get_changed_lines_with_context(
            test_old.clean_content,
            test_new.clean_content
        )

        # 2. 分析相关性（最大值模式）- 获取详细信息
        relevance_analysis = self._analyze_change_relevance_detailed(changes, prod_method)
        max_relevance_score = relevance_analysis['max_score']

        # 3. 应用阈值判断
        is_related = max_relevance_score >= self.relevance_threshold

        # 4. 调试输出
        if self.debug:
            print(f"      📊 Test Change Relevance Analysis (Max Score Mode):")
            print(f"         - Production Method: {prod_method.name}")
            print(f"         - Total Changed Lines: {len(changes['added_lines']) + len(changes['removed_lines'])}")
            print(f"         - Added Lines: {len(changes['added_lines'])}")
            print(f"         - Removed Lines: {len(changes['removed_lines'])}")
            print(f"         - Max Relevance Score: {max_relevance_score:.3f}")
            print(f"         - Threshold: {self.relevance_threshold}")
            print(f"         - Result: {'✅ Related' if is_related else '❌ Not Related'}")
            print(f"         - Reason: {relevance_analysis['reason']}")

            if max_relevance_score > 0:
                print(f"         - 相关变更详情:")
                # 显示前5个最相关的行
                sorted_details = sorted(relevance_analysis['details'], key=lambda x: x['score'], reverse=True)
                for i, detail in enumerate(sorted_details[:5]):
                    if detail['score'] > 0:
                        print(
                            f"           {i + 1}. [{detail['score']:.2f}] {detail['line'][:60]}{'...' if len(detail['line']) > 60 else ''}")
                        print(f"              原因: {detail['reason']}")

                if len([d for d in sorted_details if d['score'] > 0]) > 5:
                    remaining = len([d for d in sorted_details if d['score'] > 0]) - 5
                    print(f"           ... 还有 {remaining} 行相关变更")

        return {
            'is_related': is_related,
            'score': max_relevance_score,
            'reason': relevance_analysis['reason'],
            'threshold': self.relevance_threshold,
            'details': relevance_analysis['details']
        }


class EnhancedJavalangMethodPairExtractor(JavalangMethodPairExtractor):
    """增强的方法对提取器，支持多token"""

    def __init__(self, github_tokens=None, output_base_dir: str = "extracted_method_pairs",
                 debug: bool = False, relevance_threshold: float = 0.3):

        # 兼容原有的单token参数名
        if github_tokens is None:
            github_tokens = []

        # 使用支持多token的GitHubAPIClient
        self.github_client = GitHubAPIClient(github_tokens)  # 传入token列表
        self.method_extractor = JavalangMethodExtractor()

        # 使用增强版的匹配器
        self.matcher = EnhancedPreciseMethodMatcher(debug=debug, relevance_threshold=relevance_threshold)
        self.debug = debug
        self.output_base_dir = output_base_dir

        # 创建基础输出目录
        os.makedirs(self.output_base_dir, exist_ok=True)

    def extract_method_pairs(self, repo: str, commit_id: str, commit_id2: str,
                             prod_file_path: str, test_file_path: str) -> List[MethodPair]:
        """增强版的方法对提取，支持多token"""

        if self.debug:
            print(f"🔍 Analyzing commit with enhanced javalang: {commit_id[:8]}")
            print(f"   Relevance Threshold: {self.matcher.relevance_threshold}")
            if len(self.github_client.tokens) > 1:
                print(f"   Using {len(self.github_client.tokens)} GitHub Tokens")

        # 调用父类的方法，但使用增强版的matcher和多token client
        return super().extract_method_pairs(repo, commit_id, commit_id2, prod_file_path, test_file_path)




if __name__ == "__main__":

    GITHUB_TOKENS = [
        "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", # 路
        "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",  # 刘
    ]



    REPO = "apache/dubbo"  # 示例项目

    import json

    path = "./dubbo/POSITIVE"
    from_negative = False  # 是否从负样本目录提取

    # 创建增强的提取器，使用多token
    extractor = EnhancedJavalangMethodPairExtractor(
        github_tokens=GITHUB_TOKENS,  # 传入token列表
        output_base_dir="extracted_method_pairs_positive_enhanced",
        debug=True,  # 启用调试输出
        relevance_threshold=0.1  # 相关性阈值
    )

    # 处理文件的循环
    processed_count = 0
    error_count = 0

    for file in os.listdir(path)[:]:
        print("=" * 60)
        print(f"📂 Processing file: {file} ({processed_count + 1}/all)")

        if file.endswith(".json"):
            try:
                # 读取JSON文件（保持原有的编码处理逻辑）
                try:
                    with open(os.path.join(path, file), 'r', encoding='utf-8') as f:
                        data = json.load(f)
                except UnicodeDecodeError:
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
                            error_count += 1
                            continue
                except json.JSONDecodeError as e:
                    print(f"❌ JSON parsing error in file {file}: {e}")
                    error_count += 1
                    continue
                except Exception as e:
                    print(f"❌ Failed to load file {file}: {e}")
                    error_count += 1
                    continue

                # 原有的过滤逻辑
                if from_negative:
                    if (data["isfound"] == "not found test change"):
                        print(f"⏭️  Skip {file} (not found test change)")
                        continue
                else:
                    # if (data["prod_commitID"] != data["test_commitID"]):
                    #     print(f"⏭️  跳过 {file} (commit ID不匹配)")
                    #     continue
                    pass

                print(f"🔄 Processing sample: {file}")
                COMMIT_ID = data["prod_commitID"]
                COMMIT_ID2 = data["test_commitID"]
                PROD_FILE = data["prod_path"]
                TEST_FILE = data["test_path"]

                try:
                    pairs = extractor.extract_method_pairs(REPO, COMMIT_ID, COMMIT_ID2, PROD_FILE, TEST_FILE)

                    if pairs:
                        print(f"\n📋 Precisely Matched Method Pairs:")
                        for i, pair in enumerate(pairs, 1):
                            prod_name = (pair.prod_new or pair.prod_old).name
                            test_name = (pair.test_new or pair.test_old).name
                            print(f"  {i}. {prod_name} ↔ {test_name} (Score: {pair.match_score:.3f})")
                    else:
                        print("❌ No matching method pairs found")

                    processed_count += 1

                except requests.exceptions.SSLError as e:
                    print(f"❌ SSL Connection Error: {file} - {e}")
                    print("   🔄 Skipping this file, continuing with the next one...")
                    error_count += 1
                    continue

                except requests.exceptions.ConnectionError as e:
                    print(f"❌ Network Connection Error: {file} - {e}")
                    print("   🔄 Skipping this file, continuing with the next one...")
                    error_count += 1
                    continue

                except requests.exceptions.HTTPError as e:
                    print(f"❌ HTTP Error: {file} - {e}")
                    if e.response and e.response.status_code == 403:
                        print("   ⏰ Possible API rate limit, but multiple tokens should handle it automatically")
                    error_count += 1
                    continue

                except Exception as e:
                    print(f"❌ Failed to process file: {file} - {e}")
                    error_count += 1
                    continue

            except Exception as e:
                print(f"❌ Failed to read file: {file} - {e}")
                error_count += 1
                continue

    # 最终统计和token使用报告
    print("\n" + "=" * 80)
    print("🏁 Batch Processing Completed!")
    print(f"📊 Processing Summary:")
    print(f"   Successfully Processed: {processed_count} files")
    print(f"   Failed/Skipped: {error_count} files")
    print(f"   Success Rate: {processed_count / (processed_count + error_count) * 100:.1f}%")

    # 打印token使用统计
    extractor.github_client.print_usage_summary()