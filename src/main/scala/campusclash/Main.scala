package campusclash

import campusclash.console.ConsoleGame
import campusclash.controller.GameController
import campusclash.data.{MapDataLoader, WorldDataLoader}
import campusclash.gui.GuiGame
import campusclash.model.{GameState, Player}

import scala.swing.Swing
import scala.util.{Failure, Success}

object Main:

  def main(args: Array[String]): Unit =

    val gameData = for
      worldData <- WorldDataLoader.load()
      mapData <- MapDataLoader.load()
    yield (worldData, mapData)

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

        val controller = new GameController(initialState, worldData, Some(mapData))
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
            gui.window.dispose()
          }

      case Failure(error) =>
        println(s"Could not load game data: ${error.getMessage}")
