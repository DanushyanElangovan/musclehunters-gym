package com.musclehunters.gym.ui.dialogs;

import com.musclehunters.gym.dao.PlanDao;
import com.musclehunters.gym.model.Plan;
import com.musclehunters.gym.ui.Ui;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.GridLayout;
import java.awt.Window;

/** Create or edit a membership package. */
public class PlanDialog extends FormDialog {

    private final PlanDao dao = new PlanDao();
    private final Plan existing;

    private final JTextField name = Ui.field();
    private final JTextField duration = Ui.field("30");
    private final JTextField price = Ui.field("0");
    private final JTextField description = Ui.field();

    public PlanDialog(Window owner, Plan plan) {
        super(owner, plan == null ? "New plan" : "Edit plan", "Membership package",
                plan == null ? "Define a package members can be signed up to."
                        : "Changing the price only affects future payments.");
        this.existing = plan;
        build();
    }

    private void build() {
        JPanel grid = Ui.panel(Ui.BG);
        grid.setOpaque(false);
        grid.setLayout(new GridLayout(0, 2, 18, 14));
        grid.add(Ui.fieldGroup("Plan name", name));
        grid.add(Ui.fieldGroup("Duration in days", duration));
        grid.add(Ui.fieldGroup("Price (" + Ui.currency + ")", price));
        grid.add(Ui.fieldGroup("Description", description));
        setForm(grid);

        JButton cancel = Ui.secondary("Cancel", this::dispose);
        JButton save = Ui.primary(existing == null ? "Create plan" : "Save plan", this::save);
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
            duration.setText(String.valueOf(existing.durationDays()));
            price.setText(String.format("%.2f", existing.price()));
            description.setText(existing.description());
        }
        present(600, 400);
    }

    private void save() {
        try {
            if (name.getText().trim().isEmpty()) {
                showError("The plan needs a name.");
                return;
            }
            int days;
            double cost;
            try {
                days = Integer.parseInt(duration.getText().trim());
                cost = Double.parseDouble(price.getText().trim().replace(",", ""));
            } catch (NumberFormatException e) {
                showError("Duration and price must be numbers.");
                return;
            }
            if (days <= 0) {
                showError("Duration must be at least one day.");
                return;
            }
            if (cost < 0) {
                showError("The price cannot be negative.");
                return;
            }
            Plan plan = new Plan(existing == null ? 0 : existing.id(), name.getText().trim(), days, cost,
                    description.getText().trim());
            if (existing == null) {
                dao.insert(plan);
            } else {
                dao.update(plan);
            }
            finish();
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }
}
