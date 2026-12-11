package campusclash.gui

import campusclash.controller.{GamePort, GameObserver}
import campusclash.data.MapData
import campusclash.model.GameState

class GuiGame(mapData: MapData) extends GameObserver:
  private val viewport = MapViewport(tileSize = 16, columns = 24, rows = 16)

  private val mapPanel =
    new MapPanel(viewport, mapData.background, mapData.spawn)

  private val window = new GameWindow(mapPanel)
  
  override def onGameStateChanged(state: GameState): Unit =
    window.showState(state)

  def start(controller: GamePort): Unit =
    window.setLeaveBuildingAction(() => controller.leaveBuilding())
    window.setResetAction(() => controller.resetToSpawn())

    def move(dx: Int, dy: Int): Unit =
      controller.state.mapPosition.foreach { position =>
        controller.moveTo(mapPanel.positionAfterMove(position, dx, dy))
      }

    val step = viewport.tileSize
    window.bindKey("LEFT", () => move(-step, 0))
    window.bindKey("RIGHT", () => move(step, 0))
    window.bindKey("UP", () => move(0, -step))
    window.bindKey("DOWN", () => move(0, step))
    
    controller.addObserver(this)
    window.showWindow()
  def showWindow(): Unit =
    window.showWindow()

  def closeWindow(): Unit =
    window.dispose()