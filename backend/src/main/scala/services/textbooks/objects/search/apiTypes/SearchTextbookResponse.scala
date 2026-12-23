package services.textbooks.objects.search.apiTypes

import services.textbooks.objects.textbook.*
import services.textbooks.objects.search.*
import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 教材接口响应，待审核后接入消息和路由。 */
final case class SearchTextbookResponse(
  query: String,
  textbookId: TextbookId,
  mode: SearchMode,
  numChunks: Int,
  latencyMs: Long,
  hits: List[SearchHit]
)

object SearchTextbookResponse:
  given Encoder[SearchTextbookResponse] = deriveEncoder[SearchTextbookResponse]
  given Decoder[SearchTextbookResponse] = deriveDecoder[SearchTextbookResponse]
