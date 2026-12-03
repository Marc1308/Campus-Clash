package campusclash.gui

import campusclash.model.GameState
import java.awt.event.ActionEvent
import javax.swing.{AbstractAction, JComponent, KeyStroke}
import scala.swing.{Action, BorderPanel, Button, MainFrame, FlowPanel}

class GameWindow(mapPanel: MapPanel) extends MainFrame:
  title = "Campus Clash"
  val leaveBuildingButton = new Button("Leave building")

  val resetButton = new Button("Reset (R)")

  val buttons = new FlowPanel:
    contents += leaveBuildingButton
    contents += resetButton

  contents = new BorderPanel:
    layout(mapPanel) = BorderPanel.Position.Center
    layout(buttons) = BorderPanel.Position.South

  val rootPane = peer.getRootPane

  def bindKey(key: String, onMove: () => Unit): Unit =
    rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
      .put(KeyStroke.getKeyStroke(key), key)

    rootPane.getActionMap.put(key, new AbstractAction:
      override def actionPerformed(event: ActionEvent): Unit =
        onMove()
    )

  def setResetAction(onReset: () => Unit): Unit =
    resetButton.action = Action("Reset (R)") {
      onReset()
    }
    bindKey("R", onReset)

  def setLeaveBuildingAction(onLeaveBuilding: () => Unit): Unit =
    leaveBuildingButton.action = Action("Leave building") {
      onLeaveBuilding()
    }
    

  def showState(state: GameState): Unit =
    val location = state.currentRoomId.orElse(state.currentBuildingId).getOrElse("Campus")
    title = s"Campus Clash - $location"
    leaveBuildingButton.enabled = state.currentBuildingId.isDefined
    mapPanel.showState(state)

  def showWindow(): Unit =
    pack()
    centerOnScreen()
    visible = true
