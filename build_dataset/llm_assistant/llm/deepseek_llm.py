from langchain_openai import ChatOpenAI

def get_llm(api_key: str, model: str = "deepseek-r1-distill-qwen-14b"):
    return ChatOpenAI(
        openai_api_key=api_key,
        model=model,
        temperature=0,
        base_url="https://dashscope.aliyuncs.com/compatible-mode/v1"  # 阿里云兼容OpenAI的API端点
    )