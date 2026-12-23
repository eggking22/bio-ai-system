package services.questions.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import services.questions.objects.partition.PartitionId
import services.questions.objects.question.QuestionId
import services.knowledge.objects.NodeId

/** 题目的直接归属信息，用于向前端提供分区和节点挂载结果。
  * 这不是额外数据库表：由 QuestionPartition 与 QuestionNode 关联查询组装。
  * 空列表表示没有关联；不自动添加祖先、后代或 AI 建议节点。
  */
final case class QuestionAssignments(
  /** 已分配的题目标识。 */
  questionId: QuestionId,
  /** 题目直接所属分区，默认空。 */
  partitionIds: List[PartitionId] = List.empty,
  /** 题目直接挂载节点，默认空。 */
  nodeIds: List[NodeId] = List.empty
)

object QuestionAssignments:
  given Encoder[QuestionAssignments] = deriveEncoder[QuestionAssignments]
  given Decoder[QuestionAssignments] = Decoder.instance { c =>
    for
      questionId <- c.get[QuestionId]("questionId")
      partitionIds <- if c.downField("partitionIds").succeeded then c.get[List[PartitionId]]("partitionIds") else Right(List.empty[PartitionId])
      nodeIds <- if c.downField("nodeIds").succeeded then c.get[List[NodeId]]("nodeIds") else Right(List.empty[NodeId])
    yield QuestionAssignments(questionId, partitionIds.distinct, nodeIds.distinct)
  }
