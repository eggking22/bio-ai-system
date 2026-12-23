package services.generation.objects

import io.circe.{Encoder, Decoder}

/** 竞赛级别。 */
enum CompetitionLevel:
  /** 联赛级。 */
  case League
  /** 全国赛级。 */
  case National
  /** 国际生物奥赛级。 */
  case Ibo

object CompetitionLevel:
  def toString(value: CompetitionLevel): String = value match
    case CompetitionLevel.League => "league"
    case CompetitionLevel.National => "national"
    case CompetitionLevel.Ibo => "ibo"
  def fromString(raw: String): Either[String, CompetitionLevel] = raw.trim.toLowerCase(java.util.Locale.ROOT) match
    case "league" => Right(CompetitionLevel.League)
    case "national" => Right(CompetitionLevel.National)
    case "ibo" => Right(CompetitionLevel.Ibo)
    case other => Left(s"不支持的 CompetitionLevel 值： $other")
  given Encoder[CompetitionLevel] = Encoder.encodeString.contramap(toString)
  given Decoder[CompetitionLevel] = Decoder.decodeString.emap(fromString)
