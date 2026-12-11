package campusclash.controller

import campusclash.controller.impl.UndoManager
import campusclash.model.{GameState, Player}
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class UndoManagerSpec extends AnyWordSpec with Matchers:

  private val state1 =
    GameState(Player("Student", 100, 100, 1), None, None, Set.empty)

  private val state2 =
    GameState(Player("Student", 90, 100, 1), None, None, Set.empty)

  private val state3 =
    GameState(Player("Student", 80, 100, 1), None, None, Set.empty)

  private val take10Damage = GameCommand.DamagePlayer(10)
  private val take20Damage = GameCommand.DamagePlayer(20)
  private val result2 = GameCommand.Result(state2, "Take damage (10 HP)")
  private val result3 = GameCommand.Result(state3, "Take damage (10 HP)")

  "UndoManager" should {

    "return None when undo stack is empty" in {
      val manager = new UndoManager

      manager.undo() shouldBe None
      manager.nextUndo shouldBe None
      manager.canUndo shouldBe false
    }

    "return None when redo stack is empty" in {
      val manager = new UndoManager

      manager.redo() shouldBe None
      manager.nextRedo shouldBe None
      manager.canRedo shouldBe false
    }

    "store an executed command" in {
      val manager = new UndoManager

      manager.execute(take10Damage, state1, result2)

      manager.canUndo shouldBe true
      manager.canRedo shouldBe false
      manager.nextUndo shouldBe Some("Take damage (10 HP)")
    }

    "undo an executed command" in {
      val manager = new UndoManager

      manager.execute(take10Damage, state1, result2)

      manager.undo() shouldBe Some(state1)
      manager.canUndo shouldBe false
      manager.canRedo shouldBe true
    }

    "redo an undone command" in {
      val manager = new UndoManager

      manager.execute(take10Damage, state1, result2)
      manager.undo()

      manager.nextRedo shouldBe Some("Take damage (10 HP)")
      manager.redo() shouldBe Some(state2)
      manager.canUndo shouldBe true
      manager.canRedo shouldBe false
    }

    "undo multiple commands in reverse order" in {
      val manager = new UndoManager

      manager.execute(take10Damage, state1, result2)
      manager.execute(take10Damage, state2, result3)

      manager.undo() shouldBe Some(state2)
      manager.undo() shouldBe Some(state1)
    }

    "clear redo history after a new command" in {
      val manager = new UndoManager

      manager.execute(take10Damage, state1, result2)
      manager.undo()

      manager.canRedo shouldBe true

      manager.execute(take20Damage, state1, GameCommand.Result(state3, "Take damage (20 HP)"))

      manager.canRedo shouldBe false
      manager.nextRedo shouldBe None
    }
  }
