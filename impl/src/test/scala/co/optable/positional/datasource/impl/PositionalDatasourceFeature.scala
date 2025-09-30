package co.optable.positional.datasource.impl

import org.apache.spark.sql.SaveMode
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.must.Matchers

import java.nio.file.Files

class PositionalDatasourceFeature extends AnyFlatSpec with Matchers {
  "PositionalDatasource" should "support reading positional files using the spark scala dsl" in {
    SparkSessionHelper.withSparkSession { spark =>
      spark.read
        .format(classOf[PositionalTableProvider].getName)
        .load("data/metadata.json")
        .distinct()
        .collect()
        .map(_.toString()) must contain theSameElementsAs Array(
          "[1,ALICE,USA,123.45,2025-09-29,]",
          "[2,BOB,CAN,98.76,2025-09-29,]",
          "[3,CAROL,GBR,321.0,2025-09-29,]",
          "[4,DAVE,AUS,0.0,2025-09-29,]",
          "[5,ERIN,IRL,4.2,2025-09-29,]"
        )
    }
  }

  it should "support writing positional files using the spark scala dsl" in {
    SparkSessionHelper.withSparkSession { spark =>
      val path = Files.createTempDirectory("positional-test")
      path.toFile.deleteOnExit()

      spark
        .sql("""SELECT * FROM VALUES(1, "test") data(id, name)""")
        .write
        .format(classOf[PositionalTableProvider].getName)
        .option("path", path.toString)
        .option("name", "test")
        .option("metadata",
          """
            |{
            |  "encoding": "UTF-8",
            |  "lineTerminator": "LF",
            |  "recordLength": 16,
            |  "files": [],
            |  "fields": [
            |    {
            |      "name": "id",
            |      "type": "numeric",
            |      "start": 1,
            |      "end": 6,
            |      "length": 6,
            |      "alignment": "right",
            |      "padChar": "0",
            |      "description": "6-digit zero-padded identifier"
            |    },
            |    {
            |      "name": "name",
            |      "type": "string",
            |      "start": 7,
            |      "end": 16,
            |      "length": 10,
            |      "alignment": "left",
            |      "padChar": " ",
            |      "description": "Person name, uppercase, left-justified"
            |    }
            |  ],
            |  "notes": "Spark test"
            |}
          """.stripMargin
        )
        .mode(SaveMode.Append)
        .save()

      spark.read
        .format(classOf[PositionalTableProvider].getName)
        .load(s"$path/metadata.json")
        .collect()
        .map(_.toString()) must contain theSameElementsAs Array(
          "[1,test]"
        )
    }
  }
}
