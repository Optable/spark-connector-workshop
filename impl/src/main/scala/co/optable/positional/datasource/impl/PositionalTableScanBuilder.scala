package co.optable.positional.datasource.impl

import co.optable.positional.datasource.common.PositionalFileHelper.Metadata
import org.apache.spark.sql.connector.read.Scan.ColumnarSupportMode
import org.apache.spark.sql.connector.read.{Batch, Scan, ScanBuilder}
import org.apache.spark.sql.types.StructType

class PositionalTableScanBuilder(metadata: Metadata) extends ScanBuilder {
  override def build(): Scan = new Scan {
    override def readSchema(): StructType = metadata.schema
    override def columnarSupportMode(): Scan.ColumnarSupportMode = ColumnarSupportMode.UNSUPPORTED
    override def toBatch: Batch = PositionalTableBatch(metadata)
  }
}
