package services.questions.objects.partition
import services.questions.objects.question.QuestionId

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 题库分区。 */
final case class Partition(
  /** 当前记录的唯一标识。 */
  id: PartitionId,
  /** 名称。 */
  name: String,
  /** 可选说明；None 表示未提供。 */
  description: Option[String],
  /** 分区展示顺序。 */
  sortOrder: Int
)

object Partition:
  given Encoder[Partition] = deriveEncoder[Partition]
  given Decoder[Partition] = deriveDecoder[Partition]
