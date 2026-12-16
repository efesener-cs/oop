package dev.efesener.oop;

import java.sql.SQLException;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

import dev.efesener.oop.Subscription.SubscriptionTier;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import java.util.Locale;

import dev.efesener.oop.User.SearchField;
import dev.efesener.oop.User.User;
import dev.efesener.oop.User.UserRepository;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

final class UserDirectory {
    private final UserRepository repository;
    private final ObservableList<User> users = FXCollections.observableArrayList();
    private final FilteredList<User> visibleUsers = new FilteredList<>(users);
    private final TextField search = new TextField();
    private final ComboBox<SearchField> searchField = new ComboBox<>();
    private final Button refresh = new Button("Refresh");
    private final Label status = new Label();
    private final Label count = new Label();
    private final TableView<User> table = new TableView<>(visibleUsers);
    private final SimpleBooleanProperty busy = new SimpleBooleanProperty(false);

    UserDirectory(UserRepository repository) {
        this.repository = repository;
    }

    Scene createScene() {
        var id = new TableColumn<User, String>("ID");
        id.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().id()));
        var username = new TableColumn<User, String>("Username");
        username.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().username()));
        var plan = new TableColumn<User, String>("Plan");
        plan.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                cell.getValue().subscription().terms().name()));
        var price = new TableColumn<User, String>("USD / month");
        price.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                Integer.toString(cell.getValue().subscription().terms().monthlyPriceUsd())));
        var projectLimit = new TableColumn<User, String>("Project limit");
        projectLimit.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                Integer.toString(cell.getValue().subscription().terms().Limit())));
        id.setSortable(false);
        username.setSortable(false);
        plan.setSortable(false);
        price.setSortable(false);
        projectLimit.setSortable(false);
        table.getColumns().add(id);
        table.getColumns().add(username);
        table.getColumns().add(plan);
        table.getColumns().add(price);
        table.getColumns().add(projectLimit);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("No users to display"));

        searchField.getItems().setAll(SearchField.values());
        searchField.setValue(SearchField.USERNAME);
        searchField.setAccessibleText("Search field");
        search.setPromptText("Search users");
        search.textProperty().addListener((property, oldValue, newValue) -> filter());
        searchField.valueProperty().addListener((property, oldValue, newValue) -> filter());
        refresh.setOnAction(event -> reload());
        var add = new Button("Add user");
        var edit = new Button("Edit");
        var delete = new Button("Delete");
        var noSelection = table.getSelectionModel().selectedItemProperty().isNull();
        add.disableProperty().bind(busy);
        refresh.disableProperty().bind(busy);
        edit.disableProperty().bind(busy.or(noSelection));
        delete.disableProperty().bind(busy.or(noSelection));
        add.setOnAction(event -> editUser(null));
        edit.setOnAction(event -> editUser(table.getSelectionModel().getSelectedItem()));
        delete.setOnAction(event -> deleteSelectedUser());

        filter();
        var toolbar = new HBox(8, searchField, search, refresh);
        HBox.setHgrow(search, Priority.ALWAYS);
        var content = new VBox(10, toolbar, new HBox(8, add, edit, delete), table, new HBox(12, count, status));
        VBox.setVgrow(table, Priority.ALWAYS);
        content.setPadding(new Insets(16));
        return new Scene(content, 640, 420);
    }

    private void filter() {
        SearchField field = searchField.getValue();
        String query = search.getText().strip().toLowerCase(Locale.ROOT);
        visibleUsers.setPredicate(user -> field.matches(user, query));
        updateCount();
    }

    private void updateCount() {
        count.setText("%d of %d users".formatted(visibleUsers.size(), users.size()));
    }

    void reload() {
        runDatabaseTask("Loading users…", "Could not load users", repository::findAll, loaded -> {
            users.setAll(loaded);
            status.setText("");
        });
    }

    private void editUser(User existing) {
        var dialog = new Dialog<UserInput>();
        dialog.initOwner(table.getScene().getWindow());
        dialog.setTitle(existing == null ? "Add user" : "Edit user");

        var username = new TextField(existing == null ? "" : existing.username());
        var tier = new ComboBox<>(FXCollections.observableArrayList(SubscriptionTier.values()));
        tier.setValue(existing == null ? SubscriptionTier.BASE : existing.tier());
        var usernameLabel = new Label("Username");
        usernameLabel.setLabelFor(username);
        var tierLabel = new Label("Subscription plan");
        tierLabel.setLabelFor(tier);

        var form = new VBox(8, usernameLabel, username, tierLabel, tier);
        form.setPadding(new Insets(12));
        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().lookupButton(ButtonType.OK).disableProperty().bind(
                Bindings.createBooleanBinding(
                        () -> username.getText().isBlank() || tier.getValue() == null,
                        username.textProperty(), tier.valueProperty()));
        dialog.setResultConverter(button -> button == ButtonType.OK
                ? new UserInput(username.getText().strip(), tier.getValue()) : null);
        dialog.showAndWait().ifPresent(input -> saveUser(existing, input));
    }

    private void saveUser(User existing, UserInput input) {
        runDatabaseTask("Saving user…", "Could not save user", () -> existing == null
                ? repository.create(input.username(), input.tier())
                : repository.update(existing.id(), input.username(), input.tier()), saved -> {
            if (existing == null) {
                users.add(saved);
            } else {
                users.set(users.indexOf(existing), saved);
            }
            table.getSelectionModel().select(saved);
            status.setText("User saved.");
        });
    }

    private void deleteSelectedUser() {
        User user = table.getSelectionModel().getSelectedItem();
        var confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Permanently delete " + user.username() + " (ID " + user.id() + ")?",
                ButtonType.CANCEL, ButtonType.OK);
        confirmation.initOwner(table.getScene().getWindow());
        confirmation.setTitle("Delete user");
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        runDatabaseTask("Deleting user…", "Could not delete user", () -> {
            repository.delete(user.id());
            return user;
        }, deleted -> {
            users.remove(deleted);
            status.setText("User deleted.");
        });
    }

    private <T> void runDatabaseTask(String pending, String failure, Callable<T> operation, Consumer<T> onSuccess) {
        var task = new Task<T>() {
            @Override
            protected T call() throws Exception {
                return operation.call();
            }
        };
        busy.set(true);
        status.setText(pending);
        task.setOnSucceeded(event -> {
            busy.set(false);
            onSuccess.accept(task.getValue());
            updateCount();
        });
        task.setOnFailed(event -> {
            busy.set(false);
            status.setText(failure + ". " + databaseError(task.getException()));
        });
        Thread.ofVirtual().name("user-directory-db").start(task);
    }

    private static String databaseError(Throwable error) {
        if (error instanceof SQLException sqlError) {
            String state = sqlError.getSQLState();
            if (state != null) {
                return switch (state) {
                    case "23505" -> "A record with the same unique value already exists.";
                    case "23503" -> "Related records prevent this change.";
                    case "02000" -> "The user no longer exists. Refresh the list.";
                    case "42P01", "42703" -> "Apply the SQL setup scripts to the application database.";
                    default -> "Check the database connection and schema (SQLSTATE " + state + ").";
                };
            }
        }
        return "Check the database configuration.";
    }

    private record UserInput(String username, SubscriptionTier tier) {}
}
