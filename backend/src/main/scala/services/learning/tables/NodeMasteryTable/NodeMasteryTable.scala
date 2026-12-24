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

/** NodeMastery 的 JDBC 映射；JSON 只在此层编解码，事务由业务 API 调用方管理。 */
object NodeMasteryTable:
  private val insertSql="INSERT INTO node_masteries(student_id,node_id,attempts,correct_count,mastery,recent_results,last_difficulty,status,confidence,first_at,last_at) VALUES (?,?,?,?,?,?,?,?,?,?,?)"
  def insert(c:Connection,v:NodeMastery):IO[Unit]=JdbcSupport.statement(c,insertSql){p=>p.setLong(1,v.studentId.value);p.setString(2,v.nodeId.value);p.setInt(3,v.attempts);p.setInt(4,v.correctCount);p.setDouble(5,v.mastery);p.setString(6,v.recentResults.asJson.noSpaces);p.setString(7,v.lastDifficulty.map(Difficulty.toString).orNull);p.setString(8,MasteryStatus.toString(v.status));p.setString(9,MasteryConfidence.toString(v.confidence));v.firstAt.fold(p.setNull(10,Types.TIMESTAMP))(t=>p.setTimestamp(10,Timestamp.from(t)));v.lastAt.fold(p.setNull(11,Types.TIMESTAMP))(t=>p.setTimestamp(11,Timestamp.from(t)));p.executeUpdate();()}
  private val selectSql="SELECT * FROM node_masteries WHERE student_id=? AND node_id=?"
  private val updateSql="UPDATE node_masteries SET student_id=?,node_id=?,attempts=?,correct_count=?,mastery=?,recent_results=?,last_difficulty=?,status=?,confidence=?,first_at=?,last_at=? WHERE student_id=? AND node_id=?"
  def find(c:Connection,student:Long,key:String):IO[Option[NodeMastery]]=JdbcSupport.statement(c,selectSql){p=>p.setLong(1,student);p.setString(2,key);JdbcSupport.rows(p)(read).headOption}
  def update(c:Connection,v:NodeMastery):IO[Unit]=JdbcSupport.statement(c,updateSql){p=>p.setLong(1,v.studentId.value);p.setString(2,v.nodeId.value);p.setInt(3,v.attempts);p.setInt(4,v.correctCount);p.setDouble(5,v.mastery);p.setString(6,v.recentResults.asJson.noSpaces);p.setString(7,v.lastDifficulty.map(Difficulty.toString).orNull);p.setString(8,MasteryStatus.toString(v.status));p.setString(9,MasteryConfidence.toString(v.confidence));v.firstAt.fold(p.setNull(10,Types.TIMESTAMP))(t=>p.setTimestamp(10,Timestamp.from(t)));v.lastAt.fold(p.setNull(11,Types.TIMESTAMP))(t=>p.setTimestamp(11,Timestamp.from(t)));p.setLong(12,v.studentId.value);p.setString(13,v.nodeId.value);p.executeUpdate();()}
  private def read(r:ResultSet):NodeMastery=NodeMastery(AccountId(r.getLong("student_id")),NodeId(r.getString("node_id")),r.getInt("attempts"),r.getInt("correct_count"),r.getDouble("mastery"),decode[List[RecentAnswerResult]](r.getString("recent_results")).fold(throw _,identity),Option(r.getString("last_difficulty")).map(s=>Difficulty.fromString(s).fold(e=>throw new IllegalStateException(e),identity)),MasteryStatus.fromString(r.getString("status")).fold(e=>throw new IllegalStateException(e),identity),MasteryConfidence.fromString(r.getString("confidence")).fold(e=>throw new IllegalStateException(e),identity),Option(r.getTimestamp("first_at")).map(_.toInstant),Option(r.getTimestamp("last_at")).map(_.toInstant))
