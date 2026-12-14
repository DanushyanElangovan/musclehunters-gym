package com.musclehunters.gym.ui.panels;

import com.musclehunters.gym.dao.MemberDao;
import com.musclehunters.gym.model.Member;
import com.musclehunters.gym.ui.Page;
import com.musclehunters.gym.ui.Ui;
import com.musclehunters.gym.ui.dialogs.MemberDialog;
import com.musclehunters.gym.ui.dialogs.RenewDialog;
import com.musclehunters.gym.util.CsvExporter;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Member directory and renewal workflow. */
public class MembersPanel extends JPanel implements Page {

    private final MemberDao dao = new MemberDao();
    private final List<Member> current = new ArrayList<>();

    private final DefaultTableModel model = Ui.model("Code", "Member", "Phone", "Plan", "Joined", "Expires", "Status");
    private final JTable table = new JTable(model);
    private final JTextField search = Ui.field();
    private final JPanel statRow = new JPanel(new GridLayout(1, 4, 14, 0));
    private final JLabel countLabel = Ui.muted("");

    public MembersPanel() {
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

        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applyFilter();
            }
        });
    }

    private JPanel toolbar() {
        JPanel card = Ui.card(new BorderLayout(12, 0));
        card.setBorder(new EmptyBorder(14, 18, 14, 18));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.X_AXIS));
        left.add(Ui.label("SEARCH", 10, Font.BOLD, Ui.MUTED));
        left.add(Box.createHorizontalStrut(10));
        search.setPreferredSize(new Dimension(300, 38));
        search.setMaximumSize(new Dimension(300, 38));
        left.add(search);
        left.add(Box.createHorizontalStrut(14));
        left.add(countLabel);

        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.setLayout(new BoxLayout(actions, BoxLayout.X_AXIS));
        actions.add(Ui.secondary("Export CSV", () -> CsvExporter.export(table, "musclehunters-members.csv")));
        actions.add(Box.createHorizontalStrut(8));
        actions.add(Ui.secondary("Renew", this::renewSelected));
        actions.add(Box.createHorizontalStrut(8));
        actions.add(Ui.secondary("Edit", this::editSelected));
        actions.add(Box.createHorizontalStrut(8));
        javax.swing.JButton delete = Ui.danger("Delete");
        delete.addActionListener(e -> deleteSelected());
        actions.add(delete);
        actions.add(Box.createHorizontalStrut(8));
        actions.add(Ui.primary("+ New member", this::addMember));

        card.add(left, BorderLayout.WEST);
        card.add(actions, BorderLayout.EAST);
        return card;
    }

    private JPanel tableCard() {
        JPanel card = Ui.card(new BorderLayout());
        Ui.styleTable(table);
        Ui.pillColumn(table, 6);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        int[] widths = {90, 190, 120, 130, 110, 110, 110};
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

    private Window window() {
        return SwingUtilities.getWindowAncestor(this);
    }

    @Override
    public void onShow() {
        reload();
    }

    private void reload() {
        try {
            current.clear();
            current.addAll(dao.findAll(""));
            applyFilter();
            updateStats();
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }

    private void applyFilter() {
        String query = search.getText().trim().toLowerCase(Locale.ROOT);
        model.setRowCount(0);
        int shown = 0;
        for (Member member : current) {
            if (!query.isEmpty() && !matches(member, query)) {
                continue;
            }
            model.addRow(new Object[]{
                    member.code(),
                    member.fullName(),
                    member.phone() == null ? "" : member.phone(),
                    member.planName() == null ? "—" : member.planName(),
                    Ui.date(member.joinDate()),
                    Ui.date(member.expiryDate()),
                    member.displayStatus()});
            shown++;
        }
        countLabel.setText(shown + " of " + current.size() + " members");
    }

    private boolean matches(Member member, String query) {
        return contains(member.fullName(), query)
                || contains(member.code(), query)
                || contains(member.phone(), query)
                || contains(member.nic(), query)
                || contains(member.planName(), query);
    }

    private static boolean contains(String value, String query) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(query);
    }

    private void updateStats() {
        int active = 0;
        int expiring = 0;
        int expired = 0;
        for (Member member : current) {
            String status = member.displayStatus();
            switch (status) {
                case "ACTIVE" -> active++;
                case "EXPIRING" -> expiring++;
                case "EXPIRED" -> expired++;
                default -> {
                    // frozen members are counted in the total only
                }
            }
        }
        statRow.removeAll();
        statRow.add(Ui.statCard("Members", String.valueOf(current.size()), "Total records", Ui.ACCENT));
        statRow.add(Ui.statCard("Active", String.valueOf(active), "Paid and training", Ui.SUCCESS));
        statRow.add(Ui.statCard("Expiring", String.valueOf(expiring), "Within 7 days", Ui.WARN));
        statRow.add(Ui.statCard("Expired", String.valueOf(expired), "Needs renewal", Ui.DANGER));
        statRow.revalidate();
        statRow.repaint();
    }

    private Member selected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        String code = String.valueOf(model.getValueAt(modelRow, 0));
        return current.stream().filter(m -> m.code().equals(code)).findFirst().orElse(null);
    }

    private void addMember() {
        MemberDialog dialog = new MemberDialog(window(), null);
        dialog.setVisible(true);
        if (dialog.saved()) {
            reload();
        }
    }

    private void editSelected() {
        Member member = selected();
        if (member == null) {
            Ui.info(this, "Select a member in the table first.");
            return;
        }
        MemberDialog dialog = new MemberDialog(window(), member);
        dialog.setVisible(true);
        if (dialog.saved()) {
            reload();
        }
    }

    private void deleteSelected() {
        Member member = selected();
        if (member == null) {
            Ui.info(this, "Select the member to remove from the directory.");
            return;
        }
        if (!Ui.confirm(this, "Delete " + member.fullName() + " (" + member.code()
                + ")?\nTheir payment and attendance history will also be removed.")) {
            return;
        }
        try {
            dao.delete(member.id());
            reload();
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }

    private void renewSelected() {
        Member member = selected();
        if (member == null) {
            Ui.info(this, "Select the member whose membership is being renewed.");
            return;
        }
        RenewDialog dialog = new RenewDialog(window(), member);
        dialog.setVisible(true);
        if (dialog.saved()) {
            reload();
            Ui.info(this, "Membership renewed. Invoice " + dialog.invoice() + " recorded.");
        }
    }
}
