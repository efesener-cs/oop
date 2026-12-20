package dev.efesener.oop;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import javafx.event.ActionEvent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

final class PersonForm extends Dialog<ButtonType> {
    private final TextField name = new TextField();
    private final TextField phone = new TextField();
    private final ComboBox<Plan> plan = new ComboBox<>();
    private final DatePicker start = new DatePicker(LocalDate.now());
    private final TextField paid = new TextField("0");
    private final ComboBox<Trainer> trainer = new ComboBox<>();
    private final Label terms = new Label();
    private final Label error = new Label();

    PersonForm(Person existing, boolean isMember, Map<UUID, Trainer> trainers, Directory directory) {
        setTitle((existing == null ? "Add " : "Edit ") + (isMember ? "member" : "trainer"));
        if (existing != null) {
            name.setText(existing.getName());
            phone.setText(existing.getPhone());
        }
        var grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(12);
        grid.addRow(0, new Label("Full name"), name);
        grid.addRow(1, new Label("Phone"), phone);
        if (isMember) {
            plan.getItems().setAll(Plan.values());
            plan.setValue(Plan.MONTHLY);
            trainer.getItems().addAll(trainers.values());
            trainer.setPromptText("Unassigned");
            var clear = new Button("Unassign");
            clear.setOnAction(e -> trainer.setValue(null));
            start.setEditable(false);
            if (existing instanceof Member member) {
                plan.setValue(member.getPlan());
                start.setValue(member.getStart());
                paid.setText(member.getPaid().toPlainString());
                trainer.setValue(trainers.get(member.getTrainerId()));
            }
            plan.setOnAction(e -> updateTerms());
            start.setOnAction(e -> updateTerms());
            updateTerms();
            grid.addRow(2, new Label("Trainer"), new HBox(6, trainer, clear));
            grid.addRow(3, new Label("Plan"), plan);
            grid.addRow(4, new Label("Start date"), start);
            grid.addRow(5, new Label("Terms"), terms);
            grid.addRow(6, new Label("Total paid (TRY)"), paid);
        }
        error.setStyle("-fx-text-fill: #ac3030;");
        error.setWrapText(true);
        error.setMaxWidth(390);
        getDialogPane().setContent(new VBox(12, grid, error));
        getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, ButtonType.OK);
        var save = (Button) getDialogPane().lookupButton(ButtonType.OK);
        save.setText("Save");
        save.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                UUID id = existing == null ? UUID.randomUUID() : existing.getId();
                Person record = isMember
                        ? new Member(id, name.getText(), phone.getText(), plan.getValue(), start.getValue(),
                                payment(), trainer.getValue() == null ? null : trainer.getValue().getId())
                        : new Trainer(id, name.getText(), phone.getText());
                directory.save(record);
            } catch (IllegalArgumentException | IOException ex) {
                event.consume();
                error.setText(ex.getMessage());
                getDialogPane().getScene().getWindow().sizeToScene();
            }
        });
    }

    private BigDecimal payment() {
        String value = paid.getText().strip().replace(',', '.');
        if (!value.matches("[0-9]+([.][0-9]{1,2})?"))
            throw new IllegalArgumentException("Enter a payment such as 250.00.");
        return new BigDecimal(value);
    }

    private void updateTerms() {
        var date = start.getValue();
        if (date == null || date.getYear() < 1 || date.getYear() > 9998) {
            terms.setText("Choose a valid start date.");
            return;
        }
        terms.setText(Dashboard.money(plan.getValue().price()) + " TRY · through "
                + plan.getValue().endsOn(date));
    }
}
