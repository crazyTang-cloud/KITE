import os


OPENAI_API_KEY = os.getenv("OPENAI_API_KEY", "your-openai-api-key")
DASHSCOPE_API_KEY = os.getenv("DASHSCOPE_API_KEY", "your-dashscope-api-key")
LLM_MODEL = os.getenv("LLM_MODEL", "gpt-4o-2024-05-13")
DEEPSEEK_MODEL = os.getenv("DEEPSEEK_MODEL", "deepseek-r1-distill-qwen-14b")
DEEPSEEK_MODEL_7B = os.getenv("DEEPSEEK_MODEL_7B", "deepseek-r1-distill-qwen-7b")
PROMPT_PATH = os.getenv("PROMPT_PATH", "prompts/test_outdated_prompt.txt")
PROMPT_PATH2 = os.getenv("PROMPT_PATH2", "prompts/assistant.txt")
PROMPT_PATH3 = os.getenv("PROMPT_PATH3", "prompts/negative_assistant.txt")
