package services.questions.objects.partition
import services.questions.objects.question.QuestionId

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}


/** 题目与分区的多对多关联；数据库应对二者建立联合唯一约束。 */
final case class QuestionPartition(
  /** 题目 */
  questionId: QuestionId,
  /** 分区 */
  partitionId: PartitionId
)

object QuestionPartition:
  given Encoder[QuestionPartition] = deriveEncoder[QuestionPartition]
  given Decoder[QuestionPartition] = deriveDecoder[QuestionPartition]
