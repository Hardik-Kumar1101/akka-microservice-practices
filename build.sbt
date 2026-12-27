
scalaVersion := "3.10.1"

ThisBuild / version := "0.1.0"
ThisBuild / organization := "com.learning.akka"

lazy val root = (project in file("."))
  .settings(
    name := "akka-microservice-practices"
  )

libraryDependencies ++= Seq(
  "com.typesafe.akka" %% "akka-actor-typed" % "2.10.0",
  "com.typesafe.akka" %% "akka-stream" % "2.10.0",
  "com.typesafe.akka" %% "akka-http" % "10.7.0",
  "com.typesafe.akka" %% "akka-http-spray-json" % "10.7.0",

  // Slick
  "com.typesafe.slick" %% "slick" % "3.6.1",
  // Slick connection pool
  "com.typesafe.slick" %% "slick-hikaricp" % "3.6.1",

  // PostgreSQL JDBC driver
  "org.postgresql" % "postgresql" % "42.7.7",
  // Logging
  "ch.qos.logback" % "logback-classic" % "1.5.18"
)
// Akka secure Maven repository
ThisBuild / resolvers +=
  "Akka library repository".at(
    "https://repo.akka.io/dwzZSKyXf9f40vaa5rfKX9KEqi6f6glP8bPNQlhwQy35MXBb/secure"
  )
