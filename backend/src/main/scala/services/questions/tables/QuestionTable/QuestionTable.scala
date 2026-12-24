package services.questions.tables
import cats.effect.IO
import java.sql.{Connection, ResultSet, Timestamp, Types}
import io.circe.syntax.*
import io.circe.parser.decode
import services.questions.objects.question.*
import services.questions.objects.classification.*
import services.questions.objects.partition.*
import services.textbooks.objects.textbook.ChunkId
import services.system.database.JdbcSupport

/** 题目字段映射；业务对象不包含数据库 JSON 字符串。 */
object QuestionTable:
  private val correctLegacySql = "UPDATE questions SET statement=? WHERE id=? AND statement=? AND review_status='pending' AND updated_at IS NULL"
  def correctLegacyStatement(c: Connection, correction: LegacyStatementCorrection): IO[Unit] =
    JdbcSupport.statement(c,correctLegacySql) { p =>
      p.setString(1,correction.after); p.setLong(2,correction.questionId.value); p.setString(3,correction.before)
      p.executeUpdate(); ()
    }
  private val insertSql = """INSERT INTO questions
    (id,statement,answer,explanation,difficulty,cognitive_level,source,source_file,exam_name,exam_year,
    textbook_chunk_ids,quality,review_status,created_at,updated_at) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"""
  def insert(c: Connection, q: Question): IO[Unit] =
    JdbcSupport.statement(c,insertSql) { p =>
      p.setLong(1,q.id.value); p.setString(2,q.content.body.statement); p.setBoolean(3,q.content.body.answer)
      p.setString(4,q.content.explanation.orNull); p.setString(5,Difficulty.toString(q.content.difficulty))
      p.setString(6,CognitiveLevel.toString(q.content.cognitiveLevel)); p.setString(7,QuestionSource.toString(q.provenance.source))
      p.setString(8,q.provenance.sourceFile.orNull); p.setString(9,q.provenance.examName.orNull)
      q.provenance.year.fold(p.setNull(10,Types.INTEGER))(p.setInt(10,_))
      p.setString(11,q.provenance.textbookChunkIds.asJson.noSpaces); p.setString(12,"medium")
      p.setString(13,ReviewStatus.toString(q.reviewStatus)); p.setTimestamp(14,Timestamp.from(q.createdAt))
      q.updatedAt.fold(p.setNull(15,Types.TIMESTAMP))(t=>p.setTimestamp(15,Timestamp.from(t)))
      p.executeUpdate(); ()
    }
  private val listSql = "SELECT * FROM questions ORDER BY id"
  def list(c: Connection): IO[List[Question]] =
    JdbcSupport.statement(c,listSql)(p=>JdbcSupport.rows(p)(read))
  private val existsSql = "SELECT id FROM questions WHERE id=?"
  def exists(c: Connection,id: QuestionId): IO[Boolean] =
    JdbcSupport.statement(c,existsSql) { p =>
      p.setLong(1,id.value); JdbcSupport.rows(p)(_.getLong(1)).nonEmpty
    }
  private def read(r: ResultSet): Question =
    def enumValue[A](v: Either[String,A]): A = v.fold(s=>throw new IllegalStateException(s),identity)
    val year = r.getInt("exam_year")
    val optionalYear = if r.wasNull() then None else Some(year)
    Question(QuestionId(r.getLong("id")),
      QuestionContent(QuestionBody(r.getString("statement"),r.getBoolean("answer")),Option(r.getString("explanation")),
        enumValue(Difficulty.fromString(r.getString("difficulty"))),enumValue(CognitiveLevel.fromString(r.getString("cognitive_level")))),
      QuestionProvenance(enumValue(QuestionSource.fromString(r.getString("source"))),Option(r.getString("source_file")),
        Option(r.getString("exam_name")),optionalYear,decode[List[ChunkId]](r.getString("textbook_chunk_ids")).fold(throw _,identity)),
      enumValue(ReviewStatus.fromString(r.getString("review_status"))),
      r.getTimestamp("created_at").toInstant,Option(r.getTimestamp("updated_at")).map(_.toInstant))


  private val reviewSql="UPDATE questions SET review_status=?,updated_at=? WHERE id=?"
  def setReviewStatus(c:Connection,id:QuestionId,status:ReviewStatus,at:java.time.Instant):IO[Unit]=JdbcSupport.statement(c,reviewSql){p=>p.setString(1,ReviewStatus.toString(status));p.setTimestamp(2,Timestamp.from(at));p.setLong(3,id.value);p.executeUpdate();()}
  private val lockSql="UPDATE questions SET review_status=review_status WHERE id=?"
  def lock(c:Connection,id:QuestionId):IO[Unit]=JdbcSupport.statement(c,lockSql){p=>p.setLong(1,id.value);p.executeUpdate();()}
