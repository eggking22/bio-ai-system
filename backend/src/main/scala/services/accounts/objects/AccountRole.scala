package services.accounts.objects

import io.circe.{Decoder, Encoder}

/** 账户角色 */
enum AccountRole:
  /** 学生：学习、诊断、个人错题及学习记录 */
  case Student
  /** 教师：题库、导入、生成、审核与组卷 */
  case Teacher

object AccountRole:
  def toString(value: AccountRole): String = value match
    case AccountRole.Student => "student"
    case AccountRole.Teacher => "teacher"
  def fromString(raw: String): Either[String, AccountRole] =
    raw.trim.toLowerCase(java.util.Locale.ROOT) match
      case "student" => Right(AccountRole.Student)
      case "teacher" => Right(AccountRole.Teacher)
      case other => Left(s"不支持的账户角色：$other")
  given Encoder[AccountRole] = Encoder.encodeString.contramap(toString)
  given Decoder[AccountRole] = Decoder.decodeString.emap(fromString)
