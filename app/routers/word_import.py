"""Word 导入 API"""
from fastapi import APIRouter, Depends, HTTPException, UploadFile, File, Form
from sqlalchemy.orm import Session
from typing import List
from loguru import logger
import os
import uuid

from app.db.database import get_db
from app.models.question import Question, QualityLevel, DifficultyLevel, QuestionSource, ReviewStatus
from app.models.node import QuestionNode
from app.services.word_parser import word_parser
from app.services.classifier_service import get_classifier
from app.utils.json_utils import serialize_json
from pydantic import BaseModel

router = APIRouter(prefix="/api/v1/import", tags=["Word导入"])

# 上传目录
UPLOAD_DIR = os.path.join(os.path.dirname(__file__), "..", "..", "uploads")
os.makedirs(UPLOAD_DIR, exist_ok=True)


class WordImportResponse(BaseModel):
    """Word 导入响应"""
    success: bool
    imported: int
    failed: int
    details: List[dict] = []
    message: str = ""


@router.post("/word", response_model=WordImportResponse)
async def import_word(
    file: UploadFile = File(...),
    db: Session = Depends(get_db)
):
    """
    导入 Word 文件

    支持格式：.docx, .doc
    """
    try:
        # 验证文件类型
        if not file.filename.endswith(('.docx', '.doc')):
            raise HTTPException(status_code=400, detail="文件格式不支持，仅支持 .docx 和 .doc")

        # 保存文件
        file_path = os.path.join(UPLOAD_DIR, f"{uuid.uuid4()}_{file.filename}")

        with open(file_path, "wb") as f:
            f.write(await file.read())

        logger.info(f"文件上传成功: {file_path}")

        # 解析 Word 文件
        word_questions = word_parser.parse_file(file_path)

        if not word_questions:
            os.remove(file_path)  # 删除临时文件
            return WordImportResponse(
                success=False,
                imported=0,
                failed=0,
                message="未识别到题目"
            )

        # 导入到数据库
        imported = 0
        failed = 0
        details = []

        classifier = get_classifier()

        for wq in word_questions:
            try:
                # 去重检查
                existing = db.query(Question).filter(
                    Question.content == wq.content,
                    Question.options == word_parser.format_options(wq.options)
                ).first()

                if existing:
                    logger.info(f"题目已存在，跳过: {wq.content[:30]}...")
                    details.append({
                        "number": wq.number,
                        "content": wq.content[:50],
                        "status": "skipped",
                        "message": "题目已存在"
                    })
                    failed += 1
                    continue

                # AI 分类
                classification = classifier.classify(wq.content)

                # 映射难度
                difficulty_map = {
                    "easy": DifficultyLevel.EASY,
                    "medium": DifficultyLevel.MEDIUM,
                    "hard": DifficultyLevel.HARD
                }
                difficulty = difficulty_map.get(classification.get("difficulty", "medium"), DifficultyLevel.MEDIUM)

                # 格式化选项
                options_text = word_parser.format_options(wq.options)

                # 创建题目
                question = Question(
                    content=wq.content,
                    options=options_text,
                    answer=wq.answer or "",  # 如果没有答案则为空
                    explanation=wq.explanation or None,  # 如果没有解析则为None
                    quality_level=QualityLevel.LOW,  # Word导入默认为低质量
                    difficulty=difficulty,
                    cognitive_level=None,  # 暂不使用
                    source=QuestionSource.AI_GENERATED,  # 标记为 AI 生成（Word导入）
                    source_metadata=serialize_json({
                        "source": "word_import",
                        "filename": file.filename,
                        "question_number": wq.number,
                        "ai_classification": classification
                    }),
                    review_status=ReviewStatus.PENDING,  # 默认待审核
                    source_file=file.filename
                )

                db.add(question)
                db.flush()  # 获取 question.id

                # 创建题目-节点关联
                node_ids = classification.get("node_ids", [])
                if node_ids:
                    confidence = classification.get("confidence", "low")
                    for node_id in node_ids:
                        qn = QuestionNode(
                            question_id=question.id,
                            node_id=node_id,
                            confidence=confidence
                        )
                        db.add(qn)

                imported += 1
                details.append({
                    "id": question.id,
                    "number": wq.number,
                    "content": wq.content[:50],
                    "answer": wq.answer,
                    "nodes": node_ids,
                    "status": "success"
                })

                logger.info(f"题目导入成功: id={question.id}, content={wq.content[:30]}...")

            except Exception as e:
                logger.error(f"题目导入失败: {e}")
                failed += 1
                details.append({
                    "number": wq.number,
                    "content": wq.content[:50],
                    "status": "failed",
                    "message": str(e)
                })
                db.rollback()
                continue

        db.commit()

        # 删除临时文件
        try:
            os.remove(file_path)
        except:
            pass

        return WordImportResponse(
            success=True,
            imported=imported,
            failed=failed,
            details=details,
            message=f"成功导入 {imported} 道题，失败 {failed} 道"
        )

    except Exception as e:
        logger.error(f"Word 导入失败: {e}")
        db.rollback()
        raise HTTPException(status_code=500, detail=str(e))


@router.get("/health")
async def health():
    """健康检查"""
    return {"status": "ok", "service": "word-import"}