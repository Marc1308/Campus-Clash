package campusclash.data.impl

import org.scalatest.funsuite.AnyFunSuite

class WorldDataComparisonSpec extends AnyFunSuite:

  test("JSON and XML loaders return the same world data") {

    val jsonResult = WorldDataLoader.load()
    val xmlResult = WorldDataXmlLoader.load()

    assert(jsonResult.isSuccess)
    assert(xmlResult.isSuccess)

    assert(jsonResult.get == xmlResult.get)
  }