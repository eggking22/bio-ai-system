package services.generation.objects

import services.knowledge.objects.NodeId
import services.questions.objects.QuestionContent
import services.questions.objects.QuestionProvenance

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 生成后尚未入库的题目。 */
final case class GeneratedQuestion(
  /** 结构化题目内容。 */
  content: QuestionContent,
  /** 题目来源及证据。 */
  provenance: QuestionProvenance,
  /** AI 建议挂载的节点，保存前需核验节点是否存在。 */
  suggestedNodeIds: List[NodeId]
)

object GeneratedQuestion:
  given Encoder[GeneratedQuestion] = deriveEncoder[GeneratedQuestion]
  given Decoder[GeneratedQuestion] = deriveDecoder[GeneratedQuestion]
