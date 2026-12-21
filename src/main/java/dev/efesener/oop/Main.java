package dev.efesener.oop;

import java.io.IOException;
import java.nio.file.Path;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public final class Main extends Application {
    public static void main(String[] args) { launch(args); }

    @Override public void start(Stage stage) {
        try {
            var directory = new FileDirectory(Path.of("data", "gym.txt"));
            var loader = new FXMLLoader(Main.class.getResource("/dashboard.fxml"));
            Parent root = loader.load();
            Dashboard dashboard = loader.getController();
            dashboard.setDirectory(directory);
            var scene = new Scene(root, 1180, 700);
            stage.setTitle("Gym Manager");
            stage.setMinWidth(760);
            stage.setMinHeight(520);
            stage.setScene(scene);
            stage.show();
        } catch (IOException ex) {
            var alert = new Alert(Alert.AlertType.ERROR, ex.getMessage());
            alert.setHeaderText("Could not start Gym Manager");
            alert.showAndWait();
            javafx.application.Platform.exit();
        }
    }
}
