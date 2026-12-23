package services.learning.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import services.accounts.objects.AccountId
import services.questions.objects.question.QuestionId
import services.knowledge.objects.NodeId
import java.time.Instant

/** 每学生每题一条；解决后保留记录，复错后可重新打开。 */
final case class WrongBookItem(
  /** 条目标识 */
  id: WrongBookItemId,
  /** 学生账户 */
  studentId: AccountId,
  /** 题目 */
  questionId: QuestionId,
  /** 主要关联节点 */
  nodeId: Option[NodeId],
  /** 累计错误次数 */
  errorCount: Int,
  /** 最近 10 次错误 */
  wrongAnswers: List[WrongAnswer],
  /** 最近答错时间 */
  lastWrongAt: Instant,
  /** 入本后的重练次数 */
  reattemptCount: Int,
  /** 是否已解决 */
  resolved: Boolean,
  /** 最近解决时间 */
  resolvedAt: Option[Instant],
  /** 下次复习时间 */
  nextReviewAt: Option[Instant],
  /** 首次入本 */
  createdAt: Instant,
  /** 最近更新 */
  updatedAt: Instant
)

object WrongBookItem:
  given Encoder[WrongBookItem] = deriveEncoder[WrongBookItem]
  given Decoder[WrongBookItem] = deriveDecoder[WrongBookItem]
