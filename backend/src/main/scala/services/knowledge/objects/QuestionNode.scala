package services.knowledge.objects

import services.questions.objects.question.QuestionId

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 题目与直接挂载知识节点的多对多关联。
  * 数据库应约束 (question_id, node_id) 唯一。
  * 挂载 2.2.1 时只保存此关联；2.2 可见、2.2.1.1 不继承是前端展示规则。
  * 前端沿 parentId 查找祖先，不能依靠章节字符串前缀判断。
  */
final case class QuestionNode(
  /** 关联的题目。 */
  questionId: QuestionId,
  /** 直接挂载的节点，不是通过父子关系推导的可见节点。 */
  nodeId: NodeId,
  /** 分类结果的置信等级。 */
  confidence: ClassificationConfidence
)

object QuestionNode:
  given Encoder[QuestionNode] = deriveEncoder[QuestionNode]
  given Decoder[QuestionNode] = deriveDecoder[QuestionNode]
