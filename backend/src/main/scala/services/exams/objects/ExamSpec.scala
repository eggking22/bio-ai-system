package services.exams.objects

import services.knowledge.objects.NodeId
import services.questions.objects.classification.Difficulty

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 自动组卷条件。 */
final case class ExamSpec(
  /** 关联或选中的知识节点。 */
  nodeIds: List[NodeId],
  /** 题目难度。 */
  difficulty: Option[Difficulty],
  /** 希望真题占全部题目的比例，业务校验范围为 0 到 1。 */
  realExamRatio: Double,
  /** 目标题数，业务校验要求为正数。 */
  totalQuestions: Int
)

object ExamSpec:
  given Encoder[ExamSpec] = deriveEncoder[ExamSpec]
  given Decoder[ExamSpec] = deriveDecoder[ExamSpec]
