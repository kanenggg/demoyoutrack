ThisBuild / scalaVersion := "2.13.12"
ThisBuild / version      := "1.0.0"

lazy val root = (project in file("."))
  .settings(
    name := "youtrack-scala-api",
    libraryDependencies ++= Seq(
      "com.typesafe.akka" %% "akka-http"            % "10.5.3",
      "com.typesafe.akka" %% "akka-http-spray-json" % "10.5.3",
      "com.typesafe.akka" %% "akka-actor-typed"     % "2.8.5",
      "com.typesafe.akka" %% "akka-stream"          % "2.8.5",
      "io.spray"          %% "spray-json"            % "1.3.6",
      "ch.qos.logback"     % "logback-classic"      % "1.4.11",
      "io.github.cdimascio" % "dotenv-java" % "3.0.0"
    )
  )
