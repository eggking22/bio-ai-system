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

/** WrongBookItem 的 JDBC 映射；JSON 只在此层编解码，事务由业务 API 调用方管理。 */
object WrongBookItemTable:
  private val insertSql="INSERT INTO wrongbook_items(id,student_id,question_id,node_id,error_count,wrong_answers,last_wrong_at,reattempt_count,resolved,resolved_at,next_review_at,created_at,updated_at) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)"
  def insert(c:Connection,v:WrongBookItem):IO[Unit]=JdbcSupport.statement(c,insertSql){p=>p.setLong(1,v.id.value);p.setLong(2,v.studentId.value);p.setLong(3,v.questionId.value);p.setString(4,v.nodeId.map(_.value).orNull);p.setInt(5,v.errorCount);p.setString(6,v.wrongAnswers.asJson.noSpaces);p.setTimestamp(7,Timestamp.from(v.lastWrongAt));p.setInt(8,v.reattemptCount);p.setBoolean(9,v.resolved);v.resolvedAt.fold(p.setNull(10,Types.TIMESTAMP))(t=>p.setTimestamp(10,Timestamp.from(t)));v.nextReviewAt.fold(p.setNull(11,Types.TIMESTAMP))(t=>p.setTimestamp(11,Timestamp.from(t)));p.setTimestamp(12,Timestamp.from(v.createdAt));p.setTimestamp(13,Timestamp.from(v.updatedAt));p.executeUpdate();()}
  private val selectSql="SELECT * FROM wrongbook_items WHERE student_id=? AND question_id=?"
  private val updateSql="UPDATE wrongbook_items SET id=?,student_id=?,question_id=?,node_id=?,error_count=?,wrong_answers=?,last_wrong_at=?,reattempt_count=?,resolved=?,resolved_at=?,next_review_at=?,created_at=?,updated_at=? WHERE student_id=? AND question_id=?"
  def find(c:Connection,student:Long,key:Long):IO[Option[WrongBookItem]]=JdbcSupport.statement(c,selectSql){p=>p.setLong(1,student);p.setLong(2,key);JdbcSupport.rows(p)(read).headOption}
  def update(c:Connection,v:WrongBookItem):IO[Unit]=JdbcSupport.statement(c,updateSql){p=>p.setLong(1,v.id.value);p.setLong(2,v.studentId.value);p.setLong(3,v.questionId.value);p.setString(4,v.nodeId.map(_.value).orNull);p.setInt(5,v.errorCount);p.setString(6,v.wrongAnswers.asJson.noSpaces);p.setTimestamp(7,Timestamp.from(v.lastWrongAt));p.setInt(8,v.reattemptCount);p.setBoolean(9,v.resolved);v.resolvedAt.fold(p.setNull(10,Types.TIMESTAMP))(t=>p.setTimestamp(10,Timestamp.from(t)));v.nextReviewAt.fold(p.setNull(11,Types.TIMESTAMP))(t=>p.setTimestamp(11,Timestamp.from(t)));p.setTimestamp(12,Timestamp.from(v.createdAt));p.setTimestamp(13,Timestamp.from(v.updatedAt));p.setLong(14,v.studentId.value);p.setLong(15,v.questionId.value);p.executeUpdate();()}
  private def read(r:ResultSet):WrongBookItem=WrongBookItem(WrongBookItemId(r.getLong("id")),AccountId(r.getLong("student_id")),QuestionId(r.getLong("question_id")),Option(r.getString("node_id")).map(NodeId(_)),r.getInt("error_count"),decode[List[WrongAnswer]](r.getString("wrong_answers")).fold(throw _,identity),r.getTimestamp("last_wrong_at").toInstant,r.getInt("reattempt_count"),r.getBoolean("resolved"),Option(r.getTimestamp("resolved_at")).map(_.toInstant),Option(r.getTimestamp("next_review_at")).map(_.toInstant),r.getTimestamp("created_at").toInstant,r.getTimestamp("updated_at").toInstant)
