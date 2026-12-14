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
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.GridLayout;
import java.awt.Window;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Records a payment against a member, with the amount defaulted from the plan. */
public class PaymentDialog extends FormDialog {

    private final MemberDao memberDao = new MemberDao();
    private final PaymentDao paymentDao = new PaymentDao();
    private final PlanDao planDao = new PlanDao();
    private final List<Member> members;
    private final List<Plan> plans;

    private final JComboBox<MemberChoice> memberCombo;
    private final JComboBox<Plan> planCombo;
    private final JTextField amount = Ui.field();
    private final JTextField paidOn = Ui.field(LocalDate.now().toString());
    private final JComboBox<String> method = Ui.combo(new String[]{"Cash", "Card", "Online Transfer"});
    private final JTextField note = Ui.field();
    private String invoice;

    public PaymentDialog(Window owner) {
        super(owner, "Record payment", "Payments", "Log a membership payment and generate an invoice number.");
        this.members = memberDao.findAll("");
        this.plans = planDao.findAll();
        this.memberCombo = Ui.combo(members.stream().map(MemberChoice::new).toArray(MemberChoice[]::new));
        this.planCombo = Ui.combo(plans.toArray(new Plan[0]));
        build();
    }

    private void build() {
        JPanel grid = Ui.panel(Ui.BG);
        grid.setOpaque(false);
        grid.setLayout(new GridLayout(0, 2, 18, 14));
        grid.add(Ui.fieldGroup("Member", memberCombo));
        grid.add(Ui.fieldGroup("Plan", planCombo));
        grid.add(Ui.fieldGroup("Amount (" + Ui.currency + ")", amount));
        grid.add(Ui.fieldGroup("Paid on (yyyy-MM-dd)", paidOn));
        grid.add(Ui.fieldGroup("Method", method));
        grid.add(Ui.fieldGroup("Note", note));
        setForm(grid);

        JButton cancel = Ui.secondary("Cancel", this::dispose);
        JButton save = Ui.primary("Record payment", this::save);
        JPanel footer = Ui.panel(Ui.BG);
        footer.setOpaque(false);
        footer.setLayout(new BoxLayout(footer, BoxLayout.X_AXIS));
        footer.setBorder(new EmptyBorder(20, 0, 0, 0));
        footer.add(Box.createHorizontalGlue());
        footer.add(cancel);
        footer.add(Box.createHorizontalStrut(10));
        footer.add(save);
        setFooter(footer);

        planCombo.addActionListener(e -> {
            Plan plan = (Plan) planCombo.getSelectedItem();
            if (plan != null) {
                amount.setText(String.format("%.2f", plan.price()));
            }
        });
        if (!plans.isEmpty()) {
            amount.setText(String.format("%.2f", plans.get(0).price()));
        }
        present(620, 500);
    }

    private void save() {
        try {
            MemberChoice choice = (MemberChoice) memberCombo.getSelectedItem();
            if (choice == null) {
                showError("Select the member who is paying.");
                return;
            }
            double value;
            try {
                value = Double.parseDouble(amount.getText().trim().replace(",", ""));
            } catch (NumberFormatException e) {
                showError("The amount must be a number, for example 4500.");
                return;
            }
            if (value <= 0) {
                showError("The amount must be greater than zero.");
                return;
            }
            LocalDate date = LocalDate.parse(paidOn.getText().trim());
            Plan plan = (Plan) planCombo.getSelectedItem();
            invoice = paymentDao.record(choice.member().id(), plan == null ? null : plan.id(), value, date,
                    (String) method.getSelectedItem(), note.getText().trim());
            finish();
        } catch (DateTimeParseException e) {
            showError("The payment date must look like 2026-12-08.");
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }

    public String invoice() {
        return invoice;
    }

    /** Wrapper so the combo box shows the member code and name. */
    private record MemberChoice(Member member) {
        @Override
        public String toString() {
            return member.code() + " · " + member.fullName();
        }
    }
}
