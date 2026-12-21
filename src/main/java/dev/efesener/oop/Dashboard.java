package dev.efesener.oop;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;

public final class Dashboard {
    private Directory directory;
    private final Map<UUID, Trainer> trainersById = new LinkedHashMap<>();
    private final Map<UUID, Integer> memberCounts = new HashMap<>();

    @FXML private Label summary;
    @FXML private TextField memberQuery;
    @FXML private TextField trainerQuery;
    @FXML private TableView<Member> members;
    @FXML private TableView<Trainer> trainers;
    @FXML private Button editMemberButton, deleteMemberButton;
    @FXML private Button editTrainerButton, deleteTrainerButton;

    @FXML private TableColumn<Member, String> memberName, memberPhone, assignedTrainer;
    @FXML private TableColumn<Member, String> plan, start, lastDay, status;
    @FXML private TableColumn<Member, String> fee, paid, due;
    @FXML private TableColumn<Trainer, String> trainerName, trainerPhone, assignedMembers;

    @FXML
    private void initialize() {
        column(memberName, Person::getName);
        column(memberPhone, Person::getPhone);
        column(assignedTrainer, member -> member.getTrainerId() == null
                ? "Unassigned" : trainersById.get(member.getTrainerId()).getName());
        column(plan, member -> member.getPlan().toString());
        column(start, member -> member.getStart().toString());
        column(lastDay, member -> member.getEnd().toString());
        column(status, member -> member.status(LocalDate.now()));
        column(fee, member -> money(member.getPlan().price()));
        column(paid, member -> money(member.getPaid()));
        column(due, member -> money(member.balance()));
        column(trainerName, Person::getName);
        column(trainerPhone, Person::getPhone);
        column(assignedMembers, trainer -> memberCounts.getOrDefault(trainer.getId(), 0).toString());

        var noMember = members.getSelectionModel().selectedItemProperty().isNull();
        editMemberButton.disableProperty().bind(noMember);
        deleteMemberButton.disableProperty().bind(noMember);
        var noTrainer = trainers.getSelectionModel().selectedItemProperty().isNull();
        editTrainerButton.disableProperty().bind(noTrainer);
        deleteTrainerButton.disableProperty().bind(noTrainer);
    }

    void setDirectory(Directory directory) {
        this.directory = directory;
        memberQuery.textProperty().addListener((obs, before, after) -> filter());
        trainerQuery.textProperty().addListener((obs, before, after) -> filter());
        refresh();
    }

    private <T> void column(TableColumn<T, String> column, Function<T, String> value) {
        column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(value.apply(cell.getValue())));
    }

    static String money(BigDecimal amount) {
        return amount.setScale(2).toPlainString();
    }

    private void refresh() {
        trainersById.clear();
        for (Trainer trainer : directory.search(Trainer.class, "")) {
            trainersById.put(trainer.getId(), trainer);
        }

        // Search only affects the visible rows. Count all members here.
        memberCounts.clear();
        List<Member> all = directory.search(Member.class, "");
        LocalDate today = LocalDate.now();
        int active = 0;
        BigDecimal due = BigDecimal.ZERO;
        for (Member member : all) {
            if (member.isActive(today)) {
                active++;
            }
            due = due.add(member.balance());

            UUID trainerId = member.getTrainerId();
            if (trainerId != null) {
                int count = memberCounts.getOrDefault(trainerId, 0);
                memberCounts.put(trainerId, count + 1);
            }
        }
        summary.setText("Members   " + all.size() + "       Active   " + active + "       Trainers   "
                + trainersById.size() + "       Outstanding   " + money(due) + " TRY       •       All amounts in TRY");
        filter();
        members.refresh();
        trainers.refresh();
    }

    private void filter() {
        members.getItems().setAll(directory.search(Member.class, memberQuery.getText()));
        trainers.getItems().setAll(directory.search(Trainer.class, trainerQuery.getText()));
    }

    @FXML private void addMember() { edit(null, true); }
    @FXML private void addTrainer() { edit(null, false); }
    @FXML private void editMember() { edit(members.getSelectionModel().getSelectedItem(), true); }
    @FXML private void editTrainer() { edit(trainers.getSelectionModel().getSelectedItem(), false); }
    @FXML private void deleteMember() { delete(members.getSelectionModel().getSelectedItem()); }
    @FXML private void deleteTrainer() { delete(trainers.getSelectionModel().getSelectedItem()); }

    private void edit(Person person, boolean isMember) {
        try {
            var loader = new FXMLLoader(getClass().getResource("/person-form.fxml"));
            var dialog = new Dialog<ButtonType>();
            dialog.setDialogPane(loader.load());
            dialog.initOwner(summary.getScene().getWindow());
            dialog.setTitle((person == null ? "Add " : "Edit ") + (isMember ? "member" : "trainer"));

            PersonForm form = loader.getController();
            form.configure(dialog.getDialogPane(), person, isMember, trainersById, directory);
            if (dialog.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                refresh();
            }
        } catch (IOException ex) {
            new Alert(Alert.AlertType.ERROR, "Could not open the form. " + ex.getMessage()).showAndWait();
        }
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
