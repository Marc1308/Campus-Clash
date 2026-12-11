package campusclash.data

import campusclash.model.WorldData
import scala.util.Try

trait WorldDataPort:

  def load(): Try[WorldData]

  def parse(json: String): Try[WorldData]