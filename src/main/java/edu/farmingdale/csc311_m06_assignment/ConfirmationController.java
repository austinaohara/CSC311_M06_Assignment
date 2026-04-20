package edu.farmingdale.csc311_m06_assignment;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.stage.Stage;

import java.io.IOException;

public class ConfirmationController {

    @FXML
    private Button backButton;

    @FXML
    private void handleBackToForm() throws IOException {
        Stage stage = (Stage) backButton.getScene().getWindow();
        RegistrationApplication.switchScene(stage, "registration-view.fxml");
    }
}
