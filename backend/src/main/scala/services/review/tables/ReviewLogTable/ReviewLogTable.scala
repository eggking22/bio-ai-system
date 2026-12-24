package services.review.tables
import cats.effect.IO
import java.sql.{Connection,Timestamp}
import io.circe.syntax.*
import services.review.objects.*
import services.system.database.JdbcSupport
/** 审核状态与前后快照日志由调用方统一事务提交。 */
object ReviewLogTable:
  private val insertSql="INSERT INTO review_logs(id,question_id,reviewer,action,before_snapshot,after_snapshot,reason,created_at) VALUES (?,?,?,?,?,?,?,?)"
  def insert(c:Connection,v:ReviewLog):IO[Unit]=JdbcSupport.statement(c,insertSql){p=>p.setLong(1,v.id.value);p.setLong(2,v.questionId.value);p.setString(3,v.reviewer.asJson.noSpaces);p.setString(4,ReviewAction.toString(v.action));p.setString(5,v.before.asJson.noSpaces);p.setString(6,v.after.asJson.noSpaces);p.setString(7,v.reason.orNull);p.setTimestamp(8,Timestamp.from(v.createdAt));p.executeUpdate();()}
