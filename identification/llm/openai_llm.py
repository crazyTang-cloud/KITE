from langchain_openai import ChatOpenAI

def get_llm(api_key: str, model: str = "gpt-4o-ca"):
    return ChatOpenAI(openai_api_key=api_key, model=model,temperature=0)

