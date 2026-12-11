package campusclash.controller

import campusclash.model.*

trait GamePort:

  def state: GameState

  def buildings: Seq[Building]

  def currentBuilding: Option[Building]

  def currentRoom: Option[Room]

  def addObserver(observer: GameObserver): Unit

  def removeObserver(observer: GameObserver): Unit

  def enterBuilding(buildingId: String): Boolean

  def enterRoom(roomId: String): Boolean

  def leaveBuilding(): Unit

  def moveTo(position: MapPosition): Unit

  def resetToSpawn(): Unit

  def execute(command: GameCommand): Boolean

  def nextUndo: Option[String]

  def nextRedo: Option[String]

  def undo(): Boolean

  def redo(): Boolean

  def completeQuest(questId: String): Unit

  def damagePlayer(amount: Int): Unit

  def healPlayer(amount: Int): Unit

  def isGameOver: Boolean