package services.textbooks.objects.textbook.apiTypes

import services.textbooks.objects.textbook.*
import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 教材接口响应，待审核后接入消息和路由。 */
final case class TextbookStructureResponse(
  textbookId: TextbookId,
  /** 有序扁平结构，通过 parentId 还原树。 */
  nodes: List[TextbookStructureNode]
)

object TextbookStructureResponse:
  given Encoder[TextbookStructureResponse] = deriveEncoder[TextbookStructureResponse]
  given Decoder[TextbookStructureResponse] = deriveDecoder[TextbookStructureResponse]
