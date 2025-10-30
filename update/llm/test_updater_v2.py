from langchain_openai import ChatOpenAI
from langchain_core.prompts import ChatPromptTemplate
from langchain_core.output_parsers import BaseOutputParser
from langchain_core.exceptions import OutputParserException
from langchain_core.messages import HumanMessage, AIMessage, SystemMessage
import json
import re
import logging
from typing import List, Dict, Any
import tiktoken


class TestUpdateResponse:
    def __init__(self, updated_test_code: str, explanation: str):
        self.updated_test_code = updated_test_code
        self.explanation = explanation

    def __str__(self):
        return f"TestUpdateResponse(test_code_length={len(self.updated_test_code)}, explanation_length={len(self.explanation)})"


class TestUpdateOutputParser(BaseOutputParser[TestUpdateResponse]):
    def parse(self, text: str) -> TestUpdateResponse:
        try:
            if text.strip().startswith('{'):
                data = json.loads(text)
                return TestUpdateResponse(
                    updated_test_code=data.get('updated_test_code', ''),
                    explanation=data.get('explanation', '')
                )

            test_code_match = re.search(r'<TEST_CODE>\s*(.*?)\s*</TEST_CODE>', text, re.DOTALL)
            explanation_match = re.search(r'<EXPLANATION>\s*(.*?)\s*</EXPLANATION>', text, re.DOTALL)

            if test_code_match and explanation_match:
                return TestUpdateResponse(
                    updated_test_code=test_code_match.group(1).strip(),
                    explanation=explanation_match.group(1).strip()
                )

            return TestUpdateResponse(
                updated_test_code="",
                explanation=f"Parsing error, original response: {text}"
            )

        except Exception as e:
            raise OutputParserException(f"Error parsing LLM output: {str(e)}")

    def get_format_instructions(self) -> str:
        return """Please output clean and clear text content without markdown formatting. Return results in the following format, making sure to use complete tags, don't forget both the open Tags and the close tags, especially the </EXPLANATION> tag:
<TEST_CODE>
Updated test function code (pure code, without any explanatory text)
</TEST_CODE>

<EXPLANATION>
Detailed explanation of test function updates, including:
1. Main change point identification based on diff analysis
2. Problem localization and solutions based on error messages
3. Precise repair strategies based on key code lines
4. Specific content description of updates and verification points
5. Real basis for each code change (to suppress hallucinations)
</EXPLANATION>"""


class TestFunctionUpdaterV2:
    """Test function updater based on diff and error information V2.0 with conversation history"""

    def __init__(self,
                 api_key: str,
                 model_name: str = "gpt-4o-2024-05-13",
                 temperature: float = 0):

        self.llm = ChatOpenAI(
            api_key=api_key,
            model=model_name,
            temperature=temperature,
        )

        self.output_parser = TestUpdateOutputParser()

        # 维护对话历史
        self.conversation_history: List[Dict[str, Any]] = []
        self.system_message = self._create_system_message()

        logging.basicConfig(level=logging.INFO)
        self.logger = logging.getLogger(__name__)
        self.encoding = tiktoken.encoding_for_model("gpt-4o")
        self.tokens = 0

    def _create_system_message(self) -> str:
        """创建系统消息"""
        return """You are a professional test code repair expert, skilled in precisely updating test functions based on code change diffs and test execution error messages. Your task is to analyze the impact of production code changes, combined with specific test failure errors, to intelligently repair and update test functions.

## Core Analysis Methods:
1. **Diff-driven analysis**: Precisely identify change points in production functions through diff
   - Parameter signature changes (addition, deletion, renaming, type changes)
   - Return value structure changes
   - Exception handling logic changes
   - Internal implementation logic adjustments
   - Dependency relationship changes

2. **Error-driven repair**: Precise localization based on actual error messages from test execution
   - Analyze error types (syntax errors, runtime errors, assertion failures, etc.)
   - Locate specific failing test steps
   - Identify root causes of errors
   - Develop targeted repair strategies

3. **Key line focus**: Focus on key error lines in test functions and their context
   - Analyze call logic of error lines
   - Check usage of related variables
   - Evaluate impact of repairs on other code

## Repair Priorities:
1. **High priority**: Errors directly causing test failures (based on error messages)
2. **Medium priority**: Mismatches due to production code changes (based on diff analysis)
3. **Low priority**: Code optimization and best practice improvements

## Repair Strategies:
- **Precise repair**: Only modify necessary parts, avoid over-modification
- **Error priority**: Prioritize solving actual errors, then optimize potential issues
- **Compatibility maintenance**: Maintain original structure and style of test functions
- **Comprehensive verification**: Ensure repairs can pass all related test scenarios

## Common Error Type Handling:
- **AttributeError/NameError**: Variable or method name changes, need to update calls
- **TypeError**: Parameter type or quantity mismatch, need to adjust parameters
- **AssertionError**: Expected result changes, need to update assertions
- **ImportError/ModuleNotFoundError**: Dependency changes, need to update imports
- **ValueError**: Input validation logic changes, need to adjust test data

## Output Requirements:
- Test code must be complete executable functions, without @Test annotations
- Maintain original indentation and code style
- Focus on updating the test method. If you find that some fields(used in the test method, but declared in the test class) are outdated, you should override the fields inside the test function instead of modifying the field declarations directly.
- Prioritize solving errors, ensure tests can execute normally
- Code should not contain any comments or explanatory text"""

    def _create_user_message(self,
                             function_diff: str,
                             current_test_function: str,
                             field_aligned: str,
                             test_error_message: str,
                             error_related_lines: str,
                             imports_analysis: str,
                             outdated_analysis: str = "",
                             file_diff: str = "",
                             repository_changes: str = "",
                             additional_request: str = "") -> str:
        """创建用户消息"""
        base_message = f"""Please analyze and repair the test function based on the following information:

## Diff of production function changes:
{function_diff}

## Current test function (to be updated):
{current_test_function}

## The current test function uses several fields declared in the test class. Their declarations are provided below to clarify the identifiers referenced in the test function: 
{field_aligned}

## Test function execution error message:
{test_error_message}

## Key error lines and their context in test function, lines marked with ★ are direct error lines, other lines are related to direct error lines:
{error_related_lines}

## The import statements from the test file where the test function originates:
{imports_analysis}

## Preliminary analysis of why test function is outdated, may be inaccurate, please refer to error messages. Also note to only modify necessary parts, avoid over-modification:
{outdated_analysis}

## Complete diff of file containing production function (supplementary context, may contain information needed to update test function):
{file_diff}

## Other interface changes related to test function in repository (supplementary context, may contain information needed to utilize in order to update test function:
{repository_changes}

## Analysis Requirements:
Handle errors first: First locate and solve problems directly causing test failures based on error messages
Diff verification: Verify specific changes in production function through diff information, ensure test covers all change points
Key line repair: Focus on code lines related to errors, perform precise repairs
Context integration: Combine file-level and repository-level changes to ensure completeness of repairs
Verification logic: Ensure repaired tests can correctly verify new behavior of production function

Please provide updated test function, focusing on solving current errors while adapting to production function changes."""

        if additional_request:
            base_message += f"\n\n## Additional Requirements:\n{additional_request}"

        base_message += f"\n\n{self.output_parser.get_format_instructions()}"
        return base_message

    def _build_messages_with_history(self, current_user_message: str) -> List:
        """构建包含历史的消息列表"""
        messages = [SystemMessage(content=self.system_message)]

        # 添加历史对话
        for item in self.conversation_history:
            messages.append(HumanMessage(content=item['user_message']))
            messages.append(AIMessage(content=item['ai_response']))

        # 添加当前用户消息
        messages.append(HumanMessage(content=current_user_message))

        return messages

    def update_test_function(self,
                             function_diff: str,
                             current_test_function: str,
                             field_aligned : str,
                             test_error_message: str,
                             error_related_lines: str,
                             imports_analysis :str,
                             outdated_analysis: str = "",
                             file_diff: str = "",
                             repository_changes: str = "",
                             additional_request: str = "") -> TestUpdateResponse:
        """
        Update test function based on diff and error information

        Args:
            function_diff: Diff format string of production function changes
            current_test_function: Content of current test function
            field_aligned : Field declaration related to the test method
            test_error_message: Error message from test function execution failure
            error_related_lines: Error lines and their associated lines in test function
            imports_analysis: Analysis of imports in the test file, may contain outdated imports or new dependencies
            outdated_analysis: Rough analysis information of why test function is outdated
            file_diff: Overall diff of file containing production function (optional)
            repository_changes: Other interface change information in repository (optional)
            additional_request: Additional requirements for this round (optional)

        Returns:
            TestUpdateResponse: Contains updated test code and explanation
        """

        try:
            # Validate required parameters
            required_params = {
                "function_diff": function_diff,
                "current_test_function": current_test_function,
            }

            for param_name, param_value in required_params.items():
                if not param_value.strip():
                    raise ValueError(f"Required parameter {param_name} cannot be empty")

            self.logger.info("Starting test function update based on diff and error information")

            # 创建当前用户消息
            current_user_message = self._create_user_message(
                function_diff, current_test_function, field_aligned, test_error_message,
                error_related_lines,imports_analysis, outdated_analysis, file_diff,
                repository_changes, additional_request
            )

            # 构建包含历史的消息
            messages = self._build_messages_with_history(current_user_message)
            input_tokens = self._count_tokens(messages)

            # 调用 LLM
            ai_response = self.llm.invoke(messages)
            ai_response_content = ai_response.content
            output_tokens = len(self.encoding.encode(ai_response_content))
            self.tokens += input_tokens + output_tokens

            # 解析响应
            parsed_response = self.output_parser.parse(ai_response_content)

            # 保存到历史
            self.conversation_history.append({
                'user_message': current_user_message,
                'ai_response': ai_response_content,
                'parsed_response': parsed_response
            })

            self.logger.info("Test function update completed")
            return parsed_response

        except Exception as e:
            self.logger.error(f"Error occurred while updating test function: {str(e)}")
            return TestUpdateResponse(
                updated_test_code="",
                explanation=f"Error occurred while updating test function: {str(e)}"
            )

    def _count_tokens(self, messages: List) -> int:
        token_count = 0
        for message in messages:
            # 每条消息有一些固定的 token 开销
            token_count += 4  # 消息格式的固定开销
            if hasattr(message, 'content'):
                token_count += len(self.encoding.encode(message.content))
        return token_count

    def continue_refinement(self, refinement_request: str) -> TestUpdateResponse:
        """基于历史进行进一步的优化"""
        try:
            if not self.conversation_history:
                raise ValueError("No previous conversation history found. Please run update_test_function first.")

            self.logger.info("Starting test function refinement")

            # 构建包含历史的消息
            messages = self._build_messages_with_history(refinement_request)
            input_tokens = self._count_tokens(messages)

            # 调用 LLM
            ai_response = self.llm.invoke(messages)
            ai_response_content = ai_response.content
            output_tokens = len(self.encoding.encode(ai_response_content))
            total_tokens = input_tokens + output_tokens

            # 解析响应
            parsed_response = self.output_parser.parse(ai_response_content)
            self.tokens += total_tokens

            # 保存到历史
            self.conversation_history.append({
                'user_message': refinement_request,
                'ai_response': ai_response_content,
                'parsed_response': parsed_response
            })

            self.logger.info("Test function refinement completed")
            return parsed_response

        except Exception as e:
            self.logger.error(f"Error occurred while refining test function: {str(e)}")
            return TestUpdateResponse(
                updated_test_code="",
                explanation=f"Error occurred while refining test function: {str(e)}"
            )

    def update_test_function_batch(self, test_cases: list) -> list:
        """
        Batch update multiple test functions

        Args:
            test_cases: List containing multiple test case information, each element is a dictionary containing required parameters

        Returns:
            list: List containing multiple TestUpdateResponse objects
        """
        results = []

        for i, test_case in enumerate(test_cases):
            self.logger.info(f"Processing test case {i + 1}/{len(test_cases)}")

            try:
                result = self.update_test_function(**test_case)
                results.append(result)
            except Exception as e:
                self.logger.error(f"Error processing test case {i + 1}: {str(e)}")
                results.append(TestUpdateResponse(
                    updated_test_code="",
                    explanation=f"Error processing test case: {str(e)}"
                ))

        return results

    def get_conversation_history(self) -> List[Dict[str, Any]]:
        """获取对话历史"""
        return self.conversation_history.copy()

    def clear_history(self):
        """清空对话历史"""
        self.conversation_history.clear()
        self.logger.info("Conversation history cleared")

    def get_latest_test_code(self) -> str:
        """获取最新的测试代码"""
        if not self.conversation_history:
            return ""
        return self.conversation_history[-1]['parsed_response'].updated_test_code

    def get_test_code_to_be_covered(self) -> str:
        if not self.conversation_history:
            return ""
        return self.conversation_history[-2]['parsed_response'].updated_test_code

    def get_latest_explanation(self) -> str:
        """获取最新的解释"""
        if not self.conversation_history:
            return ""
        return self.conversation_history[-1]['parsed_response'].explanation

    def get_total_tokens(self) -> int:
        """获取累计使用的token数量"""
        return self.tokens

