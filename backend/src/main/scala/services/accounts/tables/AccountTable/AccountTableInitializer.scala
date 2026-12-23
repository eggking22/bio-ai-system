package services.accounts.tables
import cats.effect.IO
import java.sql.Connection
import services.system.database.JdbcSupport
object AccountTableInitializer:
  private val createSql = """CREATE TABLE IF NOT EXISTS accounts (
    id INTEGER PRIMARY KEY, username VARCHAR(100) NOT NULL UNIQUE,
    role VARCHAR(20) NOT NULL CHECK(role IN ('student','teacher')), password_hash TEXT NOT NULL)"""
  def initialize(c: Connection): IO[Unit] = JdbcSupport.statement(c,createSql)(p=>{p.execute();()})

