package co.optable.positional.datasource.impl

import org.apache.spark.sql.classic.SparkSession

object SparkSessionHelper {
  private lazy val spark = {
    val instance = SparkSession
      .builder()
      .master("local")
      .appName("test-spark-session")
      .getOrCreate()

    sys.addShutdownHook(instance.stop())
    instance
  }

  def withSparkSession(test: SparkSession => Unit): Unit = {
    test(spark)
  }
}
