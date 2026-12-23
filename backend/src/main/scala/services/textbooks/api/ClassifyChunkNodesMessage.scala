package services.textbooks.api
import cats.effect.IO
import cats.syntax.all.*
import java.sql.Connection
import services.system.api.APIMessage
import services.textbooks.objects.textbook.*
import services.knowledge.objects.NodeId
import services.knowledge.tables.NodeTable
import services.textbooks.tables.{TextbookTable,ChunkNodeTable}
/** 按教材标题路径匹配知识节点全名；只追加明确的名称命中，保留人工分类。 */
final case class ClassifyChunkNodesMessage(textbookId:TextbookId,chunkIds:List[ChunkId]) extends APIMessage[Int]:
  def plan(c:Connection):IO[Int]=for
    data <- TextbookTable.load(c,textbookId)
    nodes <- NodeTable.list(c)
    existing <- ChunkNodeTable.list(c)
    _ <- IO {
      require(chunkIds.nonEmpty && chunkIds.size<=100,"请选择 1–100 个片段")
      require(chunkIds.forall(id=>data.chunks.exists(_.id==id)),"教材片段不存在")
    }
    links = data.chunks.filter(ch=>chunkIds.contains(ch.id)).flatMap(ch=>nodes.filter(n=>n.name.trim.length>=2 && ch.breadcrumb.exists(_.contains(n.name.trim))).map(n=>ChunkNode(textbookId,ch.id,NodeId(n.id)))).distinct.filterNot(existing.contains)
    _ <- links.traverse_(ChunkNodeTable.insert(c,_))
  yield links.size
