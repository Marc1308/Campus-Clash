ThisBuild / version := "0.1.0-SNAPSHOT"

ThisBuild / scalaVersion := "3.9.0"

lazy val root = (project in file("."))
  .settings(
    name := "Campus-Clash",

    libraryDependencies ++= Seq(
      "org.scalatest" %% "scalatest" % "3.2.19" % Test,
      "org.scalamock" %% "scalamock" % "7.4.0" % Test,
      "com.lihaoyi" %% "upickle" % "4.4.3",
      "org.scala-lang.modules" %% "scala-swing" % "3.0.0",
      "org.scala-lang.modules" %% "scala-xml" % "2.4.0"
    ),

    coverageExcludedPackages := "campusclash\\.Main"

  )
Compile / mainClass := Some("campusclash.Main")
