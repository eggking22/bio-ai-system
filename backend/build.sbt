ThisBuild / scalaVersion := "3.3.3"
ThisBuild / organization := "bioai"
ThisBuild / version := "0.1.0-SNAPSHOT"
lazy val root = (project in file(".")).settings(
  name := "bio-ai-system-backend",
  Compile / run / mainClass := Some("services.system.utils.Main"),
  Compile / run / fork := true,
  Test / fork := true,
  libraryDependencies ++= Seq(
    "org.typelevel" %% "cats-effect" % "3.5.4",
    "io.circe" %% "circe-generic" % "0.14.9",
    "io.circe" %% "circe-parser" % "0.14.9",
    "org.xerial" % "sqlite-jdbc" % "3.46.1.0",
    "com.zaxxer" % "HikariCP" % "5.1.0"
  )
)
