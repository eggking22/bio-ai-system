package services.exams.objects
import io.circe.{Encoder,Decoder}
import io.circe.generic.semiauto.*
import java.time.Instant
/** 固定一次提交；同一提交键重试返回相同结果，不重复累计学习记录。 */
final case class ExamAttempt(id:String,examId:Long,studentId:Long,submissionKey:String,attemptNumber:Int,score:BigDecimal,totalScore:BigDecimal,results:List[ExamAnswerResult],submittedAt:Instant)
object ExamAttempt:
  given Encoder[ExamAttempt] = deriveEncoder
  given Decoder[ExamAttempt] = deriveDecoder
