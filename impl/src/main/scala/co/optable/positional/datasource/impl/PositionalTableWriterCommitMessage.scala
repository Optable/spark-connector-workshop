package co.optable.positional.datasource.impl

import org.apache.spark.sql.connector.write.WriterCommitMessage

case class PositionalTableWriterCommitMessage(path: String) extends WriterCommitMessage
