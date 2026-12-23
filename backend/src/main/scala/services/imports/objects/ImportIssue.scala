package services.imports.objects

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 文档解析发现的问题。 */
final case class ImportIssue(
  /** 导入文档中题目的位置编号。 */
  itemIndex: Int,
  /** 存在问题的字段名称。 */
  field: String,
  /** 面向使用者的问题说明。 */
  message: String
)

object ImportIssue:
  given Encoder[ImportIssue] = deriveEncoder[ImportIssue]
  given Decoder[ImportIssue] = deriveDecoder[ImportIssue]
