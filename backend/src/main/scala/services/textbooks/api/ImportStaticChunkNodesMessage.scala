package services.textbooks.api
import cats.effect.IO
import cats.syntax.all.*
import java.sql.Connection
import services.system.api.APIMessage
import services.textbooks.objects.textbook.ChunkNode
import services.textbooks.tables.{TextbookTable,ChunkNodeTable}
import services.knowledge.tables.NodeTable
/** 逐教材一次性导入固定映射；调用方保证关联与版本标记共同提交。 */
final case class ImportStaticChunkNodesMessage(seedId:String,links:List[ChunkNode]) extends APIMessage[Int]:
  def plan(c:Connection):IO[Int]=for
    books <- TextbookTable.list(c)
    results <- links.groupBy(_.textbookId).toList.traverse { (book,entries) =>
      val version=s"$seedId:${book.value}"
      ChunkNodeTable.seedApplied(c,version).flatMap { applied =>
        if applied || !books.exists(_.id==book) then IO.pure(0)
        else for
          data <- TextbookTable.load(c,book)
          nodes <- NodeTable.list(c)
          _ <- IO {
            val chunks=data.chunks.map(_.id).toSet
            val nodeIds=nodes.map(_.id).toSet
            require(entries.forall(l=>chunks(l.chunkId) && nodeIds(l.nodeId.value)),"静态 chunk-node 种子与当前教材或知识图谱不一致")
          }
          existing <- ChunkNodeTable.list(c)
          fresh=entries.distinct.filterNot(existing.toSet)
          _ <- fresh.traverse_(ChunkNodeTable.insert(c,_))
          _ <- ChunkNodeTable.markSeedApplied(c,version)
        yield fresh.size
      }
    }
  yield results.sum
