package campusclash.gui

case class MapViewport(tileSize: Int, columns: Int, rows: Int):
  def width: Int = columns * tileSize
  def height: Int = rows * tileSize
