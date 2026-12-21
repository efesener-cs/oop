package dev.efesener.oop;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public final class PersonForm {
    @FXML private TextField name, phone, paid;
    @FXML private GridPane memberFields;
    @FXML private ComboBox<Plan> plan;
    @FXML private DatePicker start;
    @FXML private ComboBox<Trainer> trainer;
    @FXML private Label terms, error;

    @FXML
    private void unassign() {
        trainer.setValue(null);
    }

    void configure(DialogPane pane, Person existing, boolean isMember,
                   Map<UUID, Trainer> trainers, Directory directory) {
        memberFields.setVisible(isMember);
        memberFields.setManaged(isMember);
        if (existing != null) {
            name.setText(existing.getName());
            phone.setText(existing.getPhone());
        }
        if (isMember) {
            plan.getItems().setAll(Plan.values());
            plan.setValue(Plan.MONTHLY);
            trainer.getItems().addAll(trainers.values());
            start.setValue(LocalDate.now());
            if (existing instanceof Member member) {
                plan.setValue(member.getPlan());
                start.setValue(member.getStart());
                paid.setText(member.getPaid().toPlainString());
                trainer.setValue(trainers.get(member.getTrainerId()));
            }
            plan.setOnAction(e -> updateTerms());
            start.setOnAction(e -> updateTerms());
            updateTerms();
        }
        var save = (Button) pane.lookupButton(ButtonType.OK);
        save.setText("Save");
        save.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                UUID id = existing == null ? UUID.randomUUID() : existing.getId();
                directory.save(createPerson(id, isMember));
            } catch (IllegalArgumentException | IOException ex) {
                event.consume();
                error.setText(ex.getMessage());
                pane.getScene().getWindow().sizeToScene();
            }
        });
    }

    private Person createPerson(UUID id, boolean isMember) {
        if (!isMember) {
            return new Trainer(id, name.getText(), phone.getText());
        }

        Trainer selectedTrainer = trainer.getValue();
        UUID trainerId = selectedTrainer == null ? null : selectedTrainer.getId();
        return new Member(id, name.getText(), phone.getText(), plan.getValue(),
                start.getValue(), payment(), trainerId);
    }

    private BigDecimal payment() {
        String value = paid.getText().strip().replace(',', '.');
        if (!value.matches("[0-9]+([.][0-9]{1,2})?"))
            throw new IllegalArgumentException("Enter a payment such as 250.00.");
        // Parse the text directly so an amount like 0.10 stays exact.
        return new BigDecimal(value);
    }

    private void updateTerms() {
        var date = start.getValue();
        if (!Member.isValidStartDate(date)) {
            terms.setText("Choose a valid start date.");
            return;
        }
        terms.setText(Dashboard.money(plan.getValue().price()) + " TRY · through "
                + plan.getValue().endsOn(date));
    }
}
