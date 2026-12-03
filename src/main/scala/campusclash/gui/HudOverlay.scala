package campusclash.gui

import campusclash.model.Player
import java.awt.{Color, Graphics2D}

class HudOverlay(
                  drawContent: Graphics2D => Unit,
                  playerPosition: () => (Int, Int),
                  currentPlayer: () => Option[Player],
                  tileSize: Int
                ):
  def draw(graphics: Graphics2D): Unit =
    drawContent(graphics)

    val (x, y) = playerPosition()
    val stats = currentPlayer() match
      case Some(player) =>
        List(player.name, s"HP: ${player.health}/${player.maxHealth}", s"Level: ${player.level}")
      case None =>
        Nil

    val tileX = (x / tileSize) * tileSize
    val tileY = (y / tileSize) * tileSize
    
    val lines = List(
      s"X: $x  Y: $y",
      s"Tile origin: X: $tileX  Y: $tileY"
    ) ++ stats
    val metrics = graphics.getFontMetrics
    val width = lines.map(line => metrics.stringWidth(line)).max

    graphics.setColor(new Color(0, 0, 0, 160))
    graphics.fillRect(8, 8, width + 16, lines.size * metrics.getHeight + 8)

    graphics.setColor(Color.WHITE)
    lines.zipWithIndex.foreach { case (line, index) =>
      val baseline = 12 + metrics.getAscent + index * metrics.getHeight
      graphics.drawString(line, 16, baseline)
    }