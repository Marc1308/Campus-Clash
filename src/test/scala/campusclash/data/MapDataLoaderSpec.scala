package campusclash.data

import campusclash.data.impl.MapDataLoader
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class MapDataLoaderSpec extends AnyWordSpec with Matchers:

  "MapDataLoader" should {

    "load the bundled map resource" in {
      val result = MapDataLoader.load()

      result.isSuccess shouldBe true
      result.get.buildingId shouldBe "buildingA"
    }
  }
