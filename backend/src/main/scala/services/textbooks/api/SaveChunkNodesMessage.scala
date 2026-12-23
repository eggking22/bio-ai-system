package services.textbooks.api
import cats.effect.IO
import java.sql.Connection
import services.system.api.APIMessage
import services.textbooks.objects.textbook.*
import services.knowledge.objects.NodeId
import services.knowledge.tables.NodeTable
import services.textbooks.tables.{TextbookTable,ChunkNodeTable}
/** 在调用方统一事务内替换片段分类。空列表表示清除关联。 */
final case class SaveChunkNodesMessage(textbookId:TextbookId,chunkIds:List[ChunkId],nodeIds:List[NodeId]) extends APIMessage[Unit]:
  def plan(c:Connection):IO[Unit]=for
    data <- TextbookTable.load(c,textbookId)
    nodes <- NodeTable.list(c)
    _ <- IO {
      require(chunkIds.nonEmpty && chunkIds.size<=100,"请选择 1–100 个片段")
      require(chunkIds.forall(id=>data.chunks.exists(_.id==id)),"教材片段不存在")
      require(nodeIds.forall(id=>nodes.exists(_.id==id.value)),"知识节点不存在")
    }
    _ <- ChunkNodeTable.replace(c,textbookId,chunkIds.distinct,nodeIds.distinct)
  yield ()
