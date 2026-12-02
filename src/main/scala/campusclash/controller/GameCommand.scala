package campusclash.controller

import campusclash.logic.GameLogic
import campusclash.model.{GameState, WorldData}

sealed trait GameCommand:
  import GameCommand.Result

  private[controller] def doStep(state: GameState, world: WorldData): Option[Result]

  private[controller] def undoStep(previousState: GameState): GameState = previousState

  private[controller] def redoStep(nextState: GameState): GameState = nextState

object GameCommand:
  private[controller] final case class Result(state: GameState, description: String)

  final case class EnterBuilding(buildingId: String) extends GameCommand:
    private[controller] override def doStep(state: GameState, world: WorldData): Option[Result] =
      GameLogic.findBuilding(world, buildingId).map { building =>
        Result(GameLogic.enterBuilding(state, building), s"Enter ${building.name}")
      }

  final case class EnterRoom(roomId: String) extends GameCommand:
    private[controller] override def doStep(state: GameState, world: WorldData): Option[Result] =
      for
        building <- GameLogic.currentBuilding(state, world)
        room <- GameLogic.findRoom(building, roomId)
      yield Result(GameLogic.enterRoom(state, room), s"Enter ${room.name}")

  case object LeaveBuilding extends GameCommand:
    private[controller] override def doStep(state: GameState, world: WorldData): Option[Result] =
      Some(Result(GameLogic.leaveBuilding(state), "Leave building"))

  final case class DamagePlayer(amount: Int) extends GameCommand:
    private[controller] override def doStep(state: GameState, world: WorldData): Option[Result] =
      val nextState = GameLogic.damagePlayer(state, amount)
      val damage = state.player.health - nextState.player.health
      Some(Result(nextState, s"Take damage ($damage HP)"))

  final case class HealPlayer(amount: Int) extends GameCommand:
    private[controller] override def doStep(state: GameState, world: WorldData): Option[Result] =
      val nextState = GameLogic.healPlayer(state, amount)
      val healing = nextState.player.health - state.player.health
      Some(Result(nextState, s"Heal player ($healing HP)"))

  final case class CompleteQuest(questId: String) extends GameCommand:
    private[controller] override def doStep(state: GameState, world: WorldData): Option[Result] =
      Some(Result(GameLogic.completeQuest(state, questId), s"Complete quest $questId"))
