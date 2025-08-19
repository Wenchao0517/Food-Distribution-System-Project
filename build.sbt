ThisBuild / version := "0.1.0-SNAPSHOT"
ThisBuild / scalaVersion := "3.3.4"

lazy val root = (project in file("."))
  .settings(
    name := "FoodDistributionSystem",
    libraryDependencies ++= Seq(
      "org.scalafx" %% "scalafx" % "21.0.0-R32"
    ),

    // JavaFX configuration
    fork := true,

    // Add JavaFX runtime dependencies
    libraryDependencies ++= {
      val javaFXModules = Seq("controls", "fxml", "media")
      val osName = System.getProperty("os.name") match {
        case n if n.startsWith("Linux")   => "linux"
        case n if n.startsWith("Mac")     => "mac"
        case n if n.startsWith("Windows") => "win"
        case _ => throw new Exception("Unknown platform!")
      }
      javaFXModules.map( m => "org.openjfx" % s"javafx-$m" % "21.0.1" classifier osName)
    }
  )