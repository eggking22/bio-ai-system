package services.questions.objects.question
import services.questions.objects.classification.*

import services.textbooks.objects.textbook.ChunkId

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 题目来源及教材引用。 */
final case class QuestionProvenance(
  /** 来源类别或关系起点。 */
  source: QuestionSource,
  /** 可选来源文件名。 */
  sourceFile: Option[String],
  /** 可选赛事或试卷名称。 */
  examName: Option[String],
  /** 可选考试年份。 */
  year: Option[Int],
  /** 引用的教材片段 ID；章节、页码由 TextbookChunk 查询得到。 */
  textbookChunkIds: List[ChunkId]
)

object QuestionProvenance:
  given Encoder[QuestionProvenance] = deriveEncoder[QuestionProvenance]
  given Decoder[QuestionProvenance] = deriveDecoder[QuestionProvenance]
