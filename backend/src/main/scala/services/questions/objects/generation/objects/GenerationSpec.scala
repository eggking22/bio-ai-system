package services.questions.objects.generation.objects

import services.questions.objects.classification.Difficulty
import services.questions.objects.classification.CognitiveLevel

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 一次命题所需的参数。 */
final case class GenerationSpec(
  /** 供本次命题使用的素材。 */
  material: GenerationMaterial,
  /** 题目难度，沿用题目领域类型。 */
  difficulty: Difficulty = Difficulty.Easy,
  /** 认知层级，沿用题目领域类型。 */
  cognitiveLevel: CognitiveLevel = CognitiveLevel.L0
)

object GenerationSpec:
  given Encoder[GenerationSpec] = deriveEncoder[GenerationSpec]
  given Decoder[GenerationSpec] = Decoder.instance { c =>
    for
      material <- c.get[GenerationMaterial]("material")
      difficulty <- if c.downField("difficulty").succeeded then c.get[Difficulty]("difficulty") else Right(Difficulty.Easy)
      cognitiveLevel <- if c.downField("cognitiveLevel").succeeded then c.get[CognitiveLevel]("cognitiveLevel") else Right(CognitiveLevel.L0)
    yield GenerationSpec(material, difficulty, cognitiveLevel)
  }
