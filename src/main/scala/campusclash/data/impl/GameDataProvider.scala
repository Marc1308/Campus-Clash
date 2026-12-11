package campusclash.data.impl

import campusclash.data.{MapData, MapDataPort, WorldDataPort}
import campusclash.model.WorldData
import scala.util.Try

final class GameDataProvider(
                              worldDataPort: WorldDataPort,
                              mapDataPort: MapDataPort
                            ):

  def load(): Try[(WorldData, MapData)] =
    for
      worldData <- worldDataPort.load()
      mapData <- mapDataPort.load()
    yield (worldData, mapData)
