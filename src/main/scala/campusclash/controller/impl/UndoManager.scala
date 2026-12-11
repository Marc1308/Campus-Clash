package campusclash.controller.impl

import campusclash.controller.GameCommand
import campusclash.model.GameState

final class UndoManager:

  private case class HistoryEntry(
                                   command: GameCommand,
                                   previousState: GameState,
                                   result: GameCommand.Result
                                 )

  private var undoStack: List[HistoryEntry] = Nil
  private var redoStack: List[HistoryEntry] = Nil

  private[controller] def execute(
               command: GameCommand,
               currentState: GameState,
               result: GameCommand.Result
             ): Unit =
    val entry = HistoryEntry(command, currentState, result)

    undoStack = entry :: undoStack
    redoStack = Nil

  def undo(): Option[GameState] =
    undoStack match
      case Nil =>
        None

      case head :: tail =>
        undoStack = tail
        redoStack = head :: redoStack
        Some(head.command.undoStep(head.previousState))

  def redo(): Option[GameState] =
    redoStack match
      case Nil =>
        None

      case head :: tail =>
        redoStack = tail
        undoStack = head :: undoStack
        Some(head.command.redoStep(head.result.state))

  def nextUndo: Option[String] =
    undoStack.headOption.map(_.result.description)

  def nextRedo: Option[String] =
    redoStack.headOption.map(_.result.description)

  def canUndo: Boolean =
    undoStack.nonEmpty

  def canRedo: Boolean =
    redoStack.nonEmpty
