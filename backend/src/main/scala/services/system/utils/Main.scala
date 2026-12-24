package services.system.utils
import cats.effect.{IO, IOApp}
import cats.syntax.all.*
import services.system.database.*
import services.knowledge.tables.{NodeTableInitializer,NodeRelationTableInitializer}

/** 本地开发入口：8000 同源提供页面和消息 API。 */
object Main extends IOApp.Simple:
  def run: IO[Unit] =
    SeedData.load.flatMap { seeds =>
      (DatabaseSession.resource(DatabaseConfig.fromEnvironment("QUESTION_BANK","question-bank.db")),
        DatabaseSession.resource(DatabaseConfig.fromEnvironment("STUDENT_LEARNING","student-learning.db"))).tupled.use { (bank,learning) =>
      val initialize = bank.transaction(c => DatabaseInitializer.questionBank(c) *>
        services.accounts.api.InitializeAccountsMessage().plan(c) *>
        NodeTableInitializer.initialize(c,seeds.nodes) *> NodeRelationTableInitializer.initialize(c,seeds.links) *>
        services.questions.api.ImportLegacyQuestionsMessage(seeds.questions,seeds.assignments,seeds.corrections).plan(c)) *>
        learning.transaction(DatabaseInitializer.studentLearning)
      initialize *> bank.transaction(c=>services.exams.api.InitializeExamsMessage().plan(c)) *> services.textbooks.api.InitializeTextbooksMessage.initialize(ServerConfiguration.load.projectRoot,bank) *>
        HttpApiServer.serve(ServerConfiguration.load,bank,learning)
  
      }
    }
