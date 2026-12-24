package services.exams.tables
import cats.effect.IO
import java.sql.Connection
import io.circe.syntax.*
import io.circe.parser.decode
import services.exams.objects.ExamAttempt
import services.system.database.JdbcSupport
/** 唯一提交键防网络重试重复计分；序号约束作为并发保护。 */
object ExamAttemptTable:
  private val schema="CREATE TABLE IF NOT EXISTS exam_attempts (id VARCHAR(100) PRIMARY KEY, exam_id INTEGER NOT NULL REFERENCES exams(id), student_id INTEGER NOT NULL REFERENCES accounts(id), submission_key VARCHAR(100) NOT NULL, attempt_number INTEGER NOT NULL, payload TEXT NOT NULL, UNIQUE(exam_id,student_id,submission_key), UNIQUE(exam_id,student_id,attempt_number))"
  private val insertSql="INSERT INTO exam_attempts(id,exam_id,student_id,submission_key,attempt_number,payload) VALUES (?,?,?,?,?,?)"
  private val listSql="SELECT payload FROM exam_attempts WHERE exam_id=? AND student_id=? ORDER BY attempt_number"
  def initialize(c:Connection):IO[Unit]=JdbcSupport.statement(c,schema){p=>p.execute();()}
  def insert(c:Connection,a:ExamAttempt):IO[Unit]=JdbcSupport.statement(c,insertSql){p=>p.setString(1,a.id);p.setLong(2,a.examId);p.setLong(3,a.studentId);p.setString(4,a.submissionKey);p.setInt(5,a.attemptNumber);p.setString(6,a.asJson.noSpaces);p.executeUpdate();()}
  def list(c:Connection,exam:Long,student:Long):IO[List[ExamAttempt]]=JdbcSupport.statement(c,listSql){p=>p.setLong(1,exam);p.setLong(2,student);JdbcSupport.rows(p)(r=>decode[ExamAttempt](r.getString(1)).fold(throw _,identity))}
