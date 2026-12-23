package services.questions.objects.generation.objects

import services.knowledge.objects.NodeId
import services.questions.objects.question.QuestionContent

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 生成后尚未入库的题目。 */
final case class GeneratedQuestion(
  /** 结构化题目内容。 */
  content: QuestionContent,
  /** AI 建议挂载的节点，保存前需核验节点是否存在。 */
  suggestedNodeIds: List[NodeId],
  /** 是否经用户确认写入题库；生成 API 默认 false。 */
  savedQuestionId: Option[Long] = None,
  /** 本次命题使用的教材片段，保存时写入题目来源。 */
  textbookChunkIds: List[services.textbooks.objects.textbook.ChunkId] = Nil
)

object GeneratedQuestion:
  given Encoder[GeneratedQuestion] = deriveEncoder[GeneratedQuestion]
  given Decoder[GeneratedQuestion] = Decoder.instance { c =>
    for
      content <- c.get[QuestionContent]("content")
      nodes <- c.get[List[NodeId]]("suggestedNodeIds")
      saved <- c.get[Option[Long]]("savedQuestionId")
      chunks <- c.get[Option[List[services.textbooks.objects.textbook.ChunkId]]]("textbookChunkIds")
    yield GeneratedQuestion(content,nodes,saved,chunks.getOrElse(Nil))
  }
