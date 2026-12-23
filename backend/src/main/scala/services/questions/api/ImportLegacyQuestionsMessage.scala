package services.questions.api
import cats.effect.IO
import cats.syntax.all.*
import java.sql.Connection
import services.system.api.APIMessage
import services.questions.objects.question.Question
import services.questions.objects.classification.LegacyStatementCorrection
import services.knowledge.objects.QuestionNode
import services.questions.tables.QuestionTable
import services.knowledge.tables.QuestionNodeTable

/** 迁移已解析的题目与关联；调用方用一个题库事务执行，不覆盖后续审核修改。 */
final case class ImportLegacyQuestionsMessage(questions: List[Question], assignments: List[QuestionNode], corrections: List[LegacyStatementCorrection] = Nil)
  extends APIMessage[Unit]:
  def plan(c: Connection): IO[Unit] =
    questions.traverse_ { q =>
      QuestionTable.exists(c,q.id).flatMap { exists =>
        if exists then IO.unit
        else QuestionTable.insert(c,q) *> assignments.filter(_.questionId==q.id).traverse_(QuestionNodeTable.insert(c,_))
      }
    } *> corrections.traverse_(QuestionTable.correctLegacyStatement(c,_))

