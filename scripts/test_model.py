import os
from dotenv import load_dotenv
from zhipuai import ZhipuAI

load_dotenv()

client = ZhipuAI(api_key=os.getenv("ZHIPUAI_API_KEY"))

MODELS_TO_TEST = [
    "glm-4-long",
    "glm-4-flash",
    "glm-4-air",
    "glm-4-plus",
    "glm-4",
    "glm-3-turbo",
]

print(f"{'模型':<20} {'状态':<10} {'响应'}")
print("-" * 60)

for model in MODELS_TO_TEST:
    try:
        response = client.chat.completions.create(
            model=model,
            messages=[{"role": "user", "content": "回复ok"}],
            max_tokens=10,
        )
        reply = response.choices[0].message.content.strip()
        print(f"{model:<20} {'✓ 可用':<10} {reply}")
    except Exception as e:
        err = str(e)[:50]
        print(f"{model:<20} {'✗ 不可用':<10} {err}")