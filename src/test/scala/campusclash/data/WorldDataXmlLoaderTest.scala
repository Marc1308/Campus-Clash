package campusclash.data.impl

import org.scalatest.funsuite.AnyFunSuite

class WorldDataXmlLoaderTest extends AnyFunSuite:

  test("XML file can be loaded successfully") {
    val result = WorldDataXmlLoader.load()

    assert(result.isSuccess)
  }

  test("XML data contains buildings") {
    val result = WorldDataXmlLoader.load()

    assert(result.isSuccess)
    assert(result.get.buildings.nonEmpty)
  }

  test("XML data contains rooms") {
    val result = WorldDataXmlLoader.load()

    assert(result.isSuccess)

    val buildings = result.get.buildings

    assert(buildings.exists(_.rooms.nonEmpty))
  }