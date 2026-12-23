package services.textbooks.objects.textbook

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 教材结构节点标识；原始 ID 保留，与教材 ID 共同定位节点。 */
final case class StructureNodeId(
  value: String
)

object StructureNodeId:
  given Encoder[StructureNodeId] = deriveEncoder[StructureNodeId]
  given Decoder[StructureNodeId] = deriveDecoder[StructureNodeId]

