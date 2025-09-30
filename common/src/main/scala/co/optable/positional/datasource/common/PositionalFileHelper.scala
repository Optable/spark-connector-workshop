package co.optable.positional.datasource.common

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.databind.json.JsonMapper
import com.fasterxml.jackson.module.scala.DefaultScalaModule
import org.apache.spark.sql.catalyst.InternalRow
import org.apache.spark.sql.catalyst.util.DateTimeUtils
import org.apache.spark.sql.connector.read.PartitionReader
import org.apache.spark.sql.types._
import org.apache.spark.unsafe.types.UTF8String

import java.nio.file.{Files, Path, Paths}
import java.sql.Date
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import scala.collection.immutable.ArraySeq
import scala.io.Source

object PositionalFileHelper {

  private lazy val mapper = JsonMapper.builder()
    .addModule(DefaultScalaModule)
    .build()

  lazy private val dateFormat = DateTimeFormatter.ofPattern("yyyyMMdd")

  case class Field(name: String, `type`: String, start: Int, end: Int, length: Int, alignment: String, padChar: String, description: String) {
    @JsonIgnore lazy val dataType: DataType = {
      `type` match {
        case "numeric" => DataTypes.IntegerType
        case "string" => DataTypes.StringType
        case "date" => DataTypes.DateType
        case "decimal" => DataTypes.DoubleType
      }
    }

    @JsonIgnore lazy val metadata: org.apache.spark.sql.types.Metadata = {
      val builder = new MetadataBuilder()
      builder.putLong("start", start)
      builder.putLong("end", end)
      builder.putLong("length", length)
      builder.putString("alignment", alignment)
      builder.putString("padChar", padChar)
      builder.putString("description", description)
      builder.build()
    }
  }

  case class Metadata(encoding: String, lineTerminator: String, recordLength: Int, files: Array[String], fields: Seq[Field], notes: String) {
    @JsonIgnore lazy val schema: StructType = {
      StructType(fields.map { field =>
        StructField(name = field.name, dataType = field.dataType, nullable = true, metadata = field.metadata)
      })
    }
  }

  def readMetadata(path: Path): Metadata = {
    mapper.readValue(path.toFile, classOf[Metadata])
  }

  def readMetadata(string: String): Metadata = {
    mapper.readValue(string, classOf[Metadata])
  }

  def writeMetadata(path: Path, metadata: Metadata): Unit = {
    Files.write(path, mapper.writeValueAsBytes(metadata))
  }

  def toLine(fields: Seq[Field], recordLength: Int, row: InternalRow): String = {
    val line = fields.zipWithIndex
      .map { case (field, index) =>
        (field.dataType: @unchecked) match {
          case DataTypes.IntegerType => f"${row.getInt(index)}%06d"
          case DataTypes.StringType => f"${row.getString(index)}%-10s"
          case DataTypes.DateType => f"${DateTimeUtils.daysToLocalDate(row.getInt(index)).format(dateFormat)}"
          case DataTypes.DoubleType => f"${row.getDouble(index)}%06.2f".replace(".", "")
        }
      }
      .mkString

    line.padTo(recordLength, ' ')
  }

  class Reader(metadata: Metadata, at: Int) extends PartitionReader[InternalRow] {
    lazy private val source = Source.fromInputStream(Files.newInputStream(Paths.get(metadata.files(at))), metadata.encoding)
    lazy private val lines = source.getLines()

    override def next(): Boolean = lines.hasNext

    override def close(): Unit = source.close()

    override def get(): InternalRow = parse(metadata, lines.next())

    private def parse(metadata: Metadata, line: String): InternalRow = {
      InternalRow.fromSeq(
        ArraySeq.unsafeWrapArray(metadata.schema.fields).map { field =>
          val part = line.substring(field.metadata.getLong("start").toInt - 1, field.metadata.getLong("end").toInt).trim
          (field.dataType: @unchecked) match {
            case DataTypes.IntegerType => part.toInt
            case DataTypes.StringType => UTF8String.fromString(part)
            case DataTypes.DateType => DateTimeUtils.fromJavaDate(Date.valueOf(LocalDate.parse(part, dateFormat)))
            case DataTypes.DoubleType =>
              val length = part.length
              val main = part.substring(0, length - 2)
              val decimal = part.substring(length - 2)
              java.lang.Double.parseDouble(s"$main.$decimal")
          }
        }
      )
    }
  }

}
