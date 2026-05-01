"""题目分类服务：将题目自动映射到知识节点"""
import json
from typing import List, Dict, Optional
from zhipuai import ZhipuAI
from app.config import settings
from loguru import logger
from app.db.database import SessionLocal
from app.models.node import Node


class ClassifierService:
    """题目分类服务"""

    def __init__(self):
        self.client = ZhipuAI(api_key=settings.zhipuai_api_key)
        self.nodes_cache = {}

    def load_nodes(self):
        """加载知识节点到缓存"""
        with SessionLocal() as db:
            nodes = db.query(Node).all()
            for node in nodes:
                self.nodes_cache[node.id] = {
                    "id": node.id,
                    "name": node.name,
                    "level": node.level,
                    "domain": node.domain,
                    "tags": node.tags or []
                }
        logger.info(f"已加载 {len(self.nodes_cache)} 个知识节点")

    def _build_graph_context(self) -> str:
        """构建图谱上下文"""
        if not self.nodes_cache:
            self.load_nodes()

        nodes_text = []
        for node_id, node_data in self.nodes_cache.items():
            nodes_text.append(
                f"- {node_id}: {node_data['name']} "
                f"(level={node_data['level']}, tags={', '.join(node_data['tags'])})"
            )

        return "\n".join(nodes_text)

    def _build_system_prompt(self) -> str:
        """构建系统提示词"""
        return """你是生物竞赛知识图谱映射专家。你的任务是将给定的生物竞赛题目准确地映射到知识图谱中的相应节点。

## 映射规则

1. **仔细阅读题目**，理解其考察的知识点
2. **匹配最相关的节点**，考虑：
   - 题目主题与节点名称的语义相似度
   - 考察的知识深度与节点层级的匹配度
   - 跨章节综合题应映射到多个相关节点
3. **判断认知层级**：
   - L1-记忆：直接回忆基础知识（定义、公式、分类）
   - L2-理解：解释概念、描述过程、比较异同
   - L3-应用：在新情境中运用知识解决问题
   - L4-分析：分析复杂问题、实验设计、推理判断
4. **评估难度**：
   - easy：基础概念题，考察单一知识点
   - medium：需要理解或多步推理
   - hard：跨章节综合或深度分析
5. **置信度判断**：
   - high：题目明确指向某个/某些节点
   - medium：相关但有不确定性
   - low：涉及多个领域或超出节点范围

## 输出格式

严格按照以下JSON Schema输出：

```json
{
  "node_ids": ["节点ID1", "节点ID2"],
  "cognitive_level": "L1/L2/L3/L4",
  "difficulty": "easy/medium/hard",
  "confidence": "high/medium/low",
  "reasoning": "简要说明判断依据"
}
```

## 注意事项

- node_ids为空数组时表示无法匹配到任何节点
- 同一题目最多映射5个节点
- reasoning字段帮助理解你的判断过程
"""

    def classify(self, question_text: str) -> Dict:
        """分类题目"""
        # 确保节点已加载
        if not self.nodes_cache:
            self.load_nodes()

        # 构建上下文
        graph_context = self._build_graph_context()

        # 构建用户消息
        user_message = f"""## 知识图谱节点列表

{graph_context}

## 待分类题目

{question_text}

请根据上述规则，将此题目映射到知识图谱节点，并输出JSON格式的结果。"""

        try:
            response = self.client.chat.completions.create(
                model="glm-4-flash",
                messages=[
                    {"role": "system", "content": self._build_system_prompt()},
                    {"role": "user", "content": user_message}
                ],
                temperature=0.3,  # 降低温度以获得更稳定的分类
                max_tokens=1500,
            )

            result_text = response.choices[0].message.content

            # 解析JSON结果
            # 提取JSON部分（可能包含markdown代码块）
            if "```json" in result_text:
                result_text = result_text.split("```json")[1].split("```")[0].strip()
            elif "```" in result_text:
                result_text = result_text.split("```")[1].split("```")[0].strip()

            result = json.loads(result_text)

            # 验证并过滤节点ID
            valid_node_ids = []
            for node_id in result.get("node_ids", []):
                if node_id in self.nodes_cache:
                    valid_node_ids.append(node_id)

            result["node_ids"] = valid_node_ids

            logger.info(f"分类完成: {len(valid_node_ids)} 个节点, 置信度={result.get('confidence')}")
            return result

        except json.JSONDecodeError as e:
            logger.error(f"JSON解析失败: {e}, 原始响应: {result_text}")
            return {
                "node_ids": [],
                "cognitive_level": "L2",
                "difficulty": "medium",
                "confidence": "low",
                "error": "JSON解析失败"
            }
        except Exception as e:
            logger.error(f"分类失败: {e}")
            return {
                "node_ids": [],
                "cognitive_level": "L2",
                "difficulty": "medium",
                "confidence": "low",
                "error": str(e)
            }

    def batch_classify(self, questions: List[str]) -> List[Dict]:
        """批量分类题目"""
        results = []
        for question in questions:
            result = self.classify(question)
            results.append(result)
        return results


# 全局分类服务实例
classifier_service = ClassifierService()


def get_classifier():
    """获取分类服务实例"""
    return classifier_service
