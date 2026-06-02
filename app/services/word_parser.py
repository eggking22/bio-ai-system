"""Word 文档解析服务"""
import re
from typing import List, Dict, Optional, Tuple
from docx import Document
from loguru import logger


class WordQuestion:
    """Word 中的题目"""
    def __init__(self):
        self.number: Optional[int] = None          # 题号
        self.content: str = ""                      # 题干
        self.options: Dict[str, str] = {}          # 选项 {A: "选项内容", B: "选项内容", ...}
        self.answer: Optional[str] = None           # 答案
        self.explanation: Optional[str] = None      # 解析
        self.raw_text: str = ""                     # 原始文本

    def to_dict(self) -> Dict:
        """转换为字典"""
        return {
            "content": self.content,
            "options": self.options,
            "answer": self.answer,
            "explanation": self.explanation,
            "raw_text": self.raw_text
        }


class WordParser:
    """Word 文档解析器"""

    def __init__(self):
        self.question_pattern = re.compile(r'^(\d+[.、．]\s*)', re.MULTILINE)  # 题号匹配：1.  1、 1．

    def parse_file(self, file_path: str) -> List[WordQuestion]:
        """
        解析 Word 文件

        Args:
            file_path: Word 文件路径

        Returns:
            题目列表
        """
        try:
            doc = Document(file_path)
            full_text = self._extract_text(doc)
            questions = self._split_questions(full_text)

            logger.info(f"Word 文件解析成功: {file_path}, 共识别 {len(questions)} 道题")
            return questions

        except Exception as e:
            logger.error(f"Word 文件解析失败: {e}")
            raise

    def _extract_text(self, doc: Document) -> str:
        """提取 Word 文档中的所有文本"""
        paragraphs = []
        for para in doc.paragraphs:
            if para.text.strip():
                paragraphs.append(para.text)
        return "\n".join(paragraphs)

    def _split_questions(self, text: str) -> List[WordQuestion]:
        """
        切分题目

        Args:
            text: 完整文本

        Returns:
            题目列表
        """
        questions = []

        # 查找所有题目起始位置
        matches = list(self.question_pattern.finditer(text))

        if not matches:
            # 如果没有找到题号，尝试按空行切分
            return self._split_by_blank_lines(text)

        for i in range(len(matches)):
            start_pos = matches[i].start()
            end_pos = matches[i + 1].start() if i + 1 < len(matches) else len(text)

            question_text = text[start_pos:end_pos].strip()

            # 提取题号
            number_match = self.question_pattern.match(question_text)
            number = None
            if number_match:
                # 提取数字
                number_text = re.search(r'(\d+)', number_match.group(1))
                if number_text:
                    number = int(number_text.group(1))
                # 移除题号
                question_text = question_text[len(number_match.group(1)):].strip()

            # 解析题目内容
            question = self._parse_single_question(question_text)
            question.number = number
            question.raw_text = text[start_pos:end_pos].strip()

            if question.content:  # 至少要有题干
                questions.append(question)

        return questions

    def _split_by_blank_lines(self, text: str) -> List[WordQuestion]:
        """按空行切分题目（备用方案）"""
        blocks = re.split(r'\n\s*\n', text.strip())
        questions = []

        for idx, block in enumerate(blocks):
            question = self._parse_single_question(block)
            question.number = idx + 1
            question.raw_text = block

            if question.content:
                questions.append(question)

        return questions

    def _parse_single_question(self, text: str) -> WordQuestion:
        """
        解析单道题目

        Args:
            text: 题目文本

        Returns:
            WordQuestion 对象
        """
        question = WordQuestion()

        # 移除多余的空行
        text = re.sub(r'\n+', '\n', text).strip()

        # 分离题干和答案/解析
        lines = text.split('\n')

        # 第一行通常是题干
        if lines:
            question.content = lines[0].strip()

        # 解析选项、答案、解析
        for i, line in enumerate(lines[1:], 1):
            line = line.strip()

            # 识别答案：答案：A / Answer: A
            answer_match = re.match(r'^(答案|Answer)[:：]\s*([A-D]+)', line, re.IGNORECASE)
            if answer_match:
                question.answer = answer_match.group(2).upper()
                continue

            # 识别解析：解析：xxx / Explanation: xxx
            explanation_match = re.match(r'^(解析|解析说明|Explanation)[:：]\s*(.*)', line, re.IGNORECASE)
            if explanation_match:
                question.explanation = explanation_match.group(2).strip()
                continue

            # 识别选项：A. xxx / B) xxx / （A）xxx
            option_match = re.match(r'^([A-D])[.)、．]\s*(.*)', line)
            if option_match:
                option_key = option_match.group(1).upper()
                option_value = option_match.group(2).strip()
                question.options[option_key] = option_value

        # 如果没有明确识别出选项，尝试从题干后的行中提取
        if not question.options and len(lines) > 1:
            for line in lines[1:]:
                line = line.strip()
                # 简单选项识别：每行开头是字母
                if re.match(r'^[A-D][.)、．]', line):
                    option_match = re.match(r'^([A-D])[.)、．]\s*(.*)', line)
                    if option_match:
                        option_key = option_match.group(1).upper()
                        option_value = option_match.group(2).strip()
                        question.options[option_key] = option_value

        # 组合选项为文本
        if question.options:
            option_lines = []
            for key in sorted(question.options.keys()):
                option_lines.append(f"{key}. {question.options[key]}")
            # 保存为 JSON 或文本，这里后续会处理

        return question

    def format_options(self, options: Dict[str, str]) -> Optional[str]:
        """
        格式化选项为文本（用于存储）

        Args:
            options: 选项字典

        Returns:
            选项文本
        """
        if not options:
            return None

        lines = []
        for key in sorted(options.keys()):
            lines.append(f"{key}. {options[key]}")
        return "\n".join(lines)


# 全局实例
word_parser = WordParser()