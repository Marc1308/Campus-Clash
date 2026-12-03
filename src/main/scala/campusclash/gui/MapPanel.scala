package campusclash.gui

import scala.swing.{Dimension, Panel}
import java.awt.Graphics2D
import javax.imageio.ImageIO
import campusclash.model.{GameState, MapPosition, Player}

class MapPanel(viewport: MapViewport, backgroundPath: String, spawn: MapPosition) extends Panel:
  preferredSize = new Dimension(viewport.width, viewport.height)
  val mapUrl = getClass.getResource(backgroundPath)
  require(mapUrl != null, s"Map image $backgroundPath was not found")

  val mapImage = ImageIO.read(mapUrl)
  var displayedPosition = spawn

  def positionAfterMove(from: MapPosition, dx: Int, dy: Int): MapPosition =
    val halfTile = viewport.tileSize / 2
    MapPosition(
      (from.x + dx).max(halfTile).min(mapImage.getWidth - halfTile),
      (from.y + dy).max(halfTile).min(mapImage.getHeight - halfTile)
    )

  var displayedPlayer: Option[Player] = None

  val hudOverlay = new HudOverlay(
      drawMapAndPlayer,
      () => (displayedPosition.x, displayedPosition.y),
      () => displayedPlayer,
      viewport.tileSize
    )

  def showState(state: GameState): Unit =
    displayedPlayer = Some(state.player)
    state.mapPosition.foreach(position => displayedPosition = position)
    repaint()

  override def paintComponent(graphics: Graphics2D): Unit =
    super.paintComponent(graphics)
    hudOverlay.draw(graphics)

  def drawMapAndPlayer(graphics: Graphics2D): Unit =
    val cameraX = displayedPosition.x - viewport.width / 2
    val cameraY = displayedPosition.y - viewport.height / 2

    val mapGraphics = graphics.create().asInstanceOf[Graphics2D]
    try
      mapGraphics.scale(
        size.width.toDouble / viewport.width,
        size.height.toDouble / viewport.height
      )
      mapGraphics.drawImage(mapImage, -cameraX, -cameraY, null)
    finally
      mapGraphics.dispose()

    graphics.setColor(java.awt.Color.RED)
    graphics.fillOval(size.width / 2 - 5, size.height / 2 - 5, 10, 10)
