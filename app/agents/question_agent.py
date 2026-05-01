from loguru import logger
from app.services.llm_service import call_llm_json
from prompts.question_gen import build_mcq_prompt, build_quality_check_prompt


class QuestionAgent:
    def __init__(self, auto_check: bool = False):
        self.auto_check = auto_check

    def run(self, text: str, level: str = "联赛级") -> dict:
        logger.info(f"生成题目 | level={level} | 文本长度={len(text)}")
        prompt = build_mcq_prompt(text, level)
        question = call_llm_json(prompt, max_tokens=1024)
        logger.info(f"生成成功 | 答案={question.get('answer')} | 标签={question.get('knowledge_tags')}")
        if self.auto_check:
            question = self._check_quality(question)
        return question

    def run_batch(self, texts: list, level: str = "联赛级") -> list:
        results = []
        for i, text in enumerate(texts):
            logger.info(f"批量进度: {i+1}/{len(texts)}")
            try:
                results.append(self.run(text, level))
            except Exception as e:
                logger.error(f"第{i+1}条失败: {e}")
                results.append({"error": str(e), "source_text": text[:50]})
        return results

    def _check_quality(self, question: dict) -> dict:
        try:
            quality = call_llm_json(
                build_quality_check_prompt(question), max_tokens=512
            )
            question["quality"] = quality
            logger.info(f"质量验证 | 总分={quality.get('total')} | 通过={quality.get('pass')}")
        except Exception as e:
            logger.warning(f"质量验证失败: {e}")
            question["quality"] = {"error": str(e)}
        return question