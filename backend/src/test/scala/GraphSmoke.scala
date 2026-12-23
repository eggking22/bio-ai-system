import cats.effect.{IO, IOApp}
import java.sql.DriverManager
import java.time.Instant
import services.knowledge.tables.*
import services.knowledge.api.*
import services.knowledge.objects.*
import services.questions.tables.*
import services.questions.objects.question.*
import services.questions.objects.classification.*
import services.questions.objects.partition.*

/** 隔离内存库：验证迁移幂等、挂载去重和未来题目的读取，不污染开发数据。 */
object GraphSmoke extends IOApp.Simple:
  def run: IO[Unit] =
    IO.blocking {
      Class.forName("org.sqlite.JDBC")
      val c = DriverManager.getConnection("jdbc:sqlite::memory:")
      val s = c.createStatement()
      try s.execute("PRAGMA foreign_keys=ON") finally s.close()
      c
    }.bracket { c =>
      val init = services.system.database.SeedData.load.flatMap(seeds => NodeTableInitializer.initialize(c,seeds.nodes) *> NodeRelationTableInitializer.initialize(c,seeds.links)) *>
        QuestionTableInitializer.initialize(c) *> QuestionNodeTableInitializer.initialize(c)
      for
        _ <- init *> init
        graph <- GetGraphMessage().plan(c)
        _ <- IO {
          assert(graph.nodes.size == 1896)
          assert(graph.nodes.map(_.domain).distinct.size == 11)
          assert(graph.links.size == 2078)
          val ids = graph.nodes.map(_.id).toSet
          assert(graph.nodes.forall(_.parentId.forall(ids.contains)))
          assert(graph.links.forall(l => ids(l.source) && ids(l.target)))
        }
        leaf = graph.nodes.find(_.depth == 3).get
        parent = leaf.parentId.get
        empty <- GetNodeQuestionsMessage(List(leaf.id)).plan(c)
        _ <- IO(assert(empty.questions.isEmpty))
        question = Question(QuestionId(1), QuestionContent(QuestionBody("酶能降低化学反应的活化能。", true), None),
          QuestionProvenance(QuestionSource.Manual,None,None,None,Nil),ReviewStatus.Approved,Instant.EPOCH,None)
        _ <- QuestionTable.insert(c,question)
        relation = QuestionNode(question.id,NodeId(leaf.id),ClassificationConfidence.High)
        _ <- QuestionNodeTable.insert(c,relation) *> QuestionNodeTable.insert(c,relation)
        direct <- GetNodeQuestionsMessage(List(leaf.id)).plan(c)
        parentOnly <- GetNodeQuestionsMessage(List(parent)).plan(c)
        _ <- IO {
          assert(direct.questions.size == 1)
          assert(direct.questions.head.statement == question.content.body.statement)
          assert(direct.questions.head.nodeIds == List(leaf.id))
          assert(parentOnly.questions.isEmpty, "后端不自动扩展可见性")
        }
        _ <- QuestionNodeTable.insert(c,QuestionNode(question.id,NodeId(parent),ClassificationConfidence.High))
        both <- GetNodeQuestionsMessage(List(parent,leaf.id)).plan(c)
        invalid <- GetNodeQuestionsMessage(List("missing-node")).plan(c).attempt
        _ <- IO {
          assert(both.questions.size == 1)
          assert(both.questions.head.nodeIds.toSet == Set(parent,leaf.id))
          assert(invalid.isLeft)
        }
        _ <- IO.println("PASS: 1896 nodes, 2078 links, idempotent import, empty/future questions, multi-node deduplication, invalid node")
      yield ()
    }(c => IO.blocking(c.close()))

