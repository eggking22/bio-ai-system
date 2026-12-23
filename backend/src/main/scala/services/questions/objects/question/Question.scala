package services.questions.objects.question
import services.questions.objects.classification.*

import java.time.Instant

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 已经入库的题目。 */
final case class Question(
  /** 当前记录的唯一标识。 */
  id: QuestionId,
  /** 结构化题目内容。 */
  content: QuestionContent,
  /** 题目来源及证据。 */
  provenance: QuestionProvenance,
  /** 当前审核状态。 */
  reviewStatus: ReviewStatus,
  /** 创建时间，使用 UTC 时间点。 */
  createdAt: Instant,
  /** 最近修改时间；尚未修改时为 None。 */
  updatedAt: Option[Instant]
)

object Question:
  given Encoder[Question] = deriveEncoder[Question]
  given Decoder[Question] = deriveDecoder[Question]
