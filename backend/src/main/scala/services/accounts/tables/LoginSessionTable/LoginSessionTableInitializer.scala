package services.accounts.tables
import cats.effect.IO
import java.sql.Connection
import services.system.database.JdbcSupport
object LoginSessionTableInitializer:
  private val createSql = "CREATE TABLE IF NOT EXISTS login_sessions (token_hash VARCHAR(64) PRIMARY KEY, account_id INTEGER NOT NULL REFERENCES accounts(id), expires_at TIMESTAMP NOT NULL)"
  def initialize(c: Connection): IO[Unit] = JdbcSupport.statement(c,createSql)(p=>{p.execute();()})

