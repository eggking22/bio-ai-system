package services.system.database
import cats.effect.IO
import java.sql.Connection
import services.knowledge.tables.*
import services.questions.tables.*
import services.review.tables.ReviewLogTableInitializer
import services.exams.tables.{ExamTableInitializer, ExamQuestionTableInitializer}
import services.accounts.tables.StudentTableInitializer
import services.learning.tables.*

/** 按外键依赖顺序初始化；每个数据库各用一个事务，不承诺跨库原子性。 */
object DatabaseInitializer:
  def questionBank(c: Connection): IO[Unit] =
    NodeTableInitializer.initialize(c) *> NodeRelationTableInitializer.initialize(c) *>
      QuestionTableInitializer.initialize(c) *> QuestionNodeTableInitializer.initialize(c) *>
      PartitionTableInitializer.initialize(c) *> QuestionPartitionTableInitializer.initialize(c) *>
      ReviewLogTableInitializer.initialize(c) *> ExamTableInitializer.initialize(c) *>
      ExamQuestionTableInitializer.initialize(c)
  def studentLearning(c: Connection): IO[Unit] =
    StudentTableInitializer.initialize(c) *> AnswerRecordTableInitializer.initialize(c) *>
      NodeMasteryTableInitializer.initialize(c) *> DiagnosticSessionTableInitializer.initialize(c) *>
      WrongBookItemTableInitializer.initialize(c)

