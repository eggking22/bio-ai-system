package services.exams.routes
import cats.effect.IO
import io.circe.{Json,Decoder}
import io.circe.syntax.*
import java.time.Instant
import services.system.database.DatabaseSession
import services.accounts.objects.apiTypes.LoginProfile
import services.exams.objects.*
import services.exams.api.*
/** 路由只负责解码和使用会话可信身份；全部业务通过公开 Message 执行。 */
object ExamsRoutes:
  val names=Set("generateexam","saveexamdraft","listteacherexams","getteacherexam","publishexam","withdrawexam","liststudentexams","getstudentexam","submitexam","listexamstudents")
  def handle(name:String,json:Json,profile:LoginProfile,bank:DatabaseSession):IO[Json]=
    def get[A:Decoder](field:String):IO[A]=IO.fromEither(json.hcursor.get[A](field).left.map(e=>new IllegalArgumentException(e.message)))
    val id=profile.id
    name match
      case "generateexam" => get[ExamSpec]("spec").flatMap(s=>bank.transaction(c=>GenerateExamMessage(id,s).plan(c))).map(_.asJson)
      case "saveexamdraft" =>
        (for
          name <- get[String]("name")
          description <- get[Option[String]]("description")
          spec <- get[ExamSpec]("spec")
          items <- get[List[ExamDraftItem]]("items")
          result <- bank.transaction(c=>SaveExamDraftMessage(id,name,description,spec,items).plan(c))
        yield result).map(_.asJson)
      case "listteacherexams" => bank.transaction(c=>ListTeacherExamsMessage(id).plan(c)).map(_.asJson)
      case "getteacherexam" => get[Long]("examId").flatMap(e=>bank.transaction(c=>GetTeacherExamMessage(id,e).plan(c))).map(_.asJson)
      case "listexamstudents" => bank.transaction(c=>ListExamStudentsMessage(id).plan(c)).map(_.asJson)
      case "publishexam" =>
        (for
          exam <- get[Long]("examId")
          all <- get[Boolean]("allStudents")
          students <- get[List[Long]]("studentIds")
          repeat <- get[Boolean]("allowRepeat")
          deadline <- get[Option[Instant]]("deadline")
          result <- bank.transaction(c=>PublishExamMessage(id,exam,all,students,repeat,deadline).plan(c))
        yield result).map(_.asJson)
      case "withdrawexam" => get[Long]("examId").flatMap(e=>bank.transaction(c=>WithdrawExamMessage(id,e).plan(c))).map(_.asJson)
      case "liststudentexams" => bank.transaction(c=>ListStudentExamsMessage(id).plan(c)).map(_.asJson)
      case "getstudentexam" => get[Long]("examId").flatMap(e=>bank.transaction(c=>GetStudentExamMessage(id,e).plan(c))).map(_.asJson)
      case "submitexam" =>
        (for
          exam <- get[Long]("examId")
          key <- get[String]("submissionKey")
          answers <- get[List[ExamAnswer]]("answers")
          result <- bank.transaction(c=>SubmitExamMessage(id,exam,key,answers).plan(c))
        yield result).map(_.asJson)
      case _ => IO.raiseError(new IllegalArgumentException("未知试卷 API"))
