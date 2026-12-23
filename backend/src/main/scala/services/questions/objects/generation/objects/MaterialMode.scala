package services.questions.objects.generation.objects

import io.circe.{Encoder, Decoder}

/** 素材取得方式。 */
enum MaterialMode:
  /** 节或节标题匹配。 */
  case Graph
  case Section
  /** 检索取得。 */
  case Retrieval
  /** 无教材证据的知识结构兜底。 */
  case Fallback
  /** 用户粘贴文本。 */
  case PastedText

object MaterialMode:
  def toString(value: MaterialMode): String = value match
    case MaterialMode.Graph => "graph"
    case MaterialMode.Section => "section"
    case MaterialMode.Retrieval => "retrieval"
    case MaterialMode.Fallback => "fallback"
    case MaterialMode.PastedText => "pasted_text"
  def fromString(raw: String): Either[String, MaterialMode] = raw.trim.toLowerCase(java.util.Locale.ROOT) match
    case "graph" => Right(MaterialMode.Graph)
    case "section" => Right(MaterialMode.Section)
    case "retrieval" => Right(MaterialMode.Retrieval)
    case "fallback" => Right(MaterialMode.Fallback)
    case "pasted_text" => Right(MaterialMode.PastedText)
    case other => Left(s"不支持的 MaterialMode 值： $other")
  given Encoder[MaterialMode] = Encoder.encodeString.contramap(toString)
  given Decoder[MaterialMode] = Decoder.decodeString.emap(fromString)
