package services.exams.api
import cats.effect.IO
import cats.syntax.all.*
import java.sql.Connection
import java.time.Instant
import services.system.api.APIMessage
import services.exams.objects.*
import services.exams.tables.*
import services.exams.utils.ExamAccess
import services.accounts.objects.{Student,AccountId,AccountRole}
import services.accounts.tables.{StudentTable,AccountTable}
import services.learning.api.RecordExamAnswerMessage
/** 判分、答卷、答题记录、掌握度和错题本全部在同一个连接事务中提交。 */
final case class SubmitExamMessage(student:Long,examId:Long,submissionKey:String,answers:List[ExamAnswer]) extends APIMessage[ExamAttempt]:
  def plan(c:Connection):IO[ExamAttempt]=for
    _ <- IO(require(submissionKey.matches("[a-zA-Z0-9-]{16,100}"),"无效提交键"))
    _ <- ExamTable.lock(c,examId)
    e <- ExamAccess.student(c,student,examId)
    previous <- ExamAttemptTable.list(c,examId,student)
    result <- previous.find(_.submissionKey==submissionKey) match
      case Some(old) =>
        IO {require(old.results.map(r=>ExamAnswer(r.questionId,r.selected)).toSet==answers.toSet && answers.size==old.results.size,"提交键已用于另一份答案");old}
      case None =>
        for
          profile <- ExamAccess.role(c,student,AccountRole.Student)
          qs <- ExamQuestionTable.list(c,examId)
          now=Instant.now
          _ <- IO {
            require(e.publication.get.deadline.forall(_.isAfter(now)),"试卷已截止")
            require(e.publication.get.allowRepeat || previous.isEmpty,"此试卷不允许重复作答")
            require(answers.map(_.questionId).distinct.size==answers.size && answers.map(_.questionId).toSet==qs.map(_.questionId.value).toSet,"须完整回答本试卷所有题目，且不可重复或夹带其他题目")
          }
          results=qs.map(q=>{val a=answers.find(_.questionId==q.questionId.value).get;val correct=a.selected==q.snapshot.body.answer;ExamAnswerResult(a.questionId,a.selected,correct,if correct then q.score else BigDecimal(0),q.snapshot.body.answer,q.snapshot.explanation)})
          attempt=ExamAttempt(java.util.UUID.randomUUID.toString,examId,student,submissionKey,previous.size+1,results.map(_.score).sum,qs.map(_.score).sum,results,now)
          _ <- AccountTable.lock(c,student)
          _ <- StudentTable.insert(c,Student(AccountId(student),profile.username,now))
          _ <- ExamAttemptTable.insert(c,attempt)
          _ <- qs.traverse_(q=>RecordExamAnswerMessage(student,q,answers.find(_.questionId==q.questionId.value).get.selected,attempt.id,now).plan(c))
        yield attempt
  yield result
