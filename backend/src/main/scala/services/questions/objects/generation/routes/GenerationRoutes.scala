package services.questions.objects.generation.routes
import cats.effect.IO
import io.circe.Json
import io.circe.syntax.*
import java.nio.file.Path
import services.system.database.DatabaseSession
import services.questions.objects.generation.api.*
import services.questions.objects.generation.objects.*
import services.questions.objects.generation.objects.apiTypes.*
import services.knowledge.tables.NodeTable
object GenerationRoutes:
  def handle(name:String,json:Json,bank:DatabaseSession,root:Path):IO[Json] =
    if name=="listgenerationmaterials" then bank.read(c=>ListGenerationMaterialsMessage().plan(c)).map(_.asJson)
    else if name=="classifychunknodes" then
      IO.fromEither(for
        book <- json.hcursor.get[services.textbooks.objects.textbook.TextbookId]("textbookId")
        chunks <- json.hcursor.get[List[services.textbooks.objects.textbook.ChunkId]]("chunkIds")
      yield services.textbooks.api.ClassifyChunkNodesMessage(book,chunks)).handleErrorWith(e=>IO.raiseError(new IllegalArgumentException(e.getMessage))).flatMap(m=>bank.transaction(m.plan)).map(n=>Json.obj("added"->Json.fromInt(n)))
    else if name=="savechunknodes" then
      val cursor=json.hcursor
      IO.fromEither(for
        book <- cursor.get[services.textbooks.objects.textbook.TextbookId]("textbookId")
        chunks <- cursor.get[List[services.textbooks.objects.textbook.ChunkId]]("chunkIds")
        nodes <- cursor.get[List[services.knowledge.objects.NodeId]]("nodeIds")
      yield services.textbooks.api.SaveChunkNodesMessage(book,chunks,nodes)).handleErrorWith(e=>IO.raiseError(new IllegalArgumentException(e.getMessage))).flatMap(m=>bank.transaction(m.plan)).as(Json.obj("saved"->Json.True))
    else if name=="generatequestion" then
      IO.fromEither(json.hcursor.get[GenerateQuestionsRequest]("request").left.map(e=>new IllegalArgumentException(e.message)))
        .flatMap(r=>bank.read(c=>ResolveGenerationMaterialMessage(r.spec.material).plan(c)).flatMap(material=>bank.read(NodeTable.list).flatMap(nodes=>GenerateQuestionMessage(r.copy(spec=r.spec.copy(material=material)),root,nodes).plan))).map(_.asJson)
    else
      IO.fromEither(json.hcursor.get[List[GeneratedQuestion]]("questions").left.map(e=>new IllegalArgumentException(e.message)))
        .flatMap(q=>bank.transaction(c=>SaveGeneratedQuestionsMessage(q).plan(c))).map(ids=>Json.obj("ids"->ids.asJson))
