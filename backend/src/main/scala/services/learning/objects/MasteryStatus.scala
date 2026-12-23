package services.learning.objects

import io.circe.{Decoder, Encoder}

/** 掌握状态 */
enum MasteryStatus:
  /** 尚未作答 */
  case Unattempted
  /** 学习中 */
  case Learning
  /** 达到掌握阈值 */
  case Mastered

object MasteryStatus:
  def toString(value: MasteryStatus): String = value match
    case MasteryStatus.Unattempted => "unattempted"
    case MasteryStatus.Learning => "learning"
    case MasteryStatus.Mastered => "mastered"
  def fromString(raw: String): Either[String, MasteryStatus] =
    raw.trim.toLowerCase(java.util.Locale.ROOT) match
      case "unattempted" => Right(MasteryStatus.Unattempted)
      case "learning" => Right(MasteryStatus.Learning)
      case "mastered" => Right(MasteryStatus.Mastered)
      case other => Left(s"不支持的掌握状态：$other")
  given Encoder[MasteryStatus] = Encoder.encodeString.contramap(toString)
  given Decoder[MasteryStatus] = Decoder.decodeString.emap(fromString)
