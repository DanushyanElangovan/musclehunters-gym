package com.musclehunters.gym.ui.panels;

import com.musclehunters.gym.dao.TrainerDao;
import com.musclehunters.gym.model.Trainer;
import com.musclehunters.gym.ui.Page;
import com.musclehunters.gym.ui.Ui;
import com.musclehunters.gym.ui.dialogs.TrainerDialog;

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

/** Coaching staff records. */
public class TrainersPanel extends JPanel implements Page {

    private final TrainerDao dao = new TrainerDao();
    private final List<Trainer> current = new ArrayList<>();

    private final DefaultTableModel model = Ui.model("Name", "Specialty", "Phone", "Email", "Salary", "Joined", "Status");
    private final JTable table = new JTable(model);
    private final JPanel statRow = new JPanel(new GridLayout(1, 3, 14, 0));

    public TrainersPanel() {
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
        card.add(Ui.muted("Coaches and floor staff on the MuscleHunters team."), BorderLayout.WEST);

        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.setLayout(new BoxLayout(actions, BoxLayout.X_AXIS));
        actions.add(Ui.secondary("Edit", this::editSelected));
        actions.add(Box.createHorizontalStrut(8));
        JButton delete = Ui.danger("Remove");
        delete.addActionListener(e -> deleteSelected());
        actions.add(delete);
        actions.add(Box.createHorizontalStrut(8));
        actions.add(Ui.primary("+ New trainer", this::addTrainer));
        card.add(actions, BorderLayout.EAST);
        return card;
    }

    private JPanel tableCard() {
        JPanel card = Ui.card(new BorderLayout());
        Ui.styleTable(table);
        Ui.pillColumn(table, 6);
        int[] widths = {170, 200, 130, 220, 110, 110, 100};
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
            for (Trainer trainer : current) {
                model.addRow(new Object[]{
                        trainer.name(),
                        trainer.specialty() == null ? "—" : trainer.specialty(),
                        trainer.phone() == null ? "—" : trainer.phone(),
                        trainer.email() == null ? "—" : trainer.email(),
                        Ui.money(trainer.salary()),
                        Ui.date(trainer.joinedOn()),
                        trainer.active() ? "ACTIVE" : "INACTIVE"});
            }
            updateStats();
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }

    private void updateStats() {
        long active = current.stream().filter(Trainer::active).count();
        double payroll = current.stream().filter(Trainer::active).mapToDouble(Trainer::salary).sum();
        statRow.removeAll();
        statRow.add(Ui.statCard("Team size", String.valueOf(current.size()), "Coaches and staff", Ui.ACCENT));
        statRow.add(Ui.statCard("Active", String.valueOf(active), "Currently on the floor", Ui.SUCCESS));
        statRow.add(Ui.statCard("Monthly payroll", Ui.moneyShort(payroll), "Active staff only", Ui.WARN));
        statRow.revalidate();
        statRow.repaint();
    }

    private Trainer selected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int row = table.convertRowIndexToModel(viewRow);
        return row >= 0 && row < current.size() ? current.get(row) : null;
    }

    private void addTrainer() {
        TrainerDialog dialog = new TrainerDialog(SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);
        if (dialog.saved()) {
            reload();
        }
    }

    private void editSelected() {
        Trainer trainer = selected();
        if (trainer == null) {
            Ui.info(this, "Select a trainer in the table first.");
            return;
        }
        TrainerDialog dialog = new TrainerDialog(SwingUtilities.getWindowAncestor(this), trainer);
        dialog.setVisible(true);
        if (dialog.saved()) {
            reload();
        }
    }

    private void deleteSelected() {
        Trainer trainer = selected();
        if (trainer == null) {
            Ui.info(this, "Select the trainer to remove.");
            return;
        }
        if (!Ui.confirm(this, "Remove " + trainer.name() + " from the team?")) {
            return;
        }
        try {
            dao.delete(trainer.id());
            reload();
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }
}
