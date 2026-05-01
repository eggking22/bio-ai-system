import json
import re
from loguru import logger
from zhipuai import ZhipuAI
from app.config import settings

_client = None


def get_client() -> ZhipuAI:
    global _client
    if _client is None:
        _client = ZhipuAI(api_key=settings.zhipuai_api_key)
    return _client


def call_llm(
    prompt: str,
    model: str = "glm-4-flash",
    max_tokens: int = 1024,
    system: str = None,
) -> str:
    client = get_client()

    messages = []
    if system:
        messages.append({"role": "system", "content": system})
    messages.append({"role": "user", "content": prompt})

    logger.debug(f"调用ZhipuAI | model={model} | prompt前50字: {prompt[:50]}...")

    response = client.chat.completions.create(
        model=model,
        messages=messages,
        max_tokens=max_tokens,
    )

    result = response.choices[0].message.content
    logger.debug(f"响应前50字: {result[:50]}...")
    return result


def call_llm_json(
    prompt: str,
    model: str = "glm-4-flash",
    max_tokens: int = 1024,
    system: str = None,
    retry: int = 2,
) -> dict:
    for attempt in range(retry + 1):
        try:
            raw = call_llm(prompt, model=model, max_tokens=max_tokens, system=system)
            cleaned = re.sub(r"^```(?:json)?\s*", "", raw.strip())
            cleaned = re.sub(r"\s*```$", "", cleaned)
            return json.loads(cleaned)
        except json.JSONDecodeError as e:
            logger.warning(f"JSON解析失败（第{attempt+1}次）: {e}")
            if attempt == retry:
                raise ValueError(f"无法解析为JSON，原始内容：\n{raw}") from e
            prompt += "\n\n注意：请只输出纯JSON，不要包含任何解释文字或代码块标记。"