package services.learning.api
import cats.effect.IO
import cats.syntax.all.*
import java.sql.Connection
import java.time.Instant
import services.system.api.APIMessage
import services.learning.objects.*
import services.learning.tables.*
import services.accounts.objects.AccountId
import services.exams.objects.ExamQuestion
/** 单题记录、节点掌握度、错题本与试卷提交共用外层事务；按累计正确率更新。 */
final case class RecordExamAnswerMessage(student:Long,question:ExamQuestion,selected:Boolean,attemptId:String,now:Instant) extends APIMessage[Unit]:
  def plan(c:Connection):IO[Unit]=
    val correct=selected==question.snapshot.body.answer
    def id=java.util.concurrent.ThreadLocalRandom.current().nextLong(1000000000000L,9000000000000000L)
    for
      _ <- AnswerRecordTable.insert(c,AnswerRecord(AnswerRecordId(id),AccountId(student),question.questionId,question.nodeIds.headOption,selected,correct,None,PracticeMode.Exam,Some(PracticeSessionId(attemptId)),now))
      _ <- question.nodeIds.distinct.traverse_ { node =>
        NodeMasteryTable.find(c,student,node.value).flatMap { old =>
          val attempts=old.fold(0)(_.attempts)+1
          val count=old.fold(0)(_.correctCount)+(if correct then 1 else 0)
          val mastery=100.0*count/attempts
          val value=NodeMastery(AccountId(student),node,attempts,count,mastery,(RecentAnswerResult(correct,question.snapshot.difficulty)::old.toList.flatMap(_.recentResults)).take(20),Some(question.snapshot.difficulty),if attempts>=3 && mastery>=80 then MasteryStatus.Mastered else MasteryStatus.Learning,if attempts>=10 then MasteryConfidence.High else if attempts>=3 then MasteryConfidence.Medium else MasteryConfidence.Low,old.flatMap(_.firstAt).orElse(Some(now)),Some(now))
          if old.isDefined then NodeMasteryTable.update(c,value) else NodeMasteryTable.insert(c,value)
        }
      }
      old <- WrongBookItemTable.find(c,student,question.questionId.value)
      _ <- old match
        case None if correct => IO.unit
        case None => WrongBookItemTable.insert(c,WrongBookItem(WrongBookItemId(id),AccountId(student),question.questionId,question.nodeIds.headOption,1,List(WrongAnswer(selected,now)),now,0,false,None,None,now,now))
        case Some(w) =>
          val value=if correct then w.copy(reattemptCount=w.reattemptCount+1,resolved=true,resolvedAt=Some(now),updatedAt=now)
            else w.copy(errorCount=w.errorCount+1,wrongAnswers=(WrongAnswer(selected,now)::w.wrongAnswers).take(10),lastWrongAt=now,reattemptCount=w.reattemptCount+1,resolved=false,resolvedAt=None,updatedAt=now)
          WrongBookItemTable.update(c,value)
    yield ()
