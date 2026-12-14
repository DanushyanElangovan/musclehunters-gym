package com.musclehunters.gym.ui.dialogs;

import com.musclehunters.gym.dao.TrainerDao;
import com.musclehunters.gym.model.Trainer;
import com.musclehunters.gym.ui.Ui;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.GridLayout;
import java.awt.Window;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Create or edit a coaching staff record. */
public class TrainerDialog extends FormDialog {

    private final TrainerDao trainerDao = new TrainerDao();
    private final Trainer existing;

    private final JTextField name = Ui.field();
    private final JTextField specialty = Ui.field();
    private final JTextField phone = Ui.field();
    private final JTextField email = Ui.field();
    private final JTextField salary = Ui.field("0");
    private final JTextField joinedOn = Ui.field(LocalDate.now().toString());
    private final JComboBox<String> status = Ui.combo(new String[]{"ACTIVE", "INACTIVE"});

    public TrainerDialog(Window owner, Trainer trainer) {
        super(owner, trainer == null ? "New trainer" : "Edit trainer", "Team",
                trainer == null ? "Add a coach or staff member to the team."
                        : "Update the coach's details or employment status.");
        this.existing = trainer;
        build();
    }

    private void build() {
        JPanel grid = Ui.panel(Ui.BG);
        grid.setOpaque(false);
        grid.setLayout(new GridLayout(0, 2, 18, 14));
        grid.add(Ui.fieldGroup("Full name", name));
        grid.add(Ui.fieldGroup("Specialty", specialty));
        grid.add(Ui.fieldGroup("Phone", phone));
        grid.add(Ui.fieldGroup("Email", email));
        grid.add(Ui.fieldGroup("Monthly salary (" + Ui.currency + ")", salary));
        grid.add(Ui.fieldGroup("Joined on (yyyy-MM-dd)", joinedOn));
        grid.add(Ui.fieldGroup("Status", status));
        setForm(grid);

        JButton cancel = Ui.secondary("Cancel", this::dispose);
        JButton save = Ui.primary(existing == null ? "Add trainer" : "Save changes", this::save);
        JPanel footer = Ui.panel(Ui.BG);
        footer.setOpaque(false);
        footer.setLayout(new BoxLayout(footer, BoxLayout.X_AXIS));
        footer.setBorder(new EmptyBorder(20, 0, 0, 0));
        footer.add(Box.createHorizontalGlue());
        footer.add(cancel);
        footer.add(Box.createHorizontalStrut(10));
        footer.add(save);
        setFooter(footer);

        if (existing != null) {
            name.setText(existing.name());
            specialty.setText(existing.specialty());
            phone.setText(existing.phone());
            email.setText(existing.email());
            salary.setText(String.format("%.2f", existing.salary()));
            joinedOn.setText(existing.joinedOn() == null ? "" : existing.joinedOn().toString());
            status.setSelectedItem(existing.active() ? "ACTIVE" : "INACTIVE");
        }
        present(620, 480);
    }

    private void save() {
        try {
            if (name.getText().trim().isEmpty()) {
                showError("The trainer's name is required.");
                return;
            }
            double pay;
            try {
                pay = Double.parseDouble(salary.getText().trim().replace(",", ""));
            } catch (NumberFormatException e) {
                showError("Salary must be a number.");
                return;
            }
            LocalDate joined = null;
            if (!joinedOn.getText().trim().isEmpty()) {
                joined = LocalDate.parse(joinedOn.getText().trim());
            }
            Trainer trainer = new Trainer(
                    existing == null ? 0 : existing.id(),
                    name.getText(),
                    specialty.getText().trim(),
                    phone.getText().trim(),
                    email.getText().trim(),
                    pay,
                    joined,
                    (String) status.getSelectedItem());
            if (existing == null) {
                trainerDao.insert(trainer);
            } else {
                trainerDao.update(trainer);
            }
            finish();
        } catch (DateTimeParseException e) {
            showError("The joining date must look like 2026-12-08.");
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }
}
