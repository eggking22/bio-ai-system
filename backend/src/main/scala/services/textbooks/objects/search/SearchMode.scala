package services.textbooks.objects.search

import io.circe.{Encoder, Decoder}

/** 教材检索模式。 */
enum SearchMode:
  /** 混合检索。 */
  case Hybrid
  /** 向量检索。 */
  case Dense
  /** 关键词检索。 */
  case Sparse

object SearchMode:
  def toString(value: SearchMode): String = value match
    case SearchMode.Hybrid => "hybrid"
    case SearchMode.Dense => "dense"
    case SearchMode.Sparse => "sparse"
  def fromString(raw: String): Either[String, SearchMode] = raw.trim.toLowerCase(java.util.Locale.ROOT) match
    case "hybrid" => Right(SearchMode.Hybrid)
    case "dense" => Right(SearchMode.Dense)
    case "sparse" => Right(SearchMode.Sparse)
    case other => Left(s"不支持的 SearchMode 值： $other")
  given Encoder[SearchMode] = Encoder.encodeString.contramap(toString)
  given Decoder[SearchMode] = Decoder.decodeString.emap(fromString)
