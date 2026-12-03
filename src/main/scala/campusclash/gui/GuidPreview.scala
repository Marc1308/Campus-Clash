package campusclash.gui

import campusclash.data.MapDataLoader
import scala.swing.Swing
import scala.util.{Failure, Success}

object GuiPreview:
  def main(args: Array[String]): Unit =
    MapDataLoader.load() match
      case Success(mapData) =>
        Swing.onEDT {
          val gui = new GuiGame(mapData)
          gui.window.showWindow()
        }
      case Failure(error) =>
        println(s"Could not load map data: ${error.getMessage}")
