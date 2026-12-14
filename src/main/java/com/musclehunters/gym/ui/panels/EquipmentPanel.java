package com.musclehunters.gym.ui.panels;

import com.musclehunters.gym.dao.EquipmentDao;
import com.musclehunters.gym.model.Equipment;
import com.musclehunters.gym.ui.Page;
import com.musclehunters.gym.ui.Ui;
import com.musclehunters.gym.ui.dialogs.EquipmentDialog;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/** Floor inventory and maintenance state. */
public class EquipmentPanel extends JPanel implements Page {

    private final EquipmentDao dao = new EquipmentDao();
    private final List<Equipment> current = new ArrayList<>();

    private final DefaultTableModel model = Ui.model("Item", "Category", "Quantity", "Condition", "Purchased");
    private final JTable table = new JTable(model);
    private final JPanel statRow = new JPanel(new GridLayout(1, 3, 14, 0));

    public EquipmentPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Ui.BG);
        setBorder(new EmptyBorder(4, 4, 4, 4));

        JPanel north = new JPanel(new BorderLayout(0, 14));
        north.setOpaque(false);
        statRow.setOpaque(false);
        north.add(statRow, BorderLayout.NORTH);
        north.add(toolbar(), BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);
        add(tableCard(), BorderLayout.CENTER);
    }

    private JPanel toolbar() {
        JPanel card = Ui.card(new BorderLayout());
        card.setBorder(new EmptyBorder(14, 18, 14, 18));
        card.add(Ui.muted("Track quantities, condition and purchase dates for the floor."), BorderLayout.WEST);

        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.setLayout(new BoxLayout(actions, BoxLayout.X_AXIS));
        actions.add(Ui.secondary("Edit", this::editSelected));
        actions.add(Box.createHorizontalStrut(8));
        JButton delete = Ui.danger("Remove");
        delete.addActionListener(e -> deleteSelected());
        actions.add(delete);
        actions.add(Box.createHorizontalStrut(8));
        actions.add(Ui.primary("+ New item", this::addItem));
        card.add(actions, BorderLayout.EAST);
        return card;
    }

    private JPanel tableCard() {
        JPanel card = Ui.card(new BorderLayout());
        Ui.styleTable(table);
        Ui.pillColumn(table, 3);
        int[] widths = {240, 160, 100, 160, 140};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editSelected();
                }
            }
        });
        card.add(Ui.scroll(table), BorderLayout.CENTER);
        return card;
    }

    @Override
    public void onShow() {
        reload();
    }

    private void reload() {
        try {
            current.clear();
            current.addAll(dao.findAll());
            model.setRowCount(0);
            for (Equipment item : current) {
                model.addRow(new Object[]{
                        item.name(),
                        item.category() == null ? "—" : item.category(),
                        item.quantity(),
                        item.condition() == null ? "Good" : item.condition(),
                        Ui.date(item.purchasedOn())});
            }
            updateStats();
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }

    private void updateStats() {
        int units = current.stream().mapToInt(Equipment::quantity).sum();
        long attention = current.stream()
                .filter(i -> "Needs Repair".equalsIgnoreCase(i.condition())
                        || "Service Due".equalsIgnoreCase(i.condition()))
                .count();
        statRow.removeAll();
        statRow.add(Ui.statCard("Items", String.valueOf(current.size()), "Distinct equipment types", Ui.ACCENT));
        statRow.add(Ui.statCard("Units", String.valueOf(units), "On the gym floor", Ui.SUCCESS));
        statRow.add(Ui.statCard("Needs attention", String.valueOf(attention),
                "Service due or repair", attention > 0 ? Ui.DANGER : Ui.MUTED));
        statRow.revalidate();
        statRow.repaint();
    }

    private Equipment selected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int row = table.convertRowIndexToModel(viewRow);
        return row >= 0 && row < current.size() ? current.get(row) : null;
    }

    private void addItem() {
        EquipmentDialog dialog = new EquipmentDialog(SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);
        if (dialog.saved()) {
            reload();
        }
    }

    private void editSelected() {
        Equipment item = selected();
        if (item == null) {
            Ui.info(this, "Select an item in the table first.");
            return;
        }
        EquipmentDialog dialog = new EquipmentDialog(SwingUtilities.getWindowAncestor(this), item);
        dialog.setVisible(true);
        if (dialog.saved()) {
            reload();
        }
    }

    private void deleteSelected() {
        Equipment item = selected();
        if (item == null) {
            Ui.info(this, "Select the item to remove.");
            return;
        }
        if (!Ui.confirm(this, "Remove " + item.name() + " from the inventory?")) {
            return;
        }
        try {
            dao.delete(item.id());
            reload();
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }
}
