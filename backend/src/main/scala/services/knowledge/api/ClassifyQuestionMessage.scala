// 消息结构已定义；业务执行将在对象审核后实现。
// 读取题目及节点，调用生成服务内部分类消息，校验节点存在后保存关联。
package services.knowledge.api

import services.knowledge.objects.QuestionNode
import services.questions.objects.question.QuestionId

import cats.effect.IO
import java.sql.Connection
import services.system.api.APIMessage

final case class ClassifyQuestionMessage(questionId: QuestionId) extends APIMessage[List[QuestionNode]]:
  override def plan(connection: Connection): IO[List[QuestionNode]] =
    IO.raiseError(new UnsupportedOperationException("ClassifyQuestionMessage 的业务逻辑尚未实现"))
