package services.exams.tables
import cats.effect.IO
import java.sql.Connection
import io.circe.syntax.*
import io.circe.parser.decode
import services.exams.objects.*
import services.system.database.JdbcSupport
/** 快照不可编辑；与原关联表同事务写入，按 order_number 读取。 */
object ExamQuestionTable:
  private val schema="CREATE TABLE IF NOT EXISTS exam_question_snapshots (exam_id INTEGER NOT NULL, question_id INTEGER NOT NULL, payload TEXT NOT NULL, PRIMARY KEY(exam_id,question_id), FOREIGN KEY(exam_id,question_id) REFERENCES exam_questions(exam_id,question_id))"
  private val insertSql="INSERT INTO exam_questions(exam_id,question_id,order_number,score) VALUES (?,?,?,?)"
  private val snapshotSql="INSERT INTO exam_question_snapshots(exam_id,question_id,payload) VALUES (?,?,?)"
  private val listSql="SELECT s.payload FROM exam_questions q JOIN exam_question_snapshots s ON q.exam_id=s.exam_id AND q.question_id=s.question_id WHERE q.exam_id=? ORDER BY q.order_number"
  def initialize(c:Connection):IO[Unit]=JdbcSupport.statement(c,schema){p=>p.execute();()}
  def insert(c:Connection,q:ExamQuestion):IO[Unit]=JdbcSupport.statement(c,insertSql){p=>p.setLong(1,q.examId.value);p.setLong(2,q.questionId.value);p.setInt(3,q.order);p.setBigDecimal(4,q.score.bigDecimal);p.executeUpdate();()} *>
    JdbcSupport.statement(c,snapshotSql){p=>p.setLong(1,q.examId.value);p.setLong(2,q.questionId.value);p.setString(3,q.asJson.noSpaces);p.executeUpdate();()}
  def list(c:Connection,id:Long):IO[List[ExamQuestion]]=JdbcSupport.statement(c,listSql){p=>p.setLong(1,id);JdbcSupport.rows(p)(r=>decode[ExamQuestion](r.getString(1)).fold(throw _,identity))}
