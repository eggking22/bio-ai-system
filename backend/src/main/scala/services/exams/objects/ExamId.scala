package services.exams.objects

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 试卷标识。 */
final case class ExamId(
  /** 标识的底层值；使用独立类型防止不同业务 ID 混用。 */
  value: Long
)

object ExamId:
  given Encoder[ExamId] = deriveEncoder[ExamId]
  given Decoder[ExamId] = deriveDecoder[ExamId]
