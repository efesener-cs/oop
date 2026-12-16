package dev.efesener.oop;

import dev.efesener.oop.Database.DBManager;
import dev.efesener.oop.Database.Database;
import javafx.application.Application;
import javafx.stage.Stage;

public final class Main extends Application {
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        var view = new UserDirectory(new DBManager(new Database("oop.env")));
        stage.setTitle("User Directory");
        stage.setScene(view.createScene());
        stage.show();
        view.reload();
    }
}
