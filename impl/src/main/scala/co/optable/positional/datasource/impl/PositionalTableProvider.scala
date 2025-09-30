package co.optable.positional.datasource.impl

import co.optable.positional.datasource.common.PositionalFileHelper
import org.apache.spark.sql.connector.catalog.{Table, TableProvider}
import org.apache.spark.sql.connector.expressions.Transform
import org.apache.spark.sql.types.StructType
import org.apache.spark.sql.util.CaseInsensitiveStringMap

import java.nio.file.Paths
import java.util

class PositionalTableProvider extends TableProvider {
  override def inferSchema(options: CaseInsensitiveStringMap): StructType = {
    getMetadata(options).schema
  }

  override def getTable(schema: StructType, partitioning: Array[Transform], properties: util.Map[String, String]): Table = {
    val path = properties.getOrDefault("path", properties.get("location"))
    new PositionalTable(name = properties.get("name"), schema, metadata = getMetadata(properties), path)
  }

  private def getMetadata(source: util.Map[String, String]): PositionalFileHelper.Metadata = {
    if (source.containsKey("metadata")) PositionalFileHelper.readMetadata(source.get("metadata"))
    else {
      val path = source.getOrDefault("path", source.get("location"))
      PositionalFileHelper.readMetadata(Paths.get(path))
    }
  }
}
