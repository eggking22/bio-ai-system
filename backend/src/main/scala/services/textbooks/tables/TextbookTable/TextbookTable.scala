package services.textbooks.tables
import cats.effect.IO
import cats.syntax.all.*
import java.sql.Connection
import io.circe.syntax.*
import io.circe.parser.decode
import services.system.database.JdbcSupport
import services.textbooks.objects.textbook.*
/** 教材持久化边界。JSON 只存在于映射层；外键与顺序另列存储。 */
object TextbookTable:
  private val schemas=List(
    "CREATE TABLE IF NOT EXISTS textbooks (id VARCHAR(200) PRIMARY KEY, payload TEXT NOT NULL)",
    "CREATE TABLE IF NOT EXISTS textbook_structure_nodes (book_id VARCHAR(200) NOT NULL, id VARCHAR(200) NOT NULL, parent_id VARCHAR(200), position INTEGER NOT NULL, payload TEXT NOT NULL, PRIMARY KEY(book_id,id), FOREIGN KEY(book_id) REFERENCES textbooks(id), FOREIGN KEY(book_id,parent_id) REFERENCES textbook_structure_nodes(book_id,id))",
    "CREATE TABLE IF NOT EXISTS textbook_chunks (book_id VARCHAR(200) NOT NULL, id VARCHAR(200) NOT NULL, position INTEGER NOT NULL, payload TEXT NOT NULL, PRIMARY KEY(book_id,id), UNIQUE(book_id,position), FOREIGN KEY(book_id) REFERENCES textbooks(id))",
    "CREATE TABLE IF NOT EXISTS textbook_chunk_paragraphs (book_id VARCHAR(200) NOT NULL, chunk_id VARCHAR(200) NOT NULL, paragraph_id VARCHAR(200) NOT NULL, position INTEGER NOT NULL, PRIMARY KEY(book_id,chunk_id,position), FOREIGN KEY(book_id,chunk_id) REFERENCES textbook_chunks(book_id,id), FOREIGN KEY(book_id,paragraph_id) REFERENCES textbook_structure_nodes(book_id,id))")
  private val listSql="SELECT payload FROM textbooks ORDER BY id"
  private val nodesSql="SELECT payload FROM textbook_structure_nodes WHERE book_id=? ORDER BY position,id"
  private val chunksSql="SELECT payload FROM textbook_chunks WHERE book_id=? ORDER BY position"
  private val bookInsert="INSERT INTO textbooks(id,payload) VALUES (?,?)"
  private val nodeInsert="INSERT INTO textbook_structure_nodes(book_id,id,parent_id,position,payload) VALUES (?,?,?,?,?)"
  private val chunkInsert="INSERT INTO textbook_chunks(book_id,id,position,payload) VALUES (?,?,?,?)"
  private val linkInsert="INSERT INTO textbook_chunk_paragraphs(book_id,chunk_id,paragraph_id,position) VALUES (?,?,?,?)"
  def initialize(c: Connection): IO[Unit]=schemas.traverse_(sql=>JdbcSupport.statement(c,sql)(_.execute()).void) *> ChunkNodeTable.initialize(c)
  def list(c: Connection): IO[List[Textbook]]=JdbcSupport.statement(c,listSql)(p=>JdbcSupport.rows(p)(r=>decode[Textbook](r.getString(1)).fold(throw _,identity)))
  def load(c: Connection,id: TextbookId): IO[TextbookData]=for
    books <- list(c)
    book <- IO.fromOption(books.find(_.id==id))(new IllegalArgumentException("教材不存在"))
    nodes <- JdbcSupport.statement(c,nodesSql){p=>p.setString(1,id.value);JdbcSupport.rows(p)(r=>decode[TextbookStructureNode](r.getString(1)).fold(throw _,identity))}
    links <- ChunkNodeTable.list(c)
    chunks <- JdbcSupport.statement(c,chunksSql){p=>p.setString(1,id.value);JdbcSupport.rows(p)(r=>decode[TextbookChunk](r.getString(1)).fold(throw _,identity))}
  yield TextbookData(book,nodes,chunks.map(ch=>ch.copy(nodeIds=links.filter(x=>x.textbookId==id && x.chunkId==ch.id).map(_.nodeId))))
  def insert(c: Connection,data: TextbookData): IO[Unit]=
    JdbcSupport.statement(c,bookInsert){p=>p.setString(1,data.book.id.value);p.setString(2,data.book.asJson.noSpaces);p.executeUpdate()}.void *>
    data.nodes.traverse_(n=>JdbcSupport.statement(c,nodeInsert){p=>
      p.setString(1,n.textbookId.value);p.setString(2,n.id.value);p.setString(3,n.parentId.map(_.value).orNull);p.setInt(4,n.siblingIndex);p.setString(5,n.asJson.noSpaces);p.executeUpdate()
    }.void) *> data.chunks.traverse_(n=>JdbcSupport.statement(c,chunkInsert){p=>
      p.setString(1,n.textbookId.value);p.setString(2,n.id.value);p.setInt(3,n.chunkIndex);p.setString(4,n.asJson.noSpaces);p.executeUpdate()
    }.void *> n.paragraphIds.zipWithIndex.traverse_((id,i)=>JdbcSupport.statement(c,linkInsert){p=>
      p.setString(1,n.textbookId.value);p.setString(2,n.id.value);p.setString(3,id.value);p.setInt(4,i);p.executeUpdate()
    }.void))
