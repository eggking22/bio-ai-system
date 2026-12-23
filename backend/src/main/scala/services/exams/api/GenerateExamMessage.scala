// 消息结构已定义；业务执行将在对象审核后实现。
// 只选择 approved；题量不足返回领域错误；主表与题目关联同事务。
package services.exams.api

import services.exams.objects.Exam
import services.exams.objects.ExamSpec

import cats.effect.IO
import java.sql.Connection
import services.system.api.APIMessage

final case class GenerateExamMessage(name: String, spec: ExamSpec) extends APIMessage[Exam]:
  override def plan(connection: Connection): IO[Exam] =
    IO.raiseError(new UnsupportedOperationException("GenerateExamMessage 的业务逻辑尚未实现"))
