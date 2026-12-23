package services.imports.objects

import services.questions.objects.question.QuestionContent

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 允许不完整的导入预览草稿。 */
final case class ParsedQuestionDraft(
  /** 导入文档中题目的位置编号。 */
  itemIndex: Int,
  /** 保留的原始文本，便于人工修正。 */
  rawText: String,
  /** 结构化题目内容。 */
  content: Option[QuestionContent],
  /** 解析问题列表；为空不代表已完成全部业务审核。 */
  issues: List[ImportIssue]
)

object ParsedQuestionDraft:
  given Encoder[ParsedQuestionDraft] = deriveEncoder[ParsedQuestionDraft]
  given Decoder[ParsedQuestionDraft] = deriveDecoder[ParsedQuestionDraft]
