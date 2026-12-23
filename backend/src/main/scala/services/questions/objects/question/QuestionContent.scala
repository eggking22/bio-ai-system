package services.questions.objects.question
import services.questions.objects.classification.*

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 与数据库标识无关的题目内容。 */
final case class QuestionContent(
  /** 一句待判断的陈述及其布尔标准答案。 */
  body: QuestionBody,
  /** 可选答案解析。 */
  explanation: Option[String],
  /** 题目难度。 */
  difficulty: Difficulty = Difficulty.Easy,
  /** 认知层级；默认未分类，迁移原题时显式设为 L0。 */
  cognitiveLevel: CognitiveLevel = CognitiveLevel.L0
)

object QuestionContent:
  given Encoder[QuestionContent] = deriveEncoder[QuestionContent]
  // 缺字段时采用默认值；显式 null 或非法枚举仍返回错误。
  given Decoder[QuestionContent] = Decoder.instance { c =>
    for
      body <- c.get[QuestionBody]("body")
      explanation <- c.get[Option[String]]("explanation")
      difficulty <- if c.downField("difficulty").succeeded then c.get[Difficulty]("difficulty") else Right(Difficulty.Easy)
      cognitiveLevel <- if c.downField("cognitiveLevel").succeeded then c.get[CognitiveLevel]("cognitiveLevel") else Right(CognitiveLevel.L0)
    yield QuestionContent(body, explanation, difficulty, cognitiveLevel)
  }
