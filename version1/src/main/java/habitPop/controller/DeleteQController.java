package habitPop.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.stage.Stage;

public class DeleteQController {

    private boolean confirmed = false;

    @FXML
    private Button confirmButton;

    @FXML
    private Button cancelButton;

    @FXML
    private void confirm() {
        confirmed = true;
        close(confirmButton);
    }

    @FXML
    private void cancel() {
        confirmed = false;
        close(cancelButton);
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    private void close(Button button) {
        Stage stage =
                (Stage) button.getScene().getWindow();

        stage.close();
    }
}