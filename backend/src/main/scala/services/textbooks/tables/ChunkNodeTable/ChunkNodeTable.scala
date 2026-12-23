package services.textbooks.tables
import cats.effect.IO
import cats.syntax.all.*
import java.sql.Connection
import services.system.database.JdbcSupport
import services.textbooks.objects.textbook.*
import services.knowledge.objects.NodeId
/** 片段与知识图谱节点的关联，以标准外键约束多对多关系。 */
object ChunkNodeTable:
  private val schema="CREATE TABLE IF NOT EXISTS textbook_chunk_nodes (book_id VARCHAR(200) NOT NULL, chunk_id VARCHAR(200) NOT NULL, node_id VARCHAR(200) NOT NULL, PRIMARY KEY(book_id,chunk_id,node_id), FOREIGN KEY(book_id,chunk_id) REFERENCES textbook_chunks(book_id,id), FOREIGN KEY(node_id) REFERENCES nodes(id))"
  private val seedSchema="CREATE TABLE IF NOT EXISTS textbook_chunk_node_seeds (seed_id VARCHAR(200) PRIMARY KEY)"
  private val seedSelect="SELECT seed_id FROM textbook_chunk_node_seeds WHERE seed_id=?"
  private val seedInsert="INSERT INTO textbook_chunk_node_seeds(seed_id) VALUES (?)"
  private val selectSql="SELECT book_id,chunk_id,node_id FROM textbook_chunk_nodes ORDER BY book_id,chunk_id,node_id"
  private val deleteSql="DELETE FROM textbook_chunk_nodes WHERE book_id=? AND chunk_id=?"
  private val insertSql="INSERT INTO textbook_chunk_nodes(book_id,chunk_id,node_id) VALUES (?,?,?)"
  def initialize(c:Connection):IO[Unit]=JdbcSupport.statement(c,schema)(_.execute()).void *> JdbcSupport.statement(c,seedSchema)(_.execute()).void
  def list(c:Connection):IO[List[ChunkNode]]=JdbcSupport.statement(c,selectSql)(p=>JdbcSupport.rows(p)(r=>ChunkNode(TextbookId(r.getString(1)),ChunkId(r.getString(2)),NodeId(r.getString(3)))))
  def insert(c:Connection,link:ChunkNode):IO[Unit]=JdbcSupport.statement(c,insertSql){p=>p.setString(1,link.textbookId.value);p.setString(2,link.chunkId.value);p.setString(3,link.nodeId.value);p.executeUpdate();() }
  /** 事务由调用方管理，删除与新增共同提交或回滚。 */
  def replace(c:Connection,book:TextbookId,chunks:List[ChunkId],nodes:List[NodeId]):IO[Unit]=chunks.traverse_(id=>
    JdbcSupport.statement(c,deleteSql){p=>p.setString(1,book.value);p.setString(2,id.value);p.executeUpdate();()} *>
      nodes.traverse_(node=>insert(c,ChunkNode(book,id,node))))
  /** 种子标记与关联写入在同一事务内完成，重启不恢复用户已取消的关联。 */
  def seedApplied(c:Connection,id:String):IO[Boolean]=JdbcSupport.statement(c,seedSelect){p=>p.setString(1,id);JdbcSupport.rows(p)(_.getString(1)).nonEmpty}
  def markSeedApplied(c:Connection,id:String):IO[Unit]=JdbcSupport.statement(c,seedInsert){p=>p.setString(1,id);p.executeUpdate();()}
