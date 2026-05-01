LEVEL_DESCRIPTIONS = {
    "联赛级": "联赛初赛难度，考察基础概念与直接应用",
    "全国赛级": "全国赛难度，需要跨章节综合分析",
    "IBO级": "国际生物学奥林匹克难度，需要深度推理与实验设计能力",
}

def build_mcq_prompt(text: str, level: str = "联赛级") -> str:
    level_desc = LEVEL_DESCRIPTIONS.get(level, LEVEL_DESCRIPTIONS["联赛级"])
    return f"""你是一位生物竞赛命题专家，专注于联赛级和全国赛级题目设计。

请根据以下教材文本，生成一道高质量的竞赛选择题。

【输入文本】
{text}

【命题要求】
1. 识别文本中具有命题价值的核心陈述（优先选择机制性、原理性内容）
2. 生成一道四选一单选题
3. 难度级别：{level}（{level_desc}）
4. 三个干扰项须来自同一知识域的易混概念，不能明显错误
5. 题干表述清晰，无歧义

【输出格式】
严格按以下 JSON 格式输出，不要包含任何其他内容：

{{
  "stem": "题干内容",
  "options": {{
    "A": "选项A内容",
    "B": "选项B内容",
    "C": "选项C内容",
    "D": "选项D内容"
  }},
  "answer": "正确答案字母（A/B/C/D）",
  "explanation": "详细解析，说明正确答案的理由及各干扰项的错误原因",
  "knowledge_tags": ["知识点标签1", "知识点标签2"],
  "difficulty": "{level}",
  "source_statement": "从原文中提取的核心命题依据"
}}"""

def build_quality_check_prompt(question: dict) -> str:
    return f"""请检查以下生物竞赛选择题的质量，从4个维度评分（1-5分）：

题目内容：
{question}

严格按以下 JSON 格式输出：
{{
  "scores": {{
    "stem_accuracy": 0,
    "distractor_quality": 0,
    "explanation_completeness": 0,
    "difficulty_match": 0
  }},
  "total": 0,
  "issues": [],
  "pass": true
}}

total 为四项均分，pass 为 total >= 3.5 时为 true。"""