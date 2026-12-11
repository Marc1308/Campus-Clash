package campusclash.controller.impl

import campusclash.controller.{GameCommand, GameObserver, GamePort}
import campusclash.data.MapData
import campusclash.logic.GameLogic
import campusclash.model.*

final class GameController(
                            initialState: GameState,
                            worldData: WorldData,
                            mapData: Option[MapData] = None
                          ) extends GamePort:

  private var gameState = initialState
  private val undoManager = new UndoManager
  private var observers = Vector.empty[GameObserver]

  def state: GameState = gameState

  def buildings: Seq[Building] = worldData.buildings

  def currentBuilding: Option[Building] =
    GameLogic.currentBuilding(gameState, worldData)

  def currentRoom: Option[Room] =
    GameLogic.currentRoom(gameState, worldData)

  def addObserver(observer: GameObserver): Unit =
    if !observers.contains(observer) then
      observers = observers :+ observer
      observer.onGameStateChanged(gameState)

  def removeObserver(observer: GameObserver): Unit =
    observers = observers.filterNot(_ == observer)

  def enterBuilding(buildingId: String): Boolean =
    execute(GameCommand.EnterBuilding(buildingId))

  def enterRoom(roomId: String): Boolean =
    execute(GameCommand.EnterRoom(roomId))

  def leaveBuilding(): Unit =
    execute(GameCommand.LeaveBuilding)

  def moveTo(position: MapPosition): Unit =
    val blockedByWall = mapData.exists(map => map.walls.exists(_.contains(position)))
    val nextPosition = Some(position)

    if !blockedByWall && gameState.mapPosition != nextPosition then
      val transition = for
        map <- mapData
        door <- map.doors.find(_.contains(position))
      yield GameCommand.EnterMapRoom(map.buildingId, door.targetRoomId, door.destination)

      transition match
        case Some(command) => execute(command)
        case None => updateState(gameState.copy(mapPosition = nextPosition))

  def resetToSpawn(): Unit =
    mapData.foreach { map =>
      execute(GameCommand.ReturnToSpawn(map.spawn))
    }

  def execute(command: GameCommand): Boolean =
    command.doStep(gameState, worldData) match
      case Some(result) =>
        if result.state != gameState then
          undoManager.execute(command, gameState, result)
          updateState(result.state)
        true
      case None =>
        false

  def nextUndo: Option[String] = undoManager.nextUndo

  def nextRedo: Option[String] = undoManager.nextRedo

  def undo(): Boolean =
    undoManager.undo() match
      case Some(previousState) =>
        updateState(previousState)
        true

      case None =>
        false

  def redo(): Boolean =
    undoManager.redo() match
      case Some(nextState) =>
        updateState(nextState)
        true

      case None =>
        false

  def completeQuest(questId: String): Unit =
    execute(GameCommand.CompleteQuest(questId))

  def damagePlayer(amount: Int): Unit =
    execute(GameCommand.DamagePlayer(amount))

  def healPlayer(amount: Int): Unit =
    execute(GameCommand.HealPlayer(amount))

  def isGameOver: Boolean =
    GameLogic.isGameOver(gameState)

  private def updateState(newState: GameState): Unit =
    gameState = newState
    observers.foreach(_.onGameStateChanged(gameState))
