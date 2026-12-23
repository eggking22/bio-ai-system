import cats.effect.{IO,IOApp}
import services.system.database.*
import services.knowledge.tables.*
import services.knowledge.objects.NodeId
import services.textbooks.tables.*
import services.textbooks.objects.textbook.*
import services.textbooks.api.*
import services.questions.objects.generation.api.*
import services.questions.objects.generation.objects.*
/** 隔离数据库验证：多节点、替换、回滚、可信素材读取及旧 JSON 兼容。 */
object GenerationMaterialsSmoke extends IOApp.Simple:
  def run:IO[Unit]=DatabaseSession.resource(DatabaseConfig("jdbc:sqlite::memory:","","","org.sqlite.JDBC")).use { db =>
    val book=TextbookId("test-book")
    val chunk=TextbookChunk(ChunkId("c1"),book,"细胞膜具有选择透过性。",List("细胞膜"),Nil,Nil,0)
    for
      seeds <- SeedData.load
      _ <- db.transaction(c=>NodeTableInitializer.initialize(c,seeds.nodes) *> TextbookTable.initialize(c) *> ChunkNodeTable.initialize(c))
      nodes <- db.read(NodeTable.list)
      selected=nodes.take(2).map(n=>NodeId(n.id))
      _ <- db.transaction(c=>TextbookTable.insert(c,TextbookData(Textbook(book,"测试教材","生物"),Nil,List(chunk))))
      _ <- db.transaction(c=>SaveChunkNodesMessage(book,List(chunk.id),selected).plan(c))
      materials <- db.read(c=>ListGenerationMaterialsMessage().plan(c))
      _ <- IO(assert(materials.head.chunks.head.nodeIds.toSet==selected.toSet))
      source=GenerationMaterial("客户端伪造正文",selected,MaterialMode.Graph,List(chunk.id),Some(book))
      resolved <- db.read(c=>ResolveGenerationMaterialMessage(source).plan(c))
      _ <- IO(assert(resolved.text==chunk.text && resolved.nodeIds.isEmpty && resolved.chunkIds==List(chunk.id)))
      bad <- db.transaction(c=>SaveChunkNodesMessage(book,List(chunk.id),List(NodeId("missing"))).plan(c)).attempt
      _ <- IO(assert(bad.isLeft))
      rollback <- db.transaction(c=>ChunkNodeTable.replace(c,book,List(chunk.id),Nil) *> IO.raiseError[Unit](new RuntimeException("rollback"))).attempt
      links <- db.read(ChunkNodeTable.list)
      _ <- IO(assert(rollback.isLeft && links.size==2))
      _ <- db.transaction(c=>SaveChunkNodesMessage(book,List(chunk.id),Nil).plan(c))
      imported <- db.transaction(c=>ImportStaticChunkNodesMessage("test-seed",List(ChunkNode(book,chunk.id,selected.head))).plan(c))
      repeated <- db.transaction(c=>ImportStaticChunkNodesMessage("test-seed",List(ChunkNode(book,chunk.id,selected.head))).plan(c))
      _ <- IO(assert(imported==1 && repeated==0))
      _ <- db.transaction(c=>SaveChunkNodesMessage(book,List(chunk.id),Nil).plan(c))
      afterClear <- db.transaction(c=>ImportStaticChunkNodesMessage("test-seed",List(ChunkNode(book,chunk.id,selected.head))).plan(c))
      _ <- IO(assert(afterClear==0))
      rejected <- db.read(c=>ResolveGenerationMaterialMessage(source).plan(c)).attempt
      _ <- IO(assert(rejected.isLeft))
      pasted <- db.read(c=>ResolveGenerationMaterialMessage(source.copy(mode=MaterialMode.PastedText)).plan(c))
      _ <- IO(assert(pasted.chunkIds.isEmpty && pasted.nodeIds.isEmpty && pasted.textbookId.isEmpty))
      _ <- IO.println("GenerationMaterialsSmoke passed: many-to-many, rollback, source validation, clear classification")
    yield ()
  }
