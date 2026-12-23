package services.textbooks.objects.textbook

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}

/** 教材检索使用的文本片段。 */
final case class TextbookChunk(
  /** 当前记录的唯一标识。 */
  id: ChunkId,
  /** 所属教材标识。 */
  textbookId: TextbookId,
  /** 正文文本。 */
  text: String,
  /** 从章到节的标题路径。 */
  breadcrumb: List[String],
  /** 片段涉及的教材页码。 */
  pages: List[Int],
  /** 回链教材结构树的原始段落标识。 */
  paragraphIds: List[StructureNodeId],
  /** 在教材中的零基顺序，由导入层按原记录顺序赋值。 */
  chunkIndex: Int
)

object TextbookChunk:
  given Encoder[TextbookChunk] = deriveEncoder[TextbookChunk]
  given Decoder[TextbookChunk] = deriveDecoder[TextbookChunk]
