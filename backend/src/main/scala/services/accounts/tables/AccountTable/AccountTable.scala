package services.accounts.tables
import cats.effect.IO
import java.sql.Connection
import services.system.database.JdbcSupport
import services.accounts.objects.AccountRole
import services.accounts.objects.apiTypes.LoginProfile
object AccountTable:
  private val seedSql = "INSERT INTO accounts SELECT ?,?,?,? WHERE NOT EXISTS (SELECT 1 FROM accounts WHERE username=?)"
  def seed(c: Connection, id: Long,username: String,role: AccountRole,hash: String): IO[Unit] =
    JdbcSupport.statement(c,seedSql){p=>
      p.setLong(1,id);p.setString(2,username);p.setString(3,AccountRole.toString(role));p.setString(4,hash);p.setString(5,username);p.executeUpdate();()
    }
  private val findSql = "SELECT id,username,role,password_hash FROM accounts WHERE username=?"
  def find(c: Connection,username: String): IO[Option[(LoginProfile,String)]] =
    JdbcSupport.statement(c,findSql){p=>
      p.setString(1,username)
      JdbcSupport.rows(p)(r=>(LoginProfile(r.getLong(1),r.getString(2),AccountRole.fromString(r.getString(3)).fold(s=>throw new IllegalStateException(s),identity)),r.getString(4))).headOption
    }


  private val listProfilesSql="SELECT id,username,role FROM accounts ORDER BY username"
  def profiles(c:Connection):IO[List[LoginProfile]]=JdbcSupport.statement(c,listProfilesSql)(p=>JdbcSupport.rows(p)(r=>LoginProfile(r.getLong(1),r.getString(2),AccountRole.fromString(r.getString(3)).fold(s=>throw new IllegalStateException(s),identity))))
  private val lockSql="UPDATE accounts SET username=username WHERE id=?"
  /** 同一学生跨试卷提交时先锁定稳定存在的账户行，串行更新学习状态。 */
  def lock(c:Connection,id:Long):IO[Unit]=JdbcSupport.statement(c,lockSql){p=>p.setLong(1,id);p.executeUpdate();()}
