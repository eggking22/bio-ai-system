import cats.effect.{IO,IOApp}
import java.nio.file.Files
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import services.questions.objects.generation.api.*
import services.questions.objects.generation.objects.*
import services.questions.objects.generation.objects.apiTypes.*
import services.system.database.*
import services.questions.tables.*
object GenerationSmoke extends IOApp.Simple:
  def run: IO[Unit] =
    val server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0)
    val temp=Files.createTempDirectory("bio-generation-test")
    server.createContext("/chat/completions", e=>{
      val result="""{"choices":[{"message":{"content":"{\"questions\":[{\"statement\":\"细胞膜具有选择透过性。\",\"answer\":true,\"explanation\":\"细胞膜调节物质进出细胞。\"}]}"}}]}"""
      val bytes=result.getBytes("UTF-8")
      e.sendResponseHeaders(200,bytes.length)
      e.getResponseBody.write(bytes);e.close()
    })
    server.start()
    Files.writeString(temp.resolve(".env"),s"TOKENHUB_API_KEY=test-only\nTOKENHUB_MODEL=mock\nTOKENHUB_BASE_URL=http://127.0.0.1:${server.getAddress.getPort}\n")
    val request=GenerateQuestionsRequest(GenerationSpec(GenerationMaterial("细胞膜具有选择透过性。",Nil,MaterialMode.PastedText,Nil)),1)
    DatabaseSession.resource(DatabaseConfig("jdbc:sqlite::memory:","","","org.sqlite.JDBC")).use { db =>
      for
        _ <- db.transaction(c=>services.knowledge.tables.NodeTableInitializer.initialize(c) *> QuestionTableInitializer.initialize(c) *> services.knowledge.tables.QuestionNodeTableInitializer.initialize(c))
        result <- GenerateQuestionMessage(request,temp,Nil).plan
        before <- db.read(QuestionTable.list)
        _ <- IO(assert(before.isEmpty && result.questions.size==1))
        ids <- db.transaction(c=>SaveGeneratedQuestionsMessage(result.questions).plan(c))
        after <- db.read(QuestionTable.list)
        _ <- IO(assert(ids.size==1 && after.size==1 && after.head.content.explanation.nonEmpty))
        _ <- IO.println("GenerationSmoke passed: preview does not write; explicit save persists pending question")
      yield ()
    }.guarantee(IO {server.stop(0);Files.deleteIfExists(temp.resolve(".env"));Files.deleteIfExists(temp);()})
