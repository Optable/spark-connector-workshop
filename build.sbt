ThisBuild / scalaVersion := "2.13.16"
ThisBuild / organization := "co.optable"
ThisBuild / scalacOptions ++= Seq(
  "-encoding",
  "utf8",
  "-feature",
  "-language:implicitConversions",
  "-language:existentials",
  "-unchecked",
  "-Xlint"
)

ThisBuild / javacOptions ++= Seq(
  "-proc:full"
)

ThisBuild / fork := true
ThisBuild / javaOptions ++= Seq(
  "-Xmx8G",
  "--add-exports=java.base/sun.nio.ch=ALL-UNNAMED",
  "--add-exports=java.base/sun.security.action=ALL-UNNAMED",
  "--add-opens=java.base/java.nio=org.apache.arrow.memory.core,ALL-UNNAMED",
  "--add-opens=java.base/java.lang.invoke=ALL-UNNAMED",
  "--add-opens=java.base/java.util=ALL-UNNAMED",
  "--add-exports=jdk.compiler/com.sun.tools.javac.api=ALL-UNNAMED",
  "--add-exports=jdk.compiler/com.sun.tools.javac.code=ALL-UNNAMED",
  "--add-exports=jdk.compiler/com.sun.tools.javac.file=ALL-UNNAMED",
  "--add-exports=jdk.compiler/com.sun.tools.javac.parser=ALL-UNNAMED",
  "--add-exports=jdk.compiler/com.sun.tools.javac.tree=ALL-UNNAMED",
  "--add-exports=jdk.compiler/com.sun.tools.javac.util=ALL-UNNAMED"
)

lazy val `optable-positional-datasource-common` = (project in file("common"))
  .settings(
    name := "optable-positional-datasource-common",
    libraryDependencies ++= Seq(
      "org.apache.spark" %% "spark-sql" % "4.0.1"
    )
  )

lazy val `optable-positional-datasource-impl` = (project in file("impl"))
  .dependsOn(`optable-positional-datasource-common`)
  .aggregate(`optable-positional-datasource-common`)
  .settings(
    name := "optable-positional-datasource-impl",
    libraryDependencies ++= Seq(
      "org.scalatest" %% "scalatest" % "3.2.19" % Test
    )
  )

lazy val `optable-positional-datasource` = (project in file("."))
  .dependsOn(`optable-positional-datasource-common`)
  .aggregate(`optable-positional-datasource-common`)
  .settings(
    name := "optable-positional-datasource",
    libraryDependencies ++= Seq(
      "org.scalatest" %% "scalatest" % "3.2.19" % Test
    )
  )
