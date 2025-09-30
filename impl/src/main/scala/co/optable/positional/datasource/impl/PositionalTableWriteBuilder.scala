package co.optable.positional.datasource.impl

import co.optable.positional.datasource.common.PositionalFileHelper.Field
import org.apache.spark.sql.connector.write.{BatchWrite, Write, WriteBuilder}

class PositionalTableWriteBuilder(fields: Seq[Field], path: String, recordLength: Int) extends WriteBuilder {
  override def build(): Write = new Write {
    override def toBatch: BatchWrite = PositionalTableBatchWrite(fields, path, recordLength)
  }
}
