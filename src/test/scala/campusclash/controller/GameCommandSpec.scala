package campusclash.controller

import campusclash.model.*
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class GameCommandSpec extends AnyWordSpec with Matchers:

  private val entrance = Room(
    "entrance",
    "Entrance",
    "Building entrance",
    Seq.empty
  )

  private val classroom = Room(
    "classroom",
    "Classroom",
    "A classroom",
    Seq.empty
  )

  private val building = Building(
    "building",
    "Building",
    "Test building",
    entrance.id,
    Seq(entrance, classroom)
  )

  private val worldData = WorldData(Seq(building))

  private val initialState = GameState(
    Player("Alex", 80, 100, 2),
    None,
    None,
    Set.empty
  )

  "GameCommand" should {

    "return to the spawn position" in {
      val spawn = MapPosition(5, 5)

      val result =
        GameCommand.ReturnToSpawn(spawn).doStep(initialState, worldData)

      result.isDefined shouldBe true
      result.get.state.mapPosition shouldBe Some(spawn)
      result.get.description shouldBe "Return to spawn"
    }

    "leave the current building" in {
      val state = initialState.copy(
        currentBuildingId = Some(building.id),
        currentRoomId = Some(classroom.id)
      )

      val result =
        GameCommand.LeaveBuilding.doStep(state, worldData)

      result.isDefined shouldBe true
      result.get.state.currentBuildingId shouldBe None
      result.get.state.currentRoomId shouldBe None
    }
  }