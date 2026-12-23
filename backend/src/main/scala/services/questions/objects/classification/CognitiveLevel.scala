package services.questions.objects.classification

import io.circe.{Encoder, Decoder}

/** 认知层级。 */
enum CognitiveLevel:
  /** 未分类；迁移原题时使用此值。 */
  case L0
  /** 记忆。 */
  case L1
  /** 理解。 */
  case L2
  /** 应用。 */
  case L3
  /** 分析。 */
  case L4

object CognitiveLevel:
  def toString(value: CognitiveLevel): String = value match
    case CognitiveLevel.L0 => "l0"
    case CognitiveLevel.L1 => "l1"
    case CognitiveLevel.L2 => "l2"
    case CognitiveLevel.L3 => "l3"
    case CognitiveLevel.L4 => "l4"
  def fromString(raw: String): Either[String, CognitiveLevel] = raw.trim.toLowerCase(java.util.Locale.ROOT) match
    case "l0" => Right(CognitiveLevel.L0)
    case "l1" => Right(CognitiveLevel.L1)
    case "l2" => Right(CognitiveLevel.L2)
    case "l3" => Right(CognitiveLevel.L3)
    case "l4" => Right(CognitiveLevel.L4)
    case other => Left(s"不支持的 CognitiveLevel 值： $other")
  given Encoder[CognitiveLevel] = Encoder.encodeString.contramap(toString)
  given Decoder[CognitiveLevel] = Decoder.decodeString.emap(fromString)
