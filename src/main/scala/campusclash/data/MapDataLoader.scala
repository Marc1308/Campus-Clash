package campusclash.data

import campusclash.model.MapPosition
import upickle.default.{ReadWriter, macroRW, read}

import scala.io.Source
import scala.util.{Try, Using}

object MapDataLoader extends MapDataPort:
  given ReadWriter[MapPosition] = macroRW
  given ReadWriter[MapWall] = macroRW
  given ReadWriter[MapDoor] = macroRW
  given ReadWriter[MapData] = macroRW

  def load(): Try[MapData] =
    Using(Source.fromResource("data/building-a.json", getClass.getClassLoader)) { source =>
      read[MapData](source.mkString)
    }