package services.generation.objects

import services.questions.objects.Difficulty

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 一次命题所需的参数。 */
final case class GenerationSpec(
  /** 供本次命题使用的素材。 */
  material: GenerationMaterial,
  /** 所属级别。 */
  level: CompetitionLevel,
  /** 题目难度。 */
  difficulty: Difficulty = Difficulty.Easy
)

object GenerationSpec:
  given Encoder[GenerationSpec] = deriveEncoder[GenerationSpec]
  given Decoder[GenerationSpec] = Decoder.instance { c =>
    for
      material <- c.get[GenerationMaterial]("material")
      level <- c.get[CompetitionLevel]("level")
      difficulty <- if c.downField("difficulty").succeeded then c.get[Difficulty]("difficulty") else Right(Difficulty.Easy)
    yield GenerationSpec(material, level, difficulty)
  }
