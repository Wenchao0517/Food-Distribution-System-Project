ThisBuild / version := "1.0.0"
ThisBuild / scalaVersion := "3.3.4"

lazy val root = (project in file("."))
  .settings(
    name := "community-food-distribution",
    organization := "edu.sunway",

    // JavaFX and ScalaFX dependencies
    libraryDependencies ++= Seq(
      // ScalaFX
      "org.scalafx" %% "scalafx" % "21.0.0-R32",

      // Testing
      "org.scalatest" %% "scalatest" % "3.2.17" % Test,
      "org.scalatestplus" %% "mockito-4-11" % "3.2.17.0" % Test,

      // Date handling
      "org.scala-lang.modules" %% "scala-java8-compat" % "1.0.2",

      // JSON handling for data persistence
      "io.circe" %% "circe-core" % "0.14.6",
      "io.circe" %% "circe-parser" % "0.14.6",
      "io.circe" %% "circe-generic" % "0.14.6"
    ),

    // JavaFX modules for different platforms
    libraryDependencies ++= {
      val javaFxVersion = "21"
      val osName = System.getProperty("os.name").toLowerCase
      val platformClassifier = osName match {
        case name if name.contains("linux") => "linux"
        case name if name.contains("mac") || name.contains("darwin") => "mac"
        case name if name.contains("win") => "win"
        case _ => "linux"
      }

      Seq("base", "controls", "fxml", "graphics", "media", "swing", "web")
        .map(module => "org.openjfx" % s"javafx-$module" % javaFxVersion classifier platformClassifier)
    },

    // Compiler options
    scalacOptions ++= Seq(
      "-deprecation",
      "-encoding", "UTF-8",
      "-feature",
      "-unchecked",
      "-Xfatal-warnings"
    ),

    // JVM options for JavaFX
    fork := true,
    javaOptions ++= Seq(
      "--add-modules=javafx.controls,javafx.fxml,javafx.swing,javafx.base,javafx.media,javafx.web,javafx.graphics",
      "--add-exports=javafx.controls/com.sun.javafx.scene.control.behavior=ALL-UNNAMED",
      "--add-exports=javafx.controls/com.sun.javafx.scene.control.inputmap=ALL-UNNAMED",
      "--add-exports=javafx.base/com.sun.javafx.event=ALL-UNNAMED"
    )
  )