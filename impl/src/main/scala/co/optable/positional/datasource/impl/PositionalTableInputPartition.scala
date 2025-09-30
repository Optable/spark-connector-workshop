package co.optable.positional.datasource.impl

import co.optable.positional.datasource.common.PositionalFileHelper.Metadata
import org.apache.spark.sql.connector.read.InputPartition

case class PositionalTableInputPartition(metadata: Metadata, fileIndex: Int) extends InputPartition
