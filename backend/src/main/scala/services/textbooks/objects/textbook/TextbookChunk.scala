package services.textbooks.objects.textbook

import io.circe.{Encoder, Decoder}
import io.circe.generic.semiauto.{deriveEncoder, deriveDecoder}
import services.knowledge.objects.NodeId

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
  chunkIndex: Int,
  /** 直接关联的知识节点，可关联多个。旧资产尚未分类时为空，不伪造节点。 */
  nodeIds: List[NodeId] = Nil
)

object TextbookChunk:
  given Encoder[TextbookChunk] = deriveEncoder[TextbookChunk]
  /** 兼容已入库的旧片段：缺少 nodeIds 时视为尚未分类。 */
  given Decoder[TextbookChunk] = Decoder.instance { c =>
    for
      id <- c.get[ChunkId]("id")
      textbookId <- c.get[TextbookId]("textbookId")
      text <- c.get[String]("text")
      breadcrumb <- c.get[List[String]]("breadcrumb")
      pages <- c.get[List[Int]]("pages")
      paragraphIds <- c.get[List[StructureNodeId]]("paragraphIds")
      chunkIndex <- c.get[Int]("chunkIndex")
      nodeIds <- if c.downField("nodeIds").succeeded then c.get[List[NodeId]]("nodeIds") else Right(Nil)
    yield TextbookChunk(id,textbookId,text,breadcrumb,pages,paragraphIds,chunkIndex,nodeIds.distinct)
  }
