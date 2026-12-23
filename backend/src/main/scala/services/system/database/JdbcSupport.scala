package services.system.database

import cats.effect.IO
import java.sql.{Connection, PreparedStatement, ResultSet}

/** 仅供 Table 层复用的 JDBC 资源管理；不向 API 暴露 SQL 执行入口。 */
object JdbcSupport:
  private[services] def statement[A](c: Connection, sql: String)(use: PreparedStatement => A): IO[A] =
    IO.blocking {
      val p = c.prepareStatement(sql)
      try use(p) finally p.close()
    }
  private[services] def rows[A](p: PreparedStatement)(map: ResultSet => A): List[A] =
    val result = p.executeQuery()
    try
      val builder = List.newBuilder[A]
      while result.next() do builder += map(result)
      builder.result()
    finally result.close()

