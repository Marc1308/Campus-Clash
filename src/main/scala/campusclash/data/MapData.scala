package campusclash.data

import campusclash.model.MapPosition

case class MapWall(x: Int, y: Int, width: Int, height: Int):
  def contains(point: MapPosition): Boolean =
    point.x >= x && point.x < x + width &&
      point.y >= y && point.y < y + height

case class MapDoor(
                    id: String,
                    x: Int,
                    y: Int,
                    width: Int,
                    height: Int,
                    targetRoomId: String,
                    destination: MapPosition
                  ) :
  def contains(point: MapPosition): Boolean =
    point.x >= x && point.x < x + width &&
      point.y >= y && point.y < y + height

case class MapData(
                    buildingId: String,
                    background: String,
                    spawn: MapPosition,
                    walls: Seq[MapWall],
                    doors: Seq[MapDoor]
                  )
