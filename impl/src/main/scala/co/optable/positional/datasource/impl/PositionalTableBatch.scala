package co.optable.positional.datasource.impl

import co.optable.positional.datasource.common.PositionalFileHelper
import co.optable.positional.datasource.common.PositionalFileHelper.Metadata
import org.apache.spark.sql.connector.read.{Batch, InputPartition, PartitionReaderFactory}

case class PositionalTableBatch(metadata: Metadata) extends Batch {
  override def planInputPartitions(): Array[InputPartition] = {
    metadata.files.indices.map(PositionalTableInputPartition(metadata, _)).toArray
  }

  override def createReaderFactory(): PartitionReaderFactory = (partition: InputPartition) => {
    new PositionalFileHelper.Reader(metadata, partition.asInstanceOf[PositionalTableInputPartition].fileIndex)
  }
}