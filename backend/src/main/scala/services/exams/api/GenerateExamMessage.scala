package services.exams.api
import cats.effect.IO
import java.sql.Connection
import services.system.api.APIMessage
import services.accounts.objects.AccountRole
import services.exams.objects.*
import services.exams.objects.apiTypes.ExamPreview
import services.exams.utils.ExamAccess
import services.questions.tables.QuestionTable
import services.questions.objects.classification.QuestionSource
import services.knowledge.tables.{QuestionNodeTable,NodeTable}
/** 只预览不保存；筛选后按题干去重，不足时返回实际数量。 */
final case class GenerateExamMessage(teacher:Long,spec:ExamSpec) extends APIMessage[ExamPreview]:
  def plan(c:Connection):IO[ExamPreview]=for
    _ <- ExamAccess.role(c,teacher,AccountRole.Teacher)
    _ <- IO(require(spec.totalQuestions>=1 && spec.totalQuestions<=100,"题数须为 1–100"))
    nodes <- NodeTable.list(c)
    _ <- IO(require(spec.nodeIds.forall(n=>nodes.exists(_.id==n.value)),"知识节点不存在"))
    all <- QuestionTable.list(c)
    links <- QuestionNodeTable.assignments(c)
    result <- IO {
      val eligible=all.filter(q=>spec.difficulty.forall(_==q.content.difficulty) && spec.reviewStatus.forall(_==q.reviewStatus) && spec.source.forall(_==q.provenance.source) && (spec.includeRealExams || q.provenance.source!=QuestionSource.RealExam) && (spec.nodeIds.isEmpty || links.exists((id,node)=>id==q.id.value && spec.nodeIds.contains(node))))
        .groupBy(_.content.body.statement.replaceAll("\\s+","").toLowerCase(java.util.Locale.ROOT)).values.map(_.head).toList
      val chosen=scala.util.Random.shuffle(eligible).take(spec.totalQuestions)
      ExamPreview(chosen,spec.totalQuestions,chosen.size,Option.when(chosen.size<spec.totalQuestions)(s"符合条件且去重后仅有 ${chosen.size} 题，少于要求的 ${spec.totalQuestions} 题。"))
    }
  yield result
