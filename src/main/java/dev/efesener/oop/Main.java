package dev.efesener.oop;

import java.io.IOException;
import java.nio.file.*;
import java.security.GeneralSecurityException;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public final class Main extends Application {
    private final Path data = Path.of("data");
    private final Account account = new Account(data.resolve("account.txt"));
    private Stage stage;

    public static void main(String[] args) { launch(args); }

    @Override public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Gym Manager");
        stage.setMinWidth(760);
        stage.setMinHeight(520);
        stage.setScene(new Scene(new StackPane(), 1180, 700));
        stage.getScene().getStylesheets().add(Main.class.getResource("/gym.css").toExternalForm());
        login();
        stage.show();
    }

    private void login() {
        boolean setup = account.needsSetup();
        var heading = new Label(setup ? "Create administrator" : "Sign in");
        heading.getStyleClass().add("title");
        var name = new TextField();
        name.setPromptText("Username");
        var password = new PasswordField();
        password.setPromptText(setup ? "Password · at least 8 characters" : "Password");
        var message = new Label();
        message.setWrapText(true);
        message.getStyleClass().add("error");
        var submit = new Button(setup ? "Create account" : "Sign in");
        submit.setDefaultButton(true);
        submit.setMaxWidth(Double.MAX_VALUE);
        submit.setOnAction(event -> {
            try {
                Files.createDirectories(data);
                if (setup) {
                    account.create(name.getText().strip(), password.getText());
                    login();
                    return;
                }
                if (!account.matches(name.getText().strip(), password.getText())) {
                    message.setText("Incorrect username or password.");
                    password.clear();
                    return;
                }
                var directory = new FileDirectory(data.resolve("gym.dat"));
                stage.getScene().setRoot(new Dashboard(directory, this::login).view());
            } catch (IOException | GeneralSecurityException | IllegalArgumentException ex) {
                message.setText(ex.getMessage());
            }
        });
        var card = new VBox(14, new Label("GYM MANAGER"), heading, name, password, submit, message);
        card.getStyleClass().add("card");
        card.setMaxSize(360, Region.USE_PREF_SIZE);
        card.setAlignment(Pos.CENTER_LEFT);
        stage.getScene().setRoot(new StackPane(card));
    }
}
