package campusclash.console

import campusclash.controller.GamePort
import org.scalamock.scalatest.MockFactory
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class ConsoleGameComponentSpec
  extends AnyWordSpec
    with Matchers
    with MockFactory:

  "ConsoleGame" should {

    "use the controller port to request an undo" in {
      val gamePort = mock[GamePort]

      (gamePort.undo _).expects().returning(false)

      val console = new ConsoleGame(gamePort)

      noException should be thrownBy console.handleInput("u")
    }
    "use the controller port to request a redo" in {
      val gamePort = mock[GamePort]

      (gamePort.redo _).expects().returning(false)

      val console = new ConsoleGame(gamePort)

      noException should be thrownBy console.handleInput("r")
    }
  }