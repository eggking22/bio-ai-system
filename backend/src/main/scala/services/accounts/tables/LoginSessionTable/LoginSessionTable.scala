package services.accounts.tables
import cats.effect.IO
import java.sql.{Connection,Timestamp}
import java.time.Instant
import services.system.database.JdbcSupport
import services.accounts.objects.AccountRole
import services.accounts.objects.apiTypes.LoginProfile
object LoginSessionTable:
  private val insertSql = "INSERT INTO login_sessions(token_hash,account_id,expires_at) VALUES (?,?,?)"
  def insert(c: Connection,hash: String,id: Long,expires: Instant): IO[Unit] =
    JdbcSupport.statement(c,insertSql){p=>p.setString(1,hash);p.setLong(2,id);p.setTimestamp(3,Timestamp.from(expires));p.executeUpdate();()}
  private val findSql = "SELECT a.id,a.username,a.role FROM accounts a JOIN login_sessions s ON a.id=s.account_id WHERE s.token_hash=? AND s.expires_at>?"
  def find(c: Connection,hash: String): IO[Option[LoginProfile]] =
    JdbcSupport.statement(c,findSql){p=>
      p.setString(1,hash);p.setTimestamp(2,Timestamp.from(Instant.now()))
      JdbcSupport.rows(p)(r=>LoginProfile(r.getLong(1),r.getString(2),AccountRole.fromString(r.getString(3)).fold(s=>throw new IllegalStateException(s),identity))).headOption
    }
  private val deleteSql = "DELETE FROM login_sessions WHERE token_hash=?"
  def delete(c: Connection,hash: String): IO[Unit] =
    JdbcSupport.statement(c,deleteSql){p=>p.setString(1,hash);p.executeUpdate();()}

