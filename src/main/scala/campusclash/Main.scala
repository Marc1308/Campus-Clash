package campusclash

import campusclash.console.ConsoleGame
import campusclash.controller.impl.GameController
import campusclash.data.{MapDataPort, WorldDataPort}
import campusclash.data.impl.{
  GameDataProvider,
  MapDataLoader,
  WorldDataLoader,
  WorldDataXmlLoader
}
import campusclash.gui.GuiGame
import campusclash.model.{GameState, Player}

import scala.swing.Swing
import scala.util.{Failure, Success}

object Main:

  def main(args: Array[String]): Unit =

    // Auswahl der Datenquelle:
    // WorldDataLoader = JSON
    // WorldDataXmlLoader = XML
    val worldDataPort: WorldDataPort = WorldDataXmlLoader

    val mapDataPort: MapDataPort = MapDataLoader

    val dataProvider = new GameDataProvider(
      worldDataPort,
      mapDataPort
    )

    val gameData = dataProvider.load()

    gameData match
      case Success((worldData, mapData)) =>
        val initialState = GameState(
          player = Player(
            name = "Student",
            health = 100,
            maxHealth = 100,
            level = 1
          ),
          currentBuildingId = None,
          currentRoomId = None,
          completedQuestIds = Set.empty,
          mapPosition = Some(mapData.spawn)
        )

        val controller = new GameController(
          initialState,
          worldData,
          Some(mapData)
        )

        val consoleView = new ConsoleGame(controller)

        lazy val gui = new GuiGame(mapData)

        Swing.onEDTWait {
          gui.start(controller)
        }

        try
          consoleView.start(event => Swing.onEDTWait(event()))
        finally
          Swing.onEDTWait {
            controller.removeObserver(gui)
            gui.closeWindow()
          }

      case Failure(error) =>
        println(s"Could not load game data: ${error.getMessage}")