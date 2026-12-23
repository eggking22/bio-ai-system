package services.textbooks.objects.textbook

import io.circe.{Encoder, Decoder}

/** 教材结构类别；树深度由父子关系决定。 */
enum StructureNodeKind:
  case Document, Chapter, Section, Paragraph

object StructureNodeKind:
  def toString(value: StructureNodeKind): String = value match
    case StructureNodeKind.Document => "document"
    case StructureNodeKind.Chapter => "chapter"
    case StructureNodeKind.Section => "section"
    case StructureNodeKind.Paragraph => "paragraph"
  def fromString(raw: String): Either[String, StructureNodeKind] =
    raw.trim.toLowerCase(java.util.Locale.ROOT) match
      case "document" => Right(StructureNodeKind.Document)
      case "chapter" => Right(StructureNodeKind.Chapter)
      case "section" => Right(StructureNodeKind.Section)
      case "paragraph" => Right(StructureNodeKind.Paragraph)
      case other => Left(s"不支持的教材结构类别：$other")
  given Encoder[StructureNodeKind] = Encoder.encodeString.contramap(toString)
  given Decoder[StructureNodeKind] = Decoder.decodeString.emap(fromString)
