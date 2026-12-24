package services.exams.objects.apiTypes
import io.circe.{Encoder,Decoder}
import io.circe.generic.semiauto.*

/** 学生作答前的题目；绝不包含答案和解析。 */
final case class StudentExamQuestion(questionId:Long,order:Int,score:BigDecimal,statement:String)
object StudentExamQuestion:
  given Encoder[StudentExamQuestion] = deriveEncoder
  given Decoder[StudentExamQuestion] = deriveDecoder
