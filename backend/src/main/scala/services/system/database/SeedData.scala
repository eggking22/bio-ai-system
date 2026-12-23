package services.system.database
import cats.effect.IO
import io.circe.Json
import io.circe.parser.decode
import services.knowledge.objects.apiTypes.GraphLink
import services.knowledge.objects.QuestionNode
import services.questions.objects.question.Question
import services.questions.objects.classification.LegacyStatementCorrection

/** 在事务开始前读取并解析迁移文件，事务内只接收已经类型化的数据。 */
final case class SeedData(nodes: List[Json], links: List[GraphLink], questions: List[Question], assignments: List[QuestionNode], corrections: List[LegacyStatementCorrection])
object SeedData:
  private def read[A: io.circe.Decoder](name: String): IO[A] = IO.blocking {
    val stream = Option(getClass.getResourceAsStream("/"+name)).getOrElse(throw new IllegalStateException("缺少资源："+name))
    val raw = try new String(stream.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8) finally stream.close()
    decode[A](raw).fold(throw _,identity)
  }
  def load: IO[SeedData] = for
    nodes <- read[List[Json]]("knowledge-nodes.json")
    links <- read[List[GraphLink]]("knowledge-links.json")
    questions <- read[List[Question]]("migrated-questions.json")
    assignments <- read[List[QuestionNode]]("migrated-question-nodes.json")
    corrections <- read[List[LegacyStatementCorrection]]("migration-corrections.json")
  yield SeedData(nodes,links,questions,assignments,corrections)

