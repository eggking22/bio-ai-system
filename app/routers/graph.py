"""知识图谱页面路由"""
from fastapi import APIRouter, Depends, Request, Query, HTTPException
from fastapi.templating import Jinja2Templates
from sqlalchemy.orm import Session
from typing import List, Optional, Dict
from loguru import logger

from app.db.database import get_db
from app.models.node import Node
from app.models.question import Question
from app.models.node import QuestionNode

router = APIRouter(tags=["知识图谱"])
templates = Jinja2Templates(directory="app/templates")


def build_node_path(node: Node, db: Session) -> List[str]:
    """构建节点的路径信息"""
    path = [node.domain]
    if node.level >= 1:
        parent_level1 = db.query(Node).filter(
            Node.level == 1,
            Node.domain == node.domain,
            Node.chapter == node.chapter
        ).first()
        if parent_level1:
            path.append(parent_level1.name)

    if node.level >= 2:
        parent_level2 = db.query(Node).filter(
            Node.level == 2,
            Node.chapter == node.chapter,
            Node.domain == node.domain,
            Node.section_code.startswith(node.section_code.split('.')[0] if '.' in node.section_code else node.section_code)
        ).first()
        if parent_level2 and parent_level2.id != node.id:
            path.append(parent_level2.name)

    path.append(node.name)
    return path


@router.get("/graph")
async def graph_page(request: Request):
    """知识图谱首页"""
    return templates.TemplateResponse("graph.html", {"request": request})


@router.get("/debug")
async def debug_page(request: Request):
    """调试页面"""
    return templates.TemplateResponse("debug.html", {"request": request})


@router.get("/exam-cart")
async def exam_cart_page(request: Request):
    """组卷详情页"""
    return templates.TemplateResponse("exam_cart.html", {"request": request})


@router.get("/question-bank")
async def question_bank_page(request: Request):
    """题库总览页"""
    return templates.TemplateResponse("question_bank.html", {"request": request})


@router.get("/api/v1/graph/data")
async def get_graph_data(
    db: Session = Depends(get_db)
):
    """
    获取知识图谱数据

    返回节点和边的关系数据
    """
    # 获取所有节点
    all_nodes = db.query(Node).all()

    # 将节点转换为字典，方便后续查找
    nodes_by_id = {node.id: node for node in all_nodes}

    # 提取所有domain，创建虚拟的level 0节点
    domains = {}
    for node in all_nodes:
        domain = node.domain
        if domain not in domains:
            domains[domain] = {
                "id": f"domain_{domain}",
                "name": domain,
                "level": 0,
                "domain": domain,
                "chapter": 0,
                "section_code": "",
                "importance": 5,
                "tags": [],
                "prerequisites": [],
                "related": [],
                "path": [domain]  # 添加路径属性
            }

    # 构建节点ID到父节点的映射
    level1_to_domain = {}
    for node in all_nodes:
        if node.level == 1:
            level1_to_domain[node.id] = f"domain_{node.domain}"

    level2_to_level1 = {}
    for node in all_nodes:
        if node.level == 2:
            # 找到同章节的level 1节点
            for other_node in all_nodes:
                if (other_node.level == 1 and
                    other_node.chapter == node.chapter and
                    other_node.domain == node.domain):
                    level2_to_level1[node.id] = other_node.id
                    break

    level3_to_level2 = {}
    for node in all_nodes:
        if node.level == 3:
            # 找到同章节同section_code的level 2节点
            section_code_base = node.section_code.split('.')[0] + '.' + node.section_code.split('.')[1] if '.' in node.section_code else node.section_code
            for other_node in all_nodes:
                if (other_node.level == 2 and
                    other_node.chapter == node.chapter and
                    other_node.domain == node.domain and
                    other_node.section_code.startswith(section_code_base)):
                    level3_to_level2[node.id] = other_node.id
                    break

    # 创建节点列表（虚拟domain节点 + 实际节点）
    nodes = list(domains.values()) + []

    # 在内存中构建所有节点的路径
    for node in all_nodes:
        node_dict = node.to_dict()

        # 构建路径（在内存中查找，避免数据库查询）
        path = [node.domain]

        if node.level >= 1:
            # level 1 节点的父节点是 domain
            if node.level == 1:
                parent_id = f"domain_{node.domain}"
            else:
                # level 2/3 节点的父节点查找
                parent_id = None
                if node.level == 2:
                    parent_id = level2_to_level1.get(node.id)
                elif node.level == 3:
                    parent_id = level3_to_level2.get(node.id)

                # 找到 level 1 节点
                if parent_id and parent_id in nodes_by_id:
                    level1_node = nodes_by_id[parent_id]
                    path.append(level1_node.name)

        if node.level >= 2:
            # 找到 level 2 节点
            if node.level == 2:
                pass  # level 2 节点已经在上面添加了
            else:
                # level 3 节点的 level 2 父节点
                parent_id = level3_to_level2.get(node.id)
                if parent_id and parent_id in nodes_by_id:
                    level2_node = nodes_by_id[parent_id]
                    path.append(level2_node.name)

        path.append(node.name)
        node_dict["path"] = path

        nodes.append(node_dict)

    # 创建边
    links = []

    # 1. 所属关系：虚拟domain -> level 1
    for node in all_nodes:
        if node.level == 1:
            domain = node.domain
            if domain in domains:
                links.append({
                    "source": f"domain_{domain}",
                    "target": node.id,
                    "type": "belongs_to"
                })

    # 2. 所属关系：level 1 -> level 2
    for node in all_nodes:
        if node.level == 2:
            parent_id = level2_to_level1.get(node.id)
            if parent_id:
                links.append({
                    "source": parent_id,
                    "target": node.id,
                    "type": "belongs_to"
                })

    # 3. 所属关系：level 2 -> level 3
    for node in all_nodes:
        if node.level == 3:
            parent_id = level3_to_level2.get(node.id)
            if parent_id:
                links.append({
                    "source": parent_id,
                    "target": node.id,
                    "type": "belongs_to"
                })

    # 4. related关系
    for node in all_nodes:
        if node.related:
            for related_id in node.related:
                if related_id in nodes_by_id:
                    links.append({
                        "source": node.id,
                        "target": related_id,
                        "type": "related"
                    })

    # 5. prerequisites关系
    for node in all_nodes:
        if node.prerequisites:
            for prereq_id in node.prerequisites:
                if prereq_id in nodes_by_id:
                    links.append({
                        "source": prereq_id,
                        "target": node.id,
                        "type": "prerequisite"
                    })

    logger.info(f"返回 {len(nodes)} 个节点, {len(links)} 条边")

    return {
        "nodes": nodes,
        "links": links
    }


@router.get("/api/v1/nodes/search")
async def search_nodes(
    q: str = Query("", min_length=1, description="搜索关键词"),
    limit: int = Query(10, ge=1, le=50),
    db: Session = Depends(get_db)
):
    """
    搜索知识节点

    支持按名称模糊搜索（不返回虚拟domain节点）
    """
    # 处理空字符串
    if not q or not q.strip():
        return []

    # 获取匹配的节点
    nodes = db.query(Node).filter(Node.name.contains(q.strip())).limit(limit).all()

    # 获取所有节点用于构建路径（一次性查询，避免循环查询）
    all_nodes = db.query(Node).all()
    nodes_by_id = {node.id: node for node in all_nodes}

    # 构建结果
    results = []
    for node in nodes:
        # 在内存中构建路径
        path = [node.domain]

        if node.level >= 1:
            # 找到同章节的 level 1 节点
            for other_node in all_nodes:
                if (other_node.level == 1 and
                    other_node.chapter == node.chapter and
                    other_node.domain == node.domain):
                    path.append(other_node.name)
                    break

        if node.level >= 2:
            section_code_base = node.section_code.split('.')[0] + '.' + node.section_code.split('.')[1] if '.' in node.section_code else node.section_code
            # 找到同章节同section_code的level 2节点
            for other_node in all_nodes:
                if (other_node.level == 2 and
                    other_node.chapter == node.chapter and
                    other_node.domain == node.domain and
                    other_node.section_code.startswith(section_code_base) and
                    other_node.id != node.id):
                    path.append(other_node.name)
                    break

        path.append(node.name)

        results.append({
            "id": node.id,
            "name": node.name,
            "domain": node.domain,
            "level": node.level,
            "path": path
        })

    return results


@router.get("/api/v1/nodes/{node_id}/questions")
async def get_node_questions(
    node_id: str,
    status: Optional[str] = Query(None, description="审核状态：approved/pending/rejected"),
    db: Session = Depends(get_db)
):
    """
    获取节点关联的题目列表

    支持按审核状态筛选
    """
    # 检查节点是否存在
    node = db.query(Node).filter(Node.id == node_id).first()

    # 如果是虚拟的domain节点，返回该domain下的所有题目
    if node_id.startswith("domain_"):
        domain_name = node_id.replace("domain_", "")
        # 查找该domain下的所有level 1节点
        level1_nodes = db.query(Node).filter(
            Node.domain == domain_name,
            Node.level == 1
        ).all()

        level1_node_ids = [n.id for n in level1_nodes]

        # 查询关联这些节点的题目
        question_nodes = db.query(QuestionNode).filter(
            QuestionNode.node_id.in_(level1_node_ids)
        ).all()

        questions = []
        for qn in question_nodes:
            question = db.query(Question).filter(Question.id == qn.question_id).first()
            if question:
                # 筛选审核状态
                if status and question.review_status != status:
                    continue

                questions.append({
                    "id": question.id,
                    "content": question.content,
                    "difficulty": question.difficulty,
                    "review_status": question.review_status,
                    "source": question.source,
                    "source_file": question.source_file,
                    "answer": question.answer,
                    "explanation": question.explanation
                })

        return {
            "node": {
                "id": node_id,
                "name": domain_name,
                "path": [domain_name]
            },
            "questions": questions
        }

    # 如果节点不存在
    if not node:
        raise HTTPException(status_code=404, detail="节点不存在")

    # 查询关联的题目
    query = db.query(QuestionNode).filter(QuestionNode.node_id == node_id)

    question_nodes = query.all()

    # 获取题目详情
    questions = []
    for qn in question_nodes:
        question = db.query(Question).filter(Question.id == qn.question_id).first()
        if question:
            # 筛选审核状态
            if status and question.review_status != status:
                continue

            questions.append({
                "id": question.id,
                "content": question.content,
                "difficulty": question.difficulty,
                "review_status": question.review_status,
                "source": question.source,
                "source_file": question.source_file,
                "answer": question.answer,
                "explanation": question.explanation
            })

    # 获取所有节点用于构建路径（优化：一次性查询）
    all_nodes = db.query(Node).all()

    # 在内存中构建路径
    path = [node.domain]

    if node.level >= 1:
        for other_node in all_nodes:
            if (other_node.level == 1 and
                other_node.chapter == node.chapter and
                other_node.domain == node.domain):
                path.append(other_node.name)
                break

    if node.level >= 2:
        section_code_base = node.section_code.split('.')[0] + '.' + node.section_code.split('.')[1] if '.' in node.section_code else node.section_code
        for other_node in all_nodes:
            if (other_node.level == 2 and
                other_node.chapter == node.chapter and
                other_node.domain == node.domain and
                other_node.section_code.startswith(section_code_base) and
                other_node.id != node.id):
                path.append(other_node.name)
                break

    path.append(node.name)

    return {
        "node": {
            "id": node.id,
            "name": node.name,
            "path": path
        },
        "questions": questions
    }


@router.get("/api/v1/questions/{question_id}")
async def get_question_detail(
    question_id: int,
    db: Session = Depends(get_db)
):
    """
    获取题目详情
    """
    question = db.query(Question).filter(Question.id == question_id).first()

    if not question:
        raise HTTPException(status_code=404, detail="题目不存在")

    return question.to_dict()


@router.get("/api/v1/questions/all")
async def get_all_questions(
    keyword: str = Query("", description="搜索关键词"),
    status: Optional[str] = Query(None, description="审核状态"),
    difficulty: Optional[str] = Query(None, description="难度"),
    limit: int = Query(20, ge=1, le=100),
    offset: int = Query(0, ge=0),
    db: Session = Depends(get_db)
):
    """
    获取所有题目列表（用于题库总览）

    支持按关键词、审核状态、难度筛选
    """
    query = db.query(Question)

    # 处理空字符串和None
    if keyword and keyword.strip():
        query = query.filter(Question.content.contains(keyword.strip()))

    if status:
        query = query.filter(Question.review_status == status)

    if difficulty:
        query = query.filter(Question.difficulty == difficulty)

    total = query.count()
    questions = query.order_by(Question.id.desc()).offset(offset).limit(limit).all()

    return {
        "success": True,
        "total": total,
        "limit": limit,
        "offset": offset,
        "data": [q.to_dict() for q in questions]
    }