package campusclash.data

import scala.util.Try

trait MapDataPort:

  def load(): Try[MapData]