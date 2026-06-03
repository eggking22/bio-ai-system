"""题库分区管理 API"""
from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session
from pydantic import BaseModel, Field, validator
from typing import Optional
from loguru import logger

from app.db.database import get_db
from app.services.partition_service import get_partition_service

router = APIRouter(prefix="/api/v1/partitions", tags=["题库分区"])


class PartitionCreate(BaseModel):
    """创建分区请求"""
    name: str = Field(..., min_length=1, max_length=100, description="分区名称")
    description: Optional[str] = Field(None, description="描述")
    sort_order: int = Field(0, description="排序")
    enabled: bool = Field(True, description="是否启用")


class PartitionUpdate(BaseModel):
    """更新分区请求"""
    name: Optional[str] = Field(None, min_length=1, max_length=100, description="分区名称")
    description: Optional[str] = Field(None, description="描述")
    sort_order: Optional[int] = Field(None, description="排序")
    enabled: Optional[bool] = Field(None, description="是否启用")


class PartitionResponse(BaseModel):
    """分区响应"""
    id: int
    name: str
    description: Optional[str]
    sort_order: int
    enabled: bool
    created_at: Optional[str]
    updated_at: Optional[str]


class PartitionListResponse(BaseModel):
    """分区列表响应"""
    items: list[PartitionResponse]


@router.get("", response_model=PartitionListResponse)
async def get_partitions(
    enabled_only: bool = True,
    db: Session = Depends(get_db)
):
    """
    获取分区列表
    """
    try:
        service = get_partition_service(db)
        partitions = service.get_all_partitions(enabled_only=enabled_only)

        return PartitionListResponse(
            items=[
                PartitionResponse(**p.to_dict())
                for p in partitions
            ]
        )

    except Exception as e:
        logger.error(f"获取分区列表失败: {e}")
        raise HTTPException(status_code=500, detail=str(e))


@router.post("", response_model=PartitionResponse)
async def create_partition(
    req: PartitionCreate,
    db: Session = Depends(get_db)
):
    """
    创建分区
    """
    try:
        service = get_partition_service(db)
        partition = service.create_partition(
            name=req.name,
            description=req.description,
            sort_order=req.sort_order,
            enabled=req.enabled
        )

        return PartitionResponse(**partition.to_dict())

    except ValueError as e:
        raise HTTPException(status_code=400, detail=str(e))
    except Exception as e:
        logger.error(f"创建分区失败: {e}")
        raise HTTPException(status_code=500, detail=str(e))


@router.put("/{partition_id}", response_model=PartitionResponse)
async def update_partition(
    partition_id: int,
    req: PartitionUpdate,
    db: Session = Depends(get_db)
):
    """
    更新分区
    """
    try:
        service = get_partition_service(db)

        success = service.update_partition(
            partition_id=partition_id,
            name=req.name,
            description=req.description,
            sort_order=req.sort_order,
            enabled=req.enabled
        )

        if not success:
            raise HTTPException(status_code=404, detail="分区不存在")

        partition = service.get_partition_by_id(partition_id)
        return PartitionResponse(**partition.to_dict())

    except ValueError as e:
        raise HTTPException(status_code=400, detail=str(e))
    except Exception as e:
        logger.error(f"更新分区失败: {e}")
        raise HTTPException(status_code=500, detail=str(e))


@router.delete("/{partition_id}")
async def delete_partition(
    partition_id: int,
    db: Session = Depends(get_db)
):
    """
    删除分区
    """
    try:
        service = get_partition_service(db)
        success = service.delete_partition(partition_id)

        if not success:
            raise HTTPException(status_code=404, detail="分区不存在")

        return {
            "success": True,
            "message": f"分区 {partition_id} 已删除"
        }

    except Exception as e:
        logger.error(f"删除分区失败: {e}")
        raise HTTPException(status_code=500, detail=str(e))


@router.get("/{partition_id}/stats")
async def get_partition_stats(
    partition_id: int,
    db: Session = Depends(get_db)
):
    """
    获取分区统计信息
    """
    try:
        service = get_partition_service(db)
        stats = service.get_partition_stats(partition_id)

        if not stats:
            raise HTTPException(status_code=404, detail="分区不存在")

        return stats

    except Exception as e:
        logger.error(f"获取分区统计失败: {e}")
        raise HTTPException(status_code=500, detail=str(e))


@router.get("/health")
async def health():
    """健康检查"""
    return {"status": "ok", "service": "partition"}