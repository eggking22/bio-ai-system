package services.textbooks.api
import cats.effect.IO
import cats.syntax.all.*
import java.nio.file.Path
import services.system.database.DatabaseSession
import services.textbooks.tables.TextbookTable
import services.textbooks.utils.TextbookAssets
/** 启动时仅在教材表为空时导入；文件解析不占用数据库事务。 */
object InitializeTextbooksMessage:
  def initialize(root: Path, bank: DatabaseSession): IO[Unit] =
    bank.transaction(c=>TextbookTable.initialize(c) *> TextbookTable.list(c)).flatMap { books =>
      if books.nonEmpty then IO.unit
      else TextbookAssets.load(root).flatMap(data=>bank.transaction(c=>data.traverse_(TextbookTable.insert(c,_))))
    } *> services.textbooks.utils.StaticChunkNodes.load.flatMap(links=>bank.transaction(c=>ImportStaticChunkNodesMessage("textbook-chunk-nodes-v1",links).plan(c))).void
