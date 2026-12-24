package services.exams.api
import cats.effect.IO
import java.sql.Connection
import services.system.api.NoRequestMessage
import services.system.database.DatabaseInitializer
import services.exams.tables.*
/** 新试卷的学习记录与试卷同库，避免跨两个 SQLite 文件伪装成原子事务。 */
final case class InitializeExamsMessage() extends NoRequestMessage[Unit]:
  def plan(c:Connection):IO[Unit]=ExamTable.initialize(c) *> ExamQuestionTable.initialize(c) *> ExamAttemptTable.initialize(c) *> DatabaseInitializer.studentLearning(c)
