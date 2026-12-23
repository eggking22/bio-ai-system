// 消息结构已定义；业务执行将在对象审核后实现。
// 校验后保存为 pending；题目与节点关联写入须同事务。
package services.questions.api

import services.questions.objects.question.Question
import services.questions.objects.question.QuestionContent
import services.questions.objects.question.QuestionProvenance
import services.questions.objects.partition.PartitionId
import services.knowledge.objects.NodeId

import cats.effect.IO
import java.sql.Connection
import services.system.api.APIMessage

/** 新建题目时提交内容、分区和直接挂载节点。
  * nodeIds 只包含明确选定的节点，不展开祖先或后代。
  * 后续写库实现须验证 ID 存在、去重，并在同一事务内保存题目与两类关联。
  */
final case class SaveQuestionMessage(
  content: QuestionContent,
  provenance: QuestionProvenance,
  /** 手动选定的分区；默认未分区，一题可以进入多个分区。 */
  partitionIds: List[PartitionId] = List.empty,
  /** 直接挂载的知识节点；默认未挂载，一题可以挂载多个节点。 */
  nodeIds: List[NodeId] = List.empty
) extends APIMessage[Question]:
  override def plan(connection: Connection): IO[Question] =
    IO.raiseError(new UnsupportedOperationException("SaveQuestionMessage 的业务逻辑尚未实现"))
