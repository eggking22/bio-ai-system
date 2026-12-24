package services.accounts.tables
import cats.effect.IO
import java.sql.{Connection,Timestamp}
import services.accounts.objects.Student
import services.system.database.JdbcSupport
object StudentTable:
  private val insertSql="INSERT INTO students(id,nickname,created_at) SELECT ?,?,? WHERE NOT EXISTS (SELECT 1 FROM students WHERE id=?)"
  def insert(c:Connection,s:Student):IO[Unit]=JdbcSupport.statement(c,insertSql){p=>p.setLong(1,s.id.value);p.setString(2,s.nickname);p.setTimestamp(3,Timestamp.from(s.createdAt));p.setLong(4,s.id.value);p.executeUpdate();()}
