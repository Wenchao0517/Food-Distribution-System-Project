ThisBuild / version := "0.1.0-SNAPSHOT"
ThisBuild / scalaVersion := "3.3.4"

lazy val root = (project in file("."))
  .settings(
    name := "FoodDistributionSystem",

    libraryDependencies ++= Seq(
      // ScalaFX for JavaFX support
      "org.scalafx" %% "scalafx" % "21.0.0-R32",

      // Simple JDBC dependencies (no Slick to avoid compatibility issues)
      "org.xerial" % "sqlite-jdbc" % "3.44.1.0",

      // SLF4J Simple Logger to eliminate warnings
      "org.slf4j" % "slf4j-simple" % "1.7.36",

      // Testing
      "org.scalatest" %% "scalatest" % "3.2.16" % Test
    ),

    // Oracle JDK 21 specific settings
    fork := true,

    // Java 21 compatibility
    javacOptions ++= Seq(
      "--release", "21"
    ),

    scalacOptions ++= Seq(
      "-deprecation",
      "-feature",
      "-unchecked",
      "-Xmax-inlines", "50"
    ),

    // Main class
    Compile / mainClass := Some("com.fooddistribution.Main"),

    // JVM options for JavaFX with Java 21 - Added options to suppress warnings
    run / javaOptions ++= Seq(
      "--add-modules", "javafx.controls,javafx.fxml,javafx.graphics,javafx.base",
      "--add-opens", "javafx.graphics/javafx.scene=ALL-UNNAMED",
      "--add-opens", "javafx.controls/javafx.scene.control=ALL-UNNAMED",
      "--add-opens", "javafx.base/javafx.beans.property=ALL-UNNAMED",
      // Suppress JavaFX module warnings
      "-Djavafx.verbose=false",
      // Set SLF4J log level to reduce noise
      "-Dorg.slf4j.simpleLogger.defaultLogLevel=warn"
    )

  )