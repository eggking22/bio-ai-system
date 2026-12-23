package services.review.objects

import java.time.Instant
import services.questions.objects.question.Question
import services.questions.objects.question.QuestionId

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 一次审核操作前后的题目快照。 */
final case class ReviewLog(
  /** 当前记录的唯一标识。 */
  id: ReviewLogId,
  /** 关联的题目。 */
  questionId: QuestionId,
  /** 审核署名信息。 */
  reviewer: ReviewerAttribution,
  /** 记录的审核操作。 */
  action: ReviewAction,
  /** 操作前的题目快照。 */
  before: Question,
  /** 操作后的题目快照。 */
  after: Question,
  /** 可选原因或备注。 */
  reason: Option[String],
  /** 创建时间，使用 UTC 时间点。 */
  createdAt: Instant
)

object ReviewLog:
  given Encoder[ReviewLog] = deriveEncoder[ReviewLog]
  given Decoder[ReviewLog] = deriveDecoder[ReviewLog]
