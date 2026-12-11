package campusclash.data

import campusclash.data.impl.GameDataProvider
import campusclash.model.{WorldData, MapPosition}
import org.scalamock.scalatest.MockFactory
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

import scala.util.Success

class GameDataProviderSpec
  extends AnyWordSpec
    with Matchers
    with MockFactory:

  "GameDataProvider" should {

    "load world and map data through their interfaces" in {
      val worldPort = mock[WorldDataPort]
      val mapPort = mock[MapDataPort]

      val worldData = WorldData(Seq.empty)

      val mapData = MapData(
        buildingId = "buildingA",
        background = "background.png",
        spawn = MapPosition(0, 0),
        walls = Seq.empty,
        doors = Seq.empty
      )

      (worldPort.load _).expects().returning(Success(worldData))
      (mapPort.load _).expects().returning(Success(mapData))

      val provider = new GameDataProvider(worldPort, mapPort)

      val result = provider.load()

      result.isSuccess shouldBe true
      result.get._1 shouldBe worldData
      result.get._2 shouldBe mapData
    }
  }
