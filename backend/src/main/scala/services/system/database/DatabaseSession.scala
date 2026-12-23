package services.system.database

import cats.effect.{IO, Resource}
import com.zaxxer.hikari.{HikariConfig, HikariDataSource}
import java.sql.Connection
import java.nio.file.{Files, Path}

/** 一次业务操作借用一个连接，成功提交，失败或取消时回滚。连接归还池，应用退出关闭池。 */
final class DatabaseSession private (pool: HikariDataSource):
  /** 自动提交读取；供包含事务外计算的只读 API 使用。 */
  def read[A](operation: Connection => IO[A]): IO[A] =
    Resource.make(IO.blocking(pool.getConnection))(c=>IO.blocking(c.close())).use(operation)

  def transaction[A](operation: Connection => IO[A]): IO[A] =
    Resource.make(IO.blocking(pool.getConnection))(c => IO.blocking(c.close())).use { c =>
      IO.blocking(c.setAutoCommit(false)) *>
        operation(c).flatTap(_ => IO.blocking(c.commit()))
          .guaranteeCase {
            case cats.effect.kernel.Outcome.Succeeded(_) => IO.unit
            case _ => IO.blocking(c.rollback())
          }
    }

object DatabaseSession:
  def resource(config: DatabaseConfig): Resource[IO, DatabaseSession] =
    Resource.make(IO.blocking {
      val sqlite = config.jdbcUrl.startsWith("jdbc:sqlite:")
      if sqlite && !config.jdbcUrl.endsWith(":memory:") then
        val path = Path.of(config.jdbcUrl.stripPrefix("jdbc:sqlite:")).toAbsolutePath
        Files.createDirectories(path.getParent)
      val hc = new HikariConfig()
      hc.setJdbcUrl(config.jdbcUrl)
      hc.setUsername(config.username)
      hc.setPassword(config.password)
      hc.setDriverClassName(config.driver)
      hc.setMaximumPoolSize(if sqlite then 1 else config.maximumPoolSize)
      hc.setAutoCommit(true)
      hc.setConnectionTimeout(5000)
      hc.setValidationTimeout(2000)
      // SQLite 方言只封装在此；驱动属性应用于池中的每个新连接。
      if sqlite then
        hc.addDataSourceProperty("foreign_keys", "true")
        hc.addDataSourceProperty("journal_mode", "WAL")
        hc.addDataSourceProperty("busy_timeout", config.busyTimeoutMs.toString)
      new HikariDataSource(hc)
    })(pool => IO.blocking(pool.close())).map(new DatabaseSession(_))

