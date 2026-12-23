import cats.effect.{IO,IOApp}
import cats.syntax.all.*
import java.nio.file.Files
import services.system.database.*
import services.questions.api.*
import services.questions.tables.QuestionTable
import services.questions.objects.question.*
import services.questions.objects.classification.*
import services.questions.objects.partition.*
import services.knowledge.tables.QuestionNodeTable
import services.knowledge.objects.*

/** 文件型隔离库覆盖 Hikari 连接配置、迁移幂等、外键回滚和筛选。 */
object DatabaseSmoke extends IOApp.Simple:
  def run: IO[Unit] =
    for
      dir <- IO.blocking(Files.createTempDirectory("bio-db-smoke"))
      seeds <- SeedData.load
      _ <- DatabaseSession.resource(DatabaseConfig("jdbc:sqlite:"+dir.resolve("bank.db"),"","","org.sqlite.JDBC")).use { session =>
        val initialize = session.transaction(c=>DatabaseInitializer.questionBank(c) *>
          services.knowledge.tables.NodeTableInitializer.initialize(c,seeds.nodes) *>
          services.knowledge.tables.NodeRelationTableInitializer.initialize(c,seeds.links) *>
          ImportLegacyQuestionsMessage(seeds.questions,seeds.assignments).plan(c))
        for
          _ <- initialize *> initialize
          all <- session.transaction(c=>ListQuestionsMessage(None,None,None,"").plan(c))
          _ <- IO { assert(all.size==284); assert(all.forall(q=>q.content.cognitiveLevel==CognitiveLevel.L0 && q.reviewStatus==ReviewStatus.Pending)) }
          filtered <- session.transaction(c=>ListQuestionsMessage(Some(Difficulty.Easy),Some(ReviewStatus.Pending),None,"").plan(c))
          _ <- IO(assert(filtered.nonEmpty && filtered.forall(_.content.difficulty==Difficulty.Easy)))
          failed = seeds.questions.head.copy(id=QuestionId(999999))
          result <- session.transaction { c =>
            QuestionTable.insert(c,failed) *> QuestionNodeTable.insert(c,QuestionNode(failed.id,NodeId("missing"),ClassificationConfidence.High))
          }.attempt
          exists <- session.transaction(c=>QuestionTable.exists(c,failed.id))
          _ <- IO { assert(result.isLeft); assert(!exists) }
          _ <- session.transaction { c => IO.blocking {
            val s=c.createStatement()
            try
              val f=s.executeQuery("PRAGMA foreign_keys"); assert(f.next() && f.getInt(1)==1); f.close()
              val w=s.executeQuery("PRAGMA journal_mode"); assert(w.next() && w.getString(1)=="wal"); w.close()
              val b=s.executeQuery("PRAGMA busy_timeout"); assert(b.next() && b.getInt(1)==5000); b.close()
            finally s.close()
          }}
        yield ()
      }
      _ <- DatabaseSession.resource(DatabaseConfig("jdbc:sqlite:"+dir.resolve("learning.db"),"","","org.sqlite.JDBC"))
        .use(_.transaction(DatabaseInitializer.studentLearning))
      _ <- IO.println("PASS: migration 284, filters, repeat import, foreign keys, rollback, WAL, timeout, learning schema")
    yield ()

