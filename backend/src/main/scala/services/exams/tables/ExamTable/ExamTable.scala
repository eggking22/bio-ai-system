package services.exams.tables
import cats.effect.IO
import cats.syntax.all.*
import java.sql.{Connection,ResultSet,Timestamp}
import io.circe.syntax.*
import io.circe.parser.decode
import services.exams.objects.*
import services.system.database.JdbcSupport
/** 生命周期独立附表兼容旧 exams 结构；旧无归属试卷不会被学生看到。 */
object ExamTable:
  private val schema="CREATE TABLE IF NOT EXISTS exam_lifecycle (exam_id INTEGER PRIMARY KEY REFERENCES exams(id), owner_id INTEGER NOT NULL REFERENCES accounts(id), status VARCHAR(20) NOT NULL, publication TEXT)"
  private val assignSchema="CREATE TABLE IF NOT EXISTS exam_students (exam_id INTEGER NOT NULL REFERENCES exams(id), student_id INTEGER NOT NULL REFERENCES accounts(id), PRIMARY KEY(exam_id,student_id))"
  private val insertSql="INSERT INTO exams(id,name,description,spec,created_at) VALUES (?,?,?,?,?)"
  private val lifeInsert="INSERT INTO exam_lifecycle(exam_id,owner_id,status,publication) VALUES (?,?,?,?)"
  private val listSql="SELECT e.*,l.owner_id,l.status,l.publication FROM exams e JOIN exam_lifecycle l ON e.id=l.exam_id ORDER BY e.created_at DESC"
  private val updateSql="UPDATE exam_lifecycle SET status=?,publication=? WHERE exam_id=?"
  private val assignSql="INSERT INTO exam_students(exam_id,student_id) VALUES (?,?)"
  private val recipientsSql="SELECT student_id FROM exam_students WHERE exam_id=?"
  private val lockSql="UPDATE exam_lifecycle SET status=status WHERE exam_id=?"
  def initialize(c:Connection):IO[Unit]=List(schema,assignSchema).traverse_(s=>JdbcSupport.statement(c,s)(_.execute()).void)
  def insert(c:Connection,e:Exam):IO[Unit]=JdbcSupport.statement(c,insertSql){p=>p.setLong(1,e.id.value);p.setString(2,e.name);p.setString(3,e.description.orNull);p.setString(4,e.spec.map(_.asJson.noSpaces).orNull);p.setTimestamp(5,Timestamp.from(e.createdAt));p.executeUpdate();()} *>
    JdbcSupport.statement(c,lifeInsert){p=>p.setLong(1,e.id.value);p.setLong(2,e.ownerId);p.setString(3,e.status.asJson.asString.get);p.setString(4,e.publication.map(_.asJson.noSpaces).orNull);p.executeUpdate();()}
  def list(c:Connection):IO[List[Exam]]=JdbcSupport.statement(c,listSql)(p=>JdbcSupport.rows(p)(read))
  def find(c:Connection,id:Long):IO[Exam]=list(c).flatMap(xs=>IO.fromOption(xs.find(_.id.value==id))(new IllegalArgumentException("试卷不存在或不可访问")))
  /** 发布、撤回与提交都先锁定同一试卷，防止状态检查后被并发撤回。 */
  def lock(c:Connection,id:Long):IO[Unit]=JdbcSupport.statement(c,lockSql){p=>p.setLong(1,id);p.executeUpdate();()}
  def update(c:Connection,e:Exam):IO[Unit]=JdbcSupport.statement(c,updateSql){p=>p.setString(1,e.status.asJson.asString.get);p.setString(2,e.publication.map(_.asJson.noSpaces).orNull);p.setLong(3,e.id.value);p.executeUpdate();()}
  def assign(c:Connection,id:Long,student:Long):IO[Unit]=JdbcSupport.statement(c,assignSql){p=>p.setLong(1,id);p.setLong(2,student);p.executeUpdate();()}
  def recipients(c:Connection,id:Long):IO[List[Long]]=JdbcSupport.statement(c,recipientsSql){p=>p.setLong(1,id);JdbcSupport.rows(p)(_.getLong(1))}
  private def read(r:ResultSet):Exam=Exam(ExamId(r.getLong("id")),r.getString("name"),Option(r.getString("description")),Option(r.getString("spec")).map(s=>decode[ExamSpec](s).fold(throw _,identity)),r.getTimestamp("created_at").toInstant,r.getLong("owner_id"),decode[ExamStatus]("\""+r.getString("status")+"\"").fold(throw _,identity),Option(r.getString("publication")).map(s=>decode[ExamPublication](s).fold(throw _,identity)))
