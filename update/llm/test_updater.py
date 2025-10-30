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
        return """Please output clean and clear text content without markdown formatting. Return results in the following format, making sure to use complete tags, don't forget both the open Tags and the close tags,especially the </EXPLANATION> tag:
<TEST_CODE>
Updated test function code (pure code, without any explanatory text)
</TEST_CODE>

<EXPLANATION>
Detailed explanation of test function updates, including:
1. Identified main change points
2. Corresponding test update strategy
3. Specific content description of updates
</EXPLANATION>"""


class TestFunctionUpdater:
    def __init__(self,
                 api_key: str,
                 model_name: str = "gpt-4o-ca",
                 temperature: float = 0,
                 ):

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
        self.encoding = tiktoken.encoding_for_model("gpt-4o-2024-05-13")
        self.tokens = 0

    def _create_system_message(self) -> str:
        """创建系统消息"""
        return """You are a professional test code update assistant, skilled in function-level granular test code update tasks. Your task is to intelligently update corresponding test functions based on changes in production functions.

## Core Principles:
1. **Known necessity for test function updates**: It is known that test functions are outdated in some aspects and need updates to adapt to production function changes
2. **Minimize changes**: Only update necessary parts, maintain stability of test structure
3. **Cover change points**: Focus on the parts where production functions have changed, ensure these changes are thoroughly tested
4. **Code quality**: Generated test code should be clear, readable, and follow best practices

## Analysis Steps:
1. **Change identification**: Compare production functions before and after changes, identify key change points
2. **Impact assessment**: Evaluate the impact of these changes on test functions
3. **Test updates**: Update test functions based on change content
4. **Verification assurance**: Ensure new tests can verify all change points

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
- Test code section must be pure code, without any comment explanations, without @Test annotations
- Maintain original test naming style and structure, preserve indentation structure and hierarchy
- Explanation section should detail the reasons and strategies for updates
"""

    def _create_user_message(self,
                             method_diff_product: str,
                             original_test: str,
                             rag_sample_product_diff: str,
                             rag_sample_old_test: str,
                             rag_sample_new_test: str,
                             additional_request: str = "") -> str:
        """创建用户消息"""
        base_message = f"""Please analyze the following production function changes and update the corresponding test function:

## Diff of production function changes:
{method_diff_product}

## Test function :
{original_test}

Based on the production function changes, please update the test function to ensure it can thoroughly verify the new production function. Note to maintain the original style and structure of the test function, only update necessary parts.

## Here is some useful references for you to learn how to update the test function. The changes it makes to the test function may serve as inspiration for this case.
Reference 1:
### Diff of production function changes:
{rag_sample_product_diff[0]}
### Old test function:
{rag_sample_old_test[0]}
### New test function(after update):
{rag_sample_new_test[0]}

Reference 2:
### Diff of production function changes:
{rag_sample_product_diff[1]}
### Old test function:
{rag_sample_old_test[1]}
### New test function(after update):
{rag_sample_new_test[1]}

Reference 3:
### Diff of production function changes:
{rag_sample_product_diff[2]}
### Old test function:
{rag_sample_old_test[2]}
### New test function(after update):
{rag_sample_new_test[2]}
"""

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
                             method_diff_product: str,
                             original_test: str,
                             rag_sample_product_diff: List[str] ,
                             rag_sample_old_test: List[str],
                             rag_sample_new_test: List[str],
                             additional_request: str = "") -> TestUpdateResponse:
        """进行测试函数更新推理"""
        try:
            if not all([method_diff_product.strip(), original_test.strip()]):
                raise ValueError("All input parameters cannot be empty")

            self.logger.info("Starting test function update")

            # 创建当前用户消息
            current_user_message = self._create_user_message(
                method_diff_product, original_test,rag_sample_product_diff, rag_sample_old_test, rag_sample_new_test, additional_request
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

    def get_latest_explanation(self) -> str:
        """获取最新的解释"""
        if not self.conversation_history:
            return ""
        return self.conversation_history[-1]['parsed_response'].explanation

    def get_test_code_to_be_covered(self) -> str:
        if not self.conversation_history:
            return ""
        return self.conversation_history[-2]['parsed_response'].updated_test_code

    def get_total_tokens(self) -> int:
        """获取累计使用的token数量"""
        return self.tokens