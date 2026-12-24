package services.learning.tables
import cats.effect.IO
import java.sql.{Connection,ResultSet,Timestamp,Types}
import io.circe.syntax.*
import io.circe.parser.decode
import services.learning.objects.*
import services.accounts.objects.AccountId
import services.questions.objects.question.QuestionId
import services.knowledge.objects.NodeId
import services.questions.objects.classification.Difficulty
import services.system.database.JdbcSupport

/** AnswerRecord 的 JDBC 映射；JSON 只在此层编解码，事务由业务 API 调用方管理。 */
object AnswerRecordTable:
  private val insertSql="INSERT INTO answer_records(id,student_id,question_id,node_id,selected,is_correct,time_cost_sec,mode,session_id,created_at) VALUES (?,?,?,?,?,?,?,?,?,?)"
  def insert(c:Connection,v:AnswerRecord):IO[Unit]=JdbcSupport.statement(c,insertSql){p=>p.setLong(1,v.id.value);p.setLong(2,v.studentId.value);p.setLong(3,v.questionId.value);p.setString(4,v.nodeId.map(_.value).orNull);p.setBoolean(5,v.selected);p.setBoolean(6,v.isCorrect);v.timeCostSec.fold(p.setNull(7,Types.INTEGER))(p.setInt(7,_));p.setString(8,PracticeMode.toString(v.mode));p.setString(9,v.sessionId.map(_.value).orNull);p.setTimestamp(10,Timestamp.from(v.createdAt));p.executeUpdate();()}
