"""知识节点查询API"""
from fastapi import APIRouter, Depends, HTTPException, Query
from sqlalchemy.orm import Session
from typing import List, Optional

from app.db.database import get_db
from app.models.node import Node
from pydantic import BaseModel

router = APIRouter(prefix="/api/v1/nodes", tags=["知识节点"])


class NodeResponse(BaseModel):
    """节点响应"""
    id: str
    name: str
    level: int
    domain: str
    chapter: int
    section_code: str
    importance: int
    tags: List[str]
    prerequisites: List[str]
    related: List[str]


class NodeTreeResponse(BaseModel):
    """节点树响应"""
    id: str
    name: str
    level: int
    children: List["NodeTreeResponse"] = []


@router.get("", response_model=List[NodeResponse])
async def get_all_nodes(
    level: Optional[int] = Query(None, description="筛选层级"),
    domain: Optional[str] = Query(None, description="筛选领域"),
    chapter: Optional[int] = Query(None, description="筛选章节"),
    db: Session = Depends(get_db)
):
    """
    获取所有知识节点

    支持按层级、领域、章节筛选
    """
    query = db.query(Node)

    if level is not None:
        query = query.filter(Node.level == level)
    if domain:
        query = query.filter(Node.domain.contains(domain))
    if chapter is not None:
        query = query.filter(Node.chapter == chapter)

    nodes = query.order_by(Node.level, Node.chapter, Node.section_code).all()

    return [
        NodeResponse(
            id=node.id,
            name=node.name,
            level=node.level,
            domain=node.domain,
            chapter=node.chapter,
            section_code=node.section_code,
            importance=node.importance,
            tags=node.tags or [],
            prerequisites=node.prerequisites or [],
            related=node.related or []
        )
        for node in nodes
    ]


@router.get("/tree", response_model=List[NodeTreeResponse])
async def get_node_tree(
    domain: Optional[str] = Query(None, description="筛选领域"),
    db: Session = Depends(get_db)
):
    """
    获取节点层级结构（树形）

    返回层级1的节点（章），每个节点包含其子节点
    """
    # 获取所有节点
    query = db.query(Node)
    if domain:
        query = query.filter(Node.domain.contains(domain))

    all_nodes = query.order_by(Node.level, Node.chapter, Node.section_code).all()

    # 按层级分组
    from collections import defaultdict
    nodes_by_level = defaultdict(list)
    nodes_by_id = {}

    for node in all_nodes:
        nodes_by_level[node.level].append(node)
        nodes_by_id[node.id] = node

    # 构建树形结构（简化版：只处理2层）
    # TODO: 支持多级树形结构
    root_nodes = []
    level1_nodes = [n for n in all_nodes if n.level == 1]

    for node1 in level1_nodes:
        children = []
        for node2 in all_nodes:
            if node2.level == 2 and node2.chapter == node1.chapter:
                children.append(
                    NodeTreeResponse(
                        id=node2.id,
                        name=node2.name,
                        level=node2.level,
                        children=[]  # 可扩展
                    )
                )

        root_nodes.append(
            NodeTreeResponse(
                id=node1.id,
                name=node1.name,
                level=node1.level,
                children=children
            )
        )

    return root_nodes


@router.get("/search")
async def search_nodes(
    q: str = Query(..., min_length=1, description="搜索关键词"),
    limit: int = Query(20, ge=1, le=100, description="返回数量限制"),
    db: Session = Depends(get_db)
):
    """
    搜索节点（按名称或标签）
    """
    nodes = db.query(Node).filter(
        (Node.name.contains(q)) |
        (Node.tags.contains(q))
    ).limit(limit).all()

    return [
        NodeResponse(
            id=node.id,
            name=node.name,
            level=node.level,
            domain=node.domain,
            chapter=node.chapter,
            section_code=node.section_code,
            importance=node.importance,
            tags=node.tags or [],
            prerequisites=node.prerequisites or [],
            related=node.related or []
        )
        for node in nodes
    ]


@router.get("/health")
async def health():
    """健康检查"""
    return {"status": "ok", "service": "nodes"}


@router.get("/{node_id}", response_model=NodeResponse)
async def get_node(node_id: str, db: Session = Depends(get_db)):
    """获取单个节点详情"""
    node = db.query(Node).filter(Node.id == node_id).first()

    if not node:
        raise HTTPException(status_code=404, detail=f"节点 {node_id} 不存在")

    return NodeResponse(
        id=node.id,
        name=node.name,
        level=node.level,
        domain=node.domain,
        chapter=node.chapter,
        section_code=node.section_code,
        importance=node.importance,
        tags=node.tags or [],
        prerequisites=node.prerequisites or [],
        related=node.related or []
    )
