package services.questions.api
import cats.effect.IO
import java.sql.Connection
import services.system.api.APIMessage
import services.questions.objects.question.*
import services.questions.objects.classification.*
import services.questions.objects.partition.*
import services.questions.tables.QuestionTable

/** 题库管理只读查询；过滤值使用领域枚举，搜索按字面子串处理。 */
final case class ListQuestionsMessage(
  difficulty: Option[Difficulty], status: Option[ReviewStatus], source: Option[QuestionSource], search: String
) extends APIMessage[List[Question]]:
  def plan(c: Connection): IO[List[Question]] =
    QuestionTable.list(c).map(_.filter { q =>
      difficulty.forall(_==q.content.difficulty) && status.forall(_==q.reviewStatus) &&
      source.forall(_==q.provenance.source) &&
      q.content.body.statement.toLowerCase(java.util.Locale.ROOT).contains(search.trim.toLowerCase(java.util.Locale.ROOT))
    })

