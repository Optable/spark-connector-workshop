package co.optable.positional.datasource.impl

import co.optable.positional.datasource.common.PositionalFileHelper.Metadata
import org.apache.spark.sql.connector.catalog.{SupportsRead, SupportsWrite, Table, TableCapability}
import org.apache.spark.sql.connector.read.ScanBuilder
import org.apache.spark.sql.connector.write.{LogicalWriteInfo, WriteBuilder}
import org.apache.spark.sql.types.StructType
import org.apache.spark.sql.util.CaseInsensitiveStringMap

import java.util
import scala.jdk.CollectionConverters.SetHasAsJava

class PositionalTable(override val name: String, override val schema: StructType, metadata: Metadata, path: String) extends Table with SupportsRead with SupportsWrite {
  override def capabilities(): util.Set[TableCapability] = {
    Set(TableCapability.BATCH_READ, TableCapability.BATCH_WRITE).asJava
  }

  override def newScanBuilder(options: CaseInsensitiveStringMap): ScanBuilder = new PositionalTableScanBuilder(metadata)
  override def newWriteBuilder(info: LogicalWriteInfo): WriteBuilder = new PositionalTableWriteBuilder(metadata.fields, path, metadata.recordLength)
}
