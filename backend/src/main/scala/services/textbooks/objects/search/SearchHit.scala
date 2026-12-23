package services.textbooks.objects.search

import services.textbooks.objects.textbook.TextbookChunk
import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 教材检索命中结果。 */
final case class SearchHit(
  /** 命中的教材片段。 */
  chunk: TextbookChunk,
  /** 当前模式最终用于排序的检索得分。 */
  score: Double,
  /** 检索结果排名。 */
  rank: Int,
  /** 未参与该检索通道时为空；不同通道分数不可直接比较。 */
  denseScore: Option[Double],
  sparseScore: Option[Double],
  fusionScore: Option[Double]
)

object SearchHit:
  given Encoder[SearchHit] = deriveEncoder[SearchHit]
  given Decoder[SearchHit] = deriveDecoder[SearchHit]
