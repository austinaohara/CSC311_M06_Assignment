package edu.farmingdale.csc311_m06_assignment;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Launches the registration form application and swaps between JavaFX scenes.
 *
 * @author Austin
 * @throws IOException if an FXML resource cannot be loaded
 * @since 1.0
 */
public class RegistrationApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        Scene scene = new Scene(loadView("registration-view.fxml"));
        stage.setTitle("Student Registration");
        stage.setMinWidth(900);
        stage.setMinHeight(640);
        stage.setScene(scene);
        stage.show();
    }

    public static void switchScene(Stage stage, String fxmlFile) throws IOException {
        Scene scene = new Scene(loadView(fxmlFile));
        stage.setScene(scene);
    }

    private static Parent loadView(String fxmlFile) throws IOException {
        FXMLLoader loader = new FXMLLoader(RegistrationApplication.class.getResource(fxmlFile));
        return loader.load();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
