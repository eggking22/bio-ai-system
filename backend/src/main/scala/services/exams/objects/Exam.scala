package services.exams.objects

import java.time.Instant

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 试卷基本信息。 */
final case class Exam(
  /** 当前记录的唯一标识。 */
  id: ExamId,
  /** 名称。 */
  name: String,
  /** 可选说明；None 表示未提供。 */
  description: Option[String],
  /** 自动组卷参数；手动组卷时为 None。 */
  spec: Option[ExamSpec],
  /** 创建时间，使用 UTC 时间点。 */
  createdAt: Instant
)

object Exam:
  given Encoder[Exam] = deriveEncoder[Exam]
  given Decoder[Exam] = deriveDecoder[Exam]
