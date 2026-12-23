package services.accounts.objects

import io.circe.{Decoder, Encoder}

/** 后端权限 */
enum Permission:
  /** 练习与诊断 */
  case Study
  /** 仅查看自己的学习数据 */
  case ReadOwnLearning
  /** 管理题库、分类与分区 */
  case ManageQuestions
  /** 生成与导入题目 */
  case GenerateQuestions
  /** 审核题目 */
  case ReviewQuestions
  /** 组卷与试卷管理 */
  case ManageExams
  /** 管理知识节点和教材 */
  case ManageKnowledge

object Permission:
  def toString(value: Permission): String = value match
    case Permission.Study => "study"
    case Permission.ReadOwnLearning => "read_own_learning"
    case Permission.ManageQuestions => "manage_questions"
    case Permission.GenerateQuestions => "generate_questions"
    case Permission.ReviewQuestions => "review_questions"
    case Permission.ManageExams => "manage_exams"
    case Permission.ManageKnowledge => "manage_knowledge"
  def fromString(raw: String): Either[String, Permission] =
    raw.trim.toLowerCase(java.util.Locale.ROOT) match
      case "study" => Right(Permission.Study)
      case "read_own_learning" => Right(Permission.ReadOwnLearning)
      case "manage_questions" => Right(Permission.ManageQuestions)
      case "generate_questions" => Right(Permission.GenerateQuestions)
      case "review_questions" => Right(Permission.ReviewQuestions)
      case "manage_exams" => Right(Permission.ManageExams)
      case "manage_knowledge" => Right(Permission.ManageKnowledge)
      case other => Left(s"不支持的后端权限：$other")
  given Encoder[Permission] = Encoder.encodeString.contramap(toString)
  given Decoder[Permission] = Decoder.decodeString.emap(fromString)
