package com.musclehunters.gym.ui.dialogs;

import com.musclehunters.gym.dao.MemberDao;
import com.musclehunters.gym.dao.PaymentDao;
import com.musclehunters.gym.dao.PlanDao;
import com.musclehunters.gym.model.Member;
import com.musclehunters.gym.model.Plan;
import com.musclehunters.gym.ui.Ui;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Extends a membership from the later of today and the current expiry, and records the payment. */
public class RenewDialog extends FormDialog {

    private final Member member;
    private final List<Plan> plans;
    private final PlanDao planDao = new PlanDao();
    private final JComboBox<Plan> planCombo;
    private final JComboBox<String> method = Ui.combo(new String[]{"Cash", "Card", "Online Transfer"});
    private final JTextField note = Ui.field();
    private final JLabel newExpiry = Ui.label("—", 16, Font.BOLD, Ui.ACCENT);
    private final JLabel amountLabel = Ui.label("—", 16, Font.BOLD, Ui.TEXT);
    private String invoice;

    public RenewDialog(Window owner, Member member) {
        super(owner, "Renew membership", "Renewal", member.fullName() + " · " + member.code());
        this.member = member;
        this.plans = planDao.findAll();
        this.planCombo = Ui.combo(plans.toArray(new Plan[0]));
        plans.stream().filter(p -> p.id() == member.planId()).findFirst().ifPresent(planCombo::setSelectedItem);
        build();
    }

    private void build() {
        JPanel current = Ui.card(new BorderLayout());
        current.setBorder(new EmptyBorder(16, 18, 16, 18));
        JPanel info = Ui.panel(Ui.CARD);
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.add(Ui.label("Current membership", 10, Font.BOLD, Ui.MUTED));
        info.add(Ui.label(member.planName() + " · expires " + Ui.date(member.expiryDate()), 13, Font.PLAIN, Ui.TEXT));
        info.add(Ui.label(member.displayStatus(), 10, Font.BOLD,
                com.musclehunters.gym.ui.Ui.PillRenderer.colorFor(member.displayStatus())));
        current.add(info, BorderLayout.WEST);

        JPanel grid = Ui.panel(Ui.BG);
        grid.setOpaque(false);
        grid.setLayout(new GridLayout(0, 2, 18, 14));
        grid.add(Ui.fieldGroup("New plan", planCombo));
        grid.add(Ui.fieldGroup("Payment method", method));
        grid.add(Ui.fieldGroup("Note", note));

        JPanel summary = Ui.panel(Ui.BG);
        summary.setOpaque(false);
        summary.setLayout(new BoxLayout(summary, BoxLayout.X_AXIS));
        JPanel expiryBox = Ui.panel(Ui.BG);
        expiryBox.setOpaque(false);
        expiryBox.setLayout(new BoxLayout(expiryBox, BoxLayout.Y_AXIS));
        expiryBox.add(Ui.label("NEW EXPIRY", 10, Font.BOLD, Ui.MUTED));
        expiryBox.add(newExpiry);
        JPanel amountBox = Ui.panel(Ui.BG);
        amountBox.setOpaque(false);
        amountBox.setLayout(new BoxLayout(amountBox, BoxLayout.Y_AXIS));
        amountBox.add(Ui.label("AMOUNT DUE", 10, Font.BOLD, Ui.MUTED));
        amountBox.add(amountLabel);
        summary.add(expiryBox);
        summary.add(Box.createHorizontalStrut(48));
        summary.add(amountBox);

        JPanel form = Ui.panel(Ui.BG);
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        current.setAlignmentX(LEFT_ALIGNMENT);
        grid.setAlignmentX(LEFT_ALIGNMENT);
        summary.setAlignmentX(LEFT_ALIGNMENT);
        form.add(current);
        form.add(Box.createVerticalStrut(18));
        form.add(grid);
        form.add(Box.createVerticalStrut(20));
        form.add(summary);
        setForm(form);

        JButton cancel = Ui.secondary("Cancel", this::dispose);
        JButton confirm = Ui.primary("Renew & record payment", this::renew);
        JPanel footer = Ui.panel(Ui.BG);
        footer.setOpaque(false);
        footer.setLayout(new BoxLayout(footer, BoxLayout.X_AXIS));
        footer.setBorder(new EmptyBorder(20, 0, 0, 0));
        footer.add(Box.createHorizontalGlue());
        footer.add(cancel);
        footer.add(Box.createHorizontalStrut(10));
        footer.add(confirm);
        setFooter(footer);

        planCombo.addActionListener(e -> refresh());
        refresh();
        present(620, 520);
    }

    private LocalDate nextExpiry(Plan plan) {
        LocalDate base = member.expiryDate().isAfter(LocalDate.now()) ? member.expiryDate() : LocalDate.now();
        return base.plusDays(plan.durationDays());
    }

    private void refresh() {
        Plan plan = (Plan) planCombo.getSelectedItem();
        if (plan == null) {
            return;
        }
        newExpiry.setText(Ui.date(nextExpiry(plan)));
        amountLabel.setText(Ui.money(plan.price()));
    }

    private void renew() {
        try {
            Plan plan = (Plan) planCombo.getSelectedItem();
            if (plan == null) {
                showError("Choose the plan being purchased.");
                return;
            }
            LocalDate expiry = nextExpiry(plan);
            new MemberDao().extendMembership(member.id(), plan.id(), expiry);
            invoice = new PaymentDao().record(member.id(), plan.id(), plan.price(), LocalDate.now(),
                    (String) method.getSelectedItem(), note.getText().trim().isEmpty()
                            ? "Renewal — " + plan.name() : note.getText().trim());
            finish();
        } catch (DateTimeParseException e) {
            showError("The dates could not be read.");
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }

    public Member member() {
        return member;
    }

    public String invoice() {
        return invoice;
    }
}
