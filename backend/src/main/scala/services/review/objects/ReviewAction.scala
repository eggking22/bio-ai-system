package services.review.objects

import io.circe.{Encoder, Decoder}

/** 审核日志记录的操作类别。 */
enum ReviewAction:
  /** 通过。 */
  case Approve
  /** 拒绝。 */
  case Reject
  /** 修改。 */
  case Edit
  /** 重新分类。 */
  case Reclassify

object ReviewAction:
  def toString(value: ReviewAction): String = value match
    case ReviewAction.Approve => "approve"
    case ReviewAction.Reject => "reject"
    case ReviewAction.Edit => "edit"
    case ReviewAction.Reclassify => "reclassify"
  def fromString(raw: String): Either[String, ReviewAction] = raw.trim.toLowerCase(java.util.Locale.ROOT) match
    case "approve" => Right(ReviewAction.Approve)
    case "reject" => Right(ReviewAction.Reject)
    case "edit" => Right(ReviewAction.Edit)
    case "reclassify" => Right(ReviewAction.Reclassify)
    case other => Left(s"不支持的 ReviewAction 值： $other")
  given Encoder[ReviewAction] = Encoder.encodeString.contramap(toString)
  given Decoder[ReviewAction] = Decoder.decodeString.emap(fromString)
