package services.questions.objects.generation.api
import cats.effect.IO
import cats.syntax.all.*
import java.sql.Connection
import java.time.Instant
import services.system.api.APIMessage
import services.questions.objects.generation.objects.GeneratedQuestion
import services.questions.objects.question.*
import services.questions.objects.classification.*
import services.questions.tables.QuestionTable
import services.knowledge.tables.QuestionNodeTable
import services.knowledge.objects.{QuestionNode,ClassificationConfidence}
import services.knowledge.tables.NodeTable
/** 调用方以单个事务保存整批题目；生成草稿的节点建议不会自动挂载。 */
final case class SaveGeneratedQuestionsMessage(questions: List[GeneratedQuestion]) extends APIMessage[List[Long]]:
  def plan(c: Connection): IO[List[Long]] =
    IO {
      require(questions.nonEmpty && questions.size<=30,"请选择 1–30 道题目")
      questions.foreach { q =>
        require(q.savedQuestionId.isEmpty,"题目已经保存")
        require(q.content.body.statement.trim.nonEmpty && q.content.body.statement.length<=3000,"题干长度无效")
        require(q.content.explanation.exists(s=>s.trim.nonEmpty && s.length<=10000),"请填写解析")
      }
    } *> questions.traverse { draft =>
      val id=QuestionId(java.util.concurrent.ThreadLocalRandom.current().nextLong(1000000000000L,9000000000000000L))
      val q=Question(id,draft.content,QuestionProvenance(QuestionSource.AiGenerated,None,None,None,draft.textbookChunkIds.distinct),ReviewStatus.Pending,Instant.now,None)
      for
        nodes <- NodeTable.list(c)
        _ <- IO.raiseWhen(draft.suggestedNodeIds.exists(n => !nodes.exists(_.id==n.value)))(new IllegalArgumentException("题目关联了不存在的知识节点"))
        _ <- QuestionTable.insert(c,q)
        _ <- draft.suggestedNodeIds.distinct.traverse_(node=>QuestionNodeTable.insert(c,QuestionNode(id, node, ClassificationConfidence.Medium)))
      yield id.value
    }
