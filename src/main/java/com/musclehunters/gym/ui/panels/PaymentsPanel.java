package com.musclehunters.gym.ui.panels;

import com.musclehunters.gym.dao.PaymentDao;
import com.musclehunters.gym.model.Payment;
import com.musclehunters.gym.ui.Page;
import com.musclehunters.gym.ui.Ui;
import com.musclehunters.gym.ui.dialogs.PaymentDialog;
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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Payment history, revenue summary and manual payment entry. */
public class PaymentsPanel extends JPanel implements Page {

    private final PaymentDao dao = new PaymentDao();
    private final List<Payment> current = new ArrayList<>();

    private final DefaultTableModel model = Ui.model("Invoice", "Member", "Plan", "Amount", "Paid on", "Method");
    private final JTable table = new JTable(model);
    private final JTextField search = Ui.field();
    private final JPanel statRow = new JPanel(new GridLayout(1, 3, 14, 0));
    private final JLabel countLabel = Ui.muted("");

    public PaymentsPanel() {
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
                reload();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                reload();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                reload();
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
        actions.add(Ui.secondary("Export CSV", () -> CsvExporter.export(table, "musclehunters-payments.csv")));
        actions.add(Box.createHorizontalStrut(8));
        actions.add(Ui.primary("+ Record payment", this::recordPayment));

        card.add(left, BorderLayout.WEST);
        card.add(actions, BorderLayout.EAST);
        return card;
    }

    private JPanel tableCard() {
        JPanel card = Ui.card(new BorderLayout());
        Ui.styleTable(table);
        int[] widths = {130, 200, 140, 130, 120, 140};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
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
            current.addAll(dao.findAll(search.getText()));
            model.setRowCount(0);
            for (Payment payment : current) {
                model.addRow(new Object[]{
                        payment.invoiceNo(),
                        payment.memberName(),
                        payment.planName() == null ? "—" : payment.planName(),
                        Ui.money(payment.amount()),
                        Ui.date(payment.paidOn()),
                        payment.method() == null ? "—" : payment.method()});
            }
            countLabel.setText(current.size() + " payments");
            updateStats();
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }

    private void updateStats() {
        LocalDate today = LocalDate.now();
        double month = dao.revenueBetween(today.withDayOfMonth(1), today);
        double year = dao.revenueBetween(LocalDate.of(today.getYear(), 1, 1), today);
        double total = dao.revenueBetween(LocalDate.of(2000, 1, 1), today);
        statRow.removeAll();
        statRow.add(Ui.statCard("This month", Ui.moneyShort(month), "Membership revenue", Ui.ACCENT));
        statRow.add(Ui.statCard("This year", Ui.moneyShort(year), "Year to date", Ui.SUCCESS));
        statRow.add(Ui.statCard("All time", Ui.moneyShort(total), "Since opening", Ui.WARN));
        statRow.revalidate();
        statRow.repaint();
    }

    private void recordPayment() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        PaymentDialog dialog = new PaymentDialog(owner);
        dialog.setVisible(true);
        if (dialog.saved()) {
            reload();
            Ui.info(this, "Payment recorded. Invoice " + dialog.invoice() + ".");
        }
    }
}
