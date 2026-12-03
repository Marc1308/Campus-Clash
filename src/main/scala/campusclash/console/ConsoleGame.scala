package campusclash.console

import campusclash.controller.{GameCommand, GameController, GameObserver}
import campusclash.controller.GameCommand.{EnterBuilding, EnterRoom, LeaveBuilding}
import campusclash.model.*

import scala.annotation.tailrec
import scala.io.StdIn.readLine

final class ConsoleGame(controller: GameController) extends GameObserver:

  private sealed trait ConsoleScreen:
    def render(): Unit
    def navigationFor(input: String): Option[GameCommand]

  private final class CommonActionsScreen(screen: ConsoleScreen) extends ConsoleScreen:
    override def render(): Unit =
      screen.render()
      println("s - Show status")
      println(s"u - Undo: ${controller.nextUndo.getOrElse("No action available")}")
      println(s"r - Redo: ${controller.nextRedo.getOrElse("No action available")}")
      println("0 - End game")


    override def navigationFor(input: String): Option[GameCommand] =
      screen.navigationFor(input)

  private object CampusScreen extends ConsoleScreen:
    override def render(): Unit = showCampus()

    override def navigationFor(input: String): Option[GameCommand] =
      selectByNumber(input, controller.buildings).map(building => EnterBuilding(building.id))

  private final class BuildingScreen(building: Building) extends ConsoleScreen:
    override def render(): Unit =
      showBuildingInfo(building)
      controller.currentRoom.foreach(showRoomInfo)
      showBuildingMenu(building)

    override def navigationFor(input: String): Option[GameCommand] =
      input match
        case "b" => Some(LeaveBuilding)
        case number => selectByNumber(number, building.rooms).map(room => EnterRoom(room.id))

  def start(): Unit =
    start(event => event())

  def start(dispatch: (() => Unit) => Unit): Unit =
    dispatch(() => {
      lastRenderedState = None
      controller.addObserver(this)
    })
    try inputLoop(dispatch)
    finally dispatch(() => controller.removeObserver(this))

  private var lastRenderedState: Option[GameState] = None

  override def onGameStateChanged(state: GameState): Unit =
    val consoleState = state.copy(mapPosition = None)

    if !lastRenderedState.contains(consoleState) then
      currentScreen.render()
      lastRenderedState = Some(consoleState)

  private def currentScreen: ConsoleScreen =
    val screen = controller.currentBuilding match
      case None => CampusScreen
      case Some(building) => new BuildingScreen(building)

    new CommonActionsScreen(screen)

  @tailrec
  def inputLoop(dispatch: (() => Unit) => Unit): Unit =
    Option(readLine("> ")) match
      case Some(input) if input != "0" =>
        dispatch(() => handleInput(input))
        inputLoop(dispatch)
      case _ =>
        println("Game ended.")

  def handleInput(input: String): Unit =
    input match
      case "s" =>
        showStatus(controller.state.player)
        currentScreen.render()
      case "u" =>
        if !controller.undo() then
          println("Nothing to undo.")
      case "r" =>
        if !controller.redo() then
          println("Nothing to redo.")
      case selection =>
        if !currentScreen.navigationFor(selection).exists(controller.execute) then
          println("Invalid input.")

  private def selectByNumber[A](input: String, values: Seq[A]): Option[A] =
    input.toIntOption
      .filter(index => index >= 1 && index <= values.size)
      .map(index => values(index - 1))

  private def showCampus(): Unit =
    println()
    println("=== Campus Clash ===")
    println("Location: Campus")
    println()
    println("Buildings:")
    controller.buildings.zipWithIndex.foreach { case (building, index) =>
      println(s"${index + 1} - ${building.name}")
    }

  private def showBuildingInfo(building: Building): Unit =
    println()
    println(s"=== ${building.name} ===")
    println(building.description)

  private def showRoomInfo(room: Room): Unit =
    println()
    println(s"Room: ${room.name}")
    println(room.description)

    if room.quests.nonEmpty then
      println("Quests:")
      room.quests.foreach { quest =>
        println(s"- ${quest.title}: ${quest.description}")
        println(s"  Condition: ${quest.condition}")
      }

  private def showBuildingMenu(building: Building): Unit =
    println()
    println("Rooms:")
    building.rooms.zipWithIndex.foreach { case (room, index) =>
      println(s"${index + 1} - ${room.name}")
    }
    println("b - Leave building")

  private def showStatus(player: Player): Unit =
    println()
    println("=== Status ===")
    println(s"Name:  ${player.name}")
    println(s"HP:    ${player.health}/${player.maxHealth}")
    println(s"Level: ${player.level}")
