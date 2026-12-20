package dev.efesener.oop;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

final class Dashboard {
    private final Directory directory;
    private final Runnable logout;
    private final TableView<Member> members = new TableView<>();
    private final TableView<Trainer> trainers = new TableView<>();
    private final TextField memberQuery = new TextField();
    private final TextField trainerQuery = new TextField();
    private final Map<UUID, Trainer> byId = new LinkedHashMap<>();
    private final Label summary = new Label();

    Dashboard(Directory directory, Runnable logout) {
        this.directory = directory;
        this.logout = logout;
    }

    Parent view() {
        var title = new Label("Gym Manager");
        title.getStyleClass().add("title");
        var space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        var signOut = new Button("Sign out");
        signOut.setOnAction(e -> logout.run());
        var header = new HBox(16, title, space, signOut);
        header.setAlignment(Pos.CENTER_LEFT);

        column(members, "Member", 145, Person::getName);
        column(members, "Phone", 120, Person::getPhone);
        column(members, "Trainer", 135, m -> m.getTrainerId() == null
                ? "Unassigned" : byId.get(m.getTrainerId()).getName());
        column(members, "Plan", 90, m -> m.getPlan().toString());
        column(members, "Start", 105, m -> m.getStart().toString());
        column(members, "Last day", 105, m -> m.getEnd().toString());
        column(members, "Status", 90, m -> m.status(LocalDate.now()));
        column(members, "Fee", 90, m -> money(m.getPlan().price()));
        column(members, "Paid", 90, m -> money(m.getPaid()));
        column(members, "Due", 90, m -> money(m.balance()));
        column(trainers, "Trainer", 250, Person::getName);
        column(trainers, "Phone", 200, Person::getPhone);
        column(trainers, "Assigned members", 180, t -> Long.toString(directory.search(Member.class, "")
                .stream().filter(m -> t.getId().equals(m.getTrainerId())).count()));

        var tabs = new TabPane(new Tab("Members", page(members, memberQuery, true)),
                new Tab("Trainers", page(trainers, trainerQuery, false)));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(tabs, Priority.ALWAYS);
        summary.getStyleClass().add("card");
        summary.setMaxWidth(Double.MAX_VALUE);
        summary.setWrapText(true);
        var root = new VBox(16, header, summary, tabs);
        root.getStyleClass().add("dashboard");
        refresh();
        return root;
    }

    static String money(BigDecimal amount) {
        return amount.setScale(2).toPlainString();
    }

    private <T> void column(TableView<T> table, String title, int width, Function<T, String> value) {
        var column = new TableColumn<T, String>(title);
        column.setPrefWidth(width);
        column.setSortable(false);
        column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(value.apply(cell.getValue())));
        table.getColumns().add(column);
    }

    private <T extends Person> VBox page(TableView<T> table, TextField search, boolean isMember) {
        search.setPromptText("Search by name or phone");
        search.textProperty().addListener((obs, before, after) -> filter());
        HBox.setHgrow(search, Priority.ALWAYS);
        var add = new Button(isMember ? "Add member" : "Add trainer");
        var edit = new Button(isMember ? "Edit / payment" : "Edit");
        var delete = new Button("Delete");
        var selection = table.getSelectionModel().selectedItemProperty();
        edit.disableProperty().bind(selection.isNull());
        delete.disableProperty().bind(selection.isNull());
        add.setOnAction(e -> edit(null, isMember));
        edit.setOnAction(e -> edit(selection.get(), isMember));
        delete.setOnAction(e -> delete(selection.get()));
        table.setPlaceholder(new Label("No records to display"));
        VBox.setVgrow(table, Priority.ALWAYS);
        var page = new VBox(12, new HBox(8, search, add, edit, delete), table);
        page.setPadding(new javafx.geometry.Insets(14, 0, 0, 0));
        return page;
    }

    private void refresh() {
        byId.clear();
        for (Trainer t : directory.search(Trainer.class, "")) byId.put(t.getId(), t);
        var all = directory.search(Member.class, "");
        var today = LocalDate.now();
        long active = all.stream().filter(m -> m.status(today).equals("Active")).count();
        BigDecimal due = all.stream().map(Member::balance).reduce(BigDecimal.ZERO, BigDecimal::add);
        summary.setText("Members   " + all.size() + "       Active   " + active + "       Trainers   "
                + byId.size() + "       Outstanding   " + money(due) + " TRY       •       All amounts in TRY");
        filter();
        members.refresh();
        trainers.refresh();
    }

    private void filter() {
        members.getItems().setAll(directory.search(Member.class, memberQuery.getText()));
        trainers.getItems().setAll(directory.search(Trainer.class, trainerQuery.getText()));
    }

    private void edit(Person person, boolean isMember) {
        var form = new PersonForm(person, isMember, byId, directory);
        form.initOwner(summary.getScene().getWindow());
        if (form.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) refresh();
    }

    private void delete(Person person) {
        var confirm = new Alert(Alert.AlertType.CONFIRMATION, "Delete " + person.getName()
                + " and their record?", ButtonType.CANCEL, ButtonType.YES);
        confirm.initOwner(summary.getScene().getWindow());
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.YES) return;
        try {
            directory.delete(person);
            refresh();
        } catch (IOException ex) {
            new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
        }
    }
}
