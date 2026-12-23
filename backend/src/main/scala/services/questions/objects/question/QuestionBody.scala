package services.questions.objects.question
import services.questions.objects.classification.*

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}

/** 一道判断题：对一句完整的生物学陈述判断正误。
  * “正负”表示陈述成立或不成立，与句子是否使用否定词无关。
  * 单句、单一判断目标由命题和人工审核保证，不通过标点切分来猜测。
  */
final case class QuestionBody(
  /** 待判断的一句陈述，例如“酶能降低化学反应的活化能”。 */
  statement: String,
  /** 标准答案：true 表示陈述正确，false 表示陈述错误。 */
  answer: Boolean
)

object QuestionBody:
  given Encoder[QuestionBody] = deriveEncoder[QuestionBody]

  /** JSON 必须提供布尔答案；空白陈述会返回解码错误。 */
  given Decoder[QuestionBody] = deriveDecoder[QuestionBody].emap(validate)

  /** 纯值校验；后端直接构造对象后也可显式调用。 */
  def validate(body: QuestionBody): Either[String, QuestionBody] =
    Either.cond(body.statement.trim.nonEmpty, body, "判断题陈述不能为空")
