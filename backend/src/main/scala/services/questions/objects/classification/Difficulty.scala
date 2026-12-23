package services.questions.objects.classification

import io.circe.{Encoder, Decoder}

/** 题目难度。 */
enum Difficulty:
  /** 简单。 */
  case Easy
  /** 中等。 */
  case Medium
  /** 困难。 */
  case Hard

object Difficulty:
  def toString(value: Difficulty): String = value match
    case Difficulty.Easy => "easy"
    case Difficulty.Medium => "medium"
    case Difficulty.Hard => "hard"
  def fromString(raw: String): Either[String, Difficulty] = raw.trim.toLowerCase(java.util.Locale.ROOT) match
    case "easy" => Right(Difficulty.Easy)
    case "medium" => Right(Difficulty.Medium)
    case "hard" => Right(Difficulty.Hard)
    case other => Left(s"不支持的 Difficulty 值： $other")
  given Encoder[Difficulty] = Encoder.encodeString.contramap(toString)
  given Decoder[Difficulty] = Decoder.decodeString.emap(fromString)
