package com.musclehunters.gym.ui.dialogs;

import com.musclehunters.gym.dao.EquipmentDao;
import com.musclehunters.gym.model.Equipment;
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

/** Create or edit a piece of gym equipment. */
public class EquipmentDialog extends FormDialog {

    private final EquipmentDao dao = new EquipmentDao();
    private final Equipment existing;

    private final JTextField name = Ui.field();
    private final JTextField category = Ui.field();
    private final JTextField quantity = Ui.field("1");
    private final JComboBox<String> condition = Ui.combo(
            new String[]{"Good", "Service Due", "Needs Repair", "Retired"});
    private final JTextField purchasedOn = Ui.field(LocalDate.now().toString());

    public EquipmentDialog(Window owner, Equipment equipment) {
        super(owner, equipment == null ? "New equipment" : "Edit equipment", "Floor inventory",
                equipment == null ? "Add an item to the gym floor inventory."
                        : "Update quantity, condition or purchase date.");
        this.existing = equipment;
        build();
    }

    private void build() {
        JPanel grid = Ui.panel(Ui.BG);
        grid.setOpaque(false);
        grid.setLayout(new GridLayout(0, 2, 18, 14));
        grid.add(Ui.fieldGroup("Item name", name));
        grid.add(Ui.fieldGroup("Category", category));
        grid.add(Ui.fieldGroup("Quantity", quantity));
        grid.add(Ui.fieldGroup("Condition", condition));
        grid.add(Ui.fieldGroup("Purchased on (yyyy-MM-dd)", purchasedOn));
        setForm(grid);

        JButton cancel = Ui.secondary("Cancel", this::dispose);
        JButton save = Ui.primary(existing == null ? "Add item" : "Save changes", this::save);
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
            category.setText(existing.category());
            quantity.setText(String.valueOf(existing.quantity()));
            condition.setSelectedItem(existing.condition());
            purchasedOn.setText(existing.purchasedOn() == null ? "" : existing.purchasedOn().toString());
        }
        present(600, 430);
    }

    private void save() {
        try {
            if (name.getText().trim().isEmpty()) {
                showError("The item name is required.");
                return;
            }
            int qty;
            try {
                qty = Integer.parseInt(quantity.getText().trim());
            } catch (NumberFormatException e) {
                showError("Quantity must be a whole number.");
                return;
            }
            if (qty < 0) {
                showError("Quantity cannot be negative.");
                return;
            }
            LocalDate purchased = null;
            if (!purchasedOn.getText().trim().isEmpty()) {
                purchased = LocalDate.parse(purchasedOn.getText().trim());
            }
            Equipment equipment = new Equipment(
                    existing == null ? 0 : existing.id(),
                    name.getText(),
                    category.getText().trim(),
                    qty,
                    (String) condition.getSelectedItem(),
                    purchased);
            if (existing == null) {
                dao.insert(equipment);
            } else {
                dao.update(equipment);
            }
            finish();
        } catch (DateTimeParseException e) {
            showError("The purchase date must look like 2026-12-08.");
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }
}
