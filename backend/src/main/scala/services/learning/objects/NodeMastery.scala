package services.learning.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import services.accounts.objects.AccountId
import services.questions.objects.question.QuestionId
import services.knowledge.objects.NodeId
import java.time.Instant
import services.questions.objects.classification.Difficulty

/** 每学生每节点一条，数据库建立联合唯一约束。 */
final case class NodeMastery(
  /** 学生账户 */
  studentId: AccountId,
  /** 知识节点 */
  nodeId: NodeId,
  /** 答题次数 */
  attempts: Int,
  /** 答对次数 */
  correctCount: Int,
  /** 掌握度 0–100 */
  mastery: Double,
  /** 最近 20 次结果 */
  recentResults: List[RecentAnswerResult],
  /** 最近难度 */
  lastDifficulty: Option[Difficulty],
  /** 掌握状态 */
  status: MasteryStatus,
  /** 置信度 */
  confidence: MasteryConfidence,
  /** 首次作答 */
  firstAt: Option[Instant],
  /** 最近作答 */
  lastAt: Option[Instant]
)

object NodeMastery:
  given Encoder[NodeMastery] = deriveEncoder[NodeMastery]
  given Decoder[NodeMastery] = deriveDecoder[NodeMastery]
