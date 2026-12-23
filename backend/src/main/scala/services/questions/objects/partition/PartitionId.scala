package services.questions.objects.partition
import services.questions.objects.question.QuestionId

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 题库分区标识。 */
final case class PartitionId(
  /** 标识的底层值；使用独立类型防止不同业务 ID 混用。 */
  value: Long
)

object PartitionId:
  given Encoder[PartitionId] = deriveEncoder[PartitionId]
  given Decoder[PartitionId] = deriveDecoder[PartitionId]
