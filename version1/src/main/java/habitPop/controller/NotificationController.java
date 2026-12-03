package habitPop.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class NotificationController {

    @FXML
    private Label habitNameText;

    public void setHabitName(String name) {
        habitNameText.setText(name + " was completed!");
    }

    private Runnable undoAction;

    public void setUndoAction(Runnable undoAction) {
        this.undoAction = undoAction;
    }

    @FXML
    private void handleUndo() {
        if (undoAction != null) {
            undoAction.run();
        }
    }
}