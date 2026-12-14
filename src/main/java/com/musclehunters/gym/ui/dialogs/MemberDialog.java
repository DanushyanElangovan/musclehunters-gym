package com.musclehunters.gym.ui.dialogs;

import com.musclehunters.gym.dao.MemberDao;
import com.musclehunters.gym.dao.PlanDao;
import com.musclehunters.gym.model.Member;
import com.musclehunters.gym.model.Plan;
import com.musclehunters.gym.ui.Ui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.Dimension;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Create or edit a member record. */
public class MemberDialog extends FormDialog {

    private final MemberDao memberDao = new MemberDao();
    private final PlanDao planDao = new PlanDao();
    private final Member existing;
    private final List<Plan> plans;

    private final JTextField code = Ui.field();
    private final JTextField firstName = Ui.field();
    private final JTextField lastName = Ui.field();
    private final JTextField nic = Ui.field();
    private final JTextField phone = Ui.field();
    private final JTextField email = Ui.field();
    private final JTextField dob = Ui.field();
    private final JTextField joinDate = Ui.field(LocalDate.now().toString());
    private final JTextField expiry = Ui.field();
    private final JTextArea notes = Ui.textArea();
    private final JComboBox<String> gender = Ui.combo(new String[]{"Male", "Female", "Other"});
    private final JComboBox<String> status = Ui.combo(new String[]{"ACTIVE", "FROZEN"});
    private final JComboBox<Plan> planCombo;
    private final JLabel planInfo = Ui.muted(" ");

    public MemberDialog(Window owner, Member member) {
        super(owner,
                member == null ? "New member" : "Edit " + member.fullName(),
                member == null ? "Membership" : "Member " + member.code(),
                member == null ? "Register a new member and attach a membership plan."
                        : "Update contact details, plan or membership status.");
        this.existing = member;
        this.plans = planDao.findAll();
        this.planCombo = Ui.combo(plans.toArray(new Plan[0]));
        if (plans.isEmpty()) {
            errorLabel.setText("Create a membership plan in Gym settings first.");
        }
        build();
    }

    private void build() {
        JPanel grid = Ui.panel(Ui.BG);
        grid.setOpaque(false);
        grid.setLayout(new GridLayout(0, 2, 18, 14));
        grid.setBorder(new EmptyBorder(2, 2, 2, 2));

        grid.add(Ui.fieldGroup("Membership number", code));
        grid.add(Ui.fieldGroup("Plan", planCombo));
        grid.add(Ui.fieldGroup("First name", firstName));
        grid.add(Ui.fieldGroup("Last name", lastName));
        grid.add(Ui.fieldGroup("NIC", nic));
        grid.add(Ui.fieldGroup("Gender", gender));
        grid.add(Ui.fieldGroup("Phone", phone));
        grid.add(Ui.fieldGroup("Email", email));
        grid.add(Ui.fieldGroup("Date of birth (yyyy-MM-dd)", dob));
        grid.add(Ui.fieldGroup("Joined on (yyyy-MM-dd)", joinDate));
        grid.add(Ui.fieldGroup("Expires on (yyyy-MM-dd)", expiry));
        grid.add(Ui.fieldGroup("Status", status));

        JPanel planLine = Ui.panel(Ui.BG);
        planLine.setOpaque(false);
        planLine.setLayout(new BoxLayout(planLine, BoxLayout.Y_AXIS));
        planInfo.setBorder(new EmptyBorder(8, 2, 0, 0));
        planLine.add(planInfo);

        JPanel notesGroup = Ui.panel(Ui.BG);
        notesGroup.setOpaque(false);
        notesGroup.setLayout(new BoxLayout(notesGroup, BoxLayout.Y_AXIS));
        JLabel caption = Ui.label("NOTES", 11, Font.BOLD, Ui.MUTED);
        caption.setBorder(new EmptyBorder(16, 2, 6, 0));
        JTextArea area = notes;
        area.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Ui.BORDER, 1, true), new EmptyBorder(8, 10, 8, 10)));
        notesGroup.add(caption);
        notesGroup.add(area);

        JPanel form = Ui.panel(Ui.BG);
        form.setOpaque(false);
        form.setLayout(new BorderLayout(0, 0));
        form.add(grid, BorderLayout.NORTH);
        JPanel lower = Ui.panel(Ui.BG);
        lower.setOpaque(false);
        lower.setLayout(new BoxLayout(lower, BoxLayout.Y_AXIS));
        lower.add(planLine);
        lower.add(notesGroup);
        form.add(lower, BorderLayout.CENTER);

        setForm(form);

        JButton cancel = Ui.secondary("Cancel", this::dispose);
        JButton save = Ui.primary(existing == null ? "Create member" : "Save changes", this::save);
        JPanel footer = Ui.panel(Ui.BG);
        footer.setOpaque(false);
        footer.setLayout(new BoxLayout(footer, BoxLayout.X_AXIS));
        footer.setBorder(new EmptyBorder(18, 0, 0, 0));
        footer.add(Box.createHorizontalGlue());
        footer.add(cancel);
        footer.add(Box.createHorizontalStrut(10));
        footer.add(save);
        setFooter(footer);

        if (existing == null) {
            code.setText(memberDao.nextCode());
            status.setSelectedItem("ACTIVE");
            refreshExpiry();
        } else {
            code.setText(existing.code());
            code.setEditable(false);
            firstName.setText(existing.firstName());
            lastName.setText(existing.lastName());
            nic.setText(existing.nic());
            phone.setText(existing.phone());
            email.setText(existing.email());
            dob.setText(existing.dob() == null ? "" : existing.dob().toString());
            joinDate.setText(existing.joinDate().toString());
            expiry.setText(existing.expiryDate().toString());
            notes.setText(existing.notes());
            gender.setSelectedItem(existing.gender() == null ? "Male" : existing.gender());
            status.setSelectedItem(existing.frozen() ? "FROZEN" : "ACTIVE");
            plans.stream().filter(p -> p.id() == existing.planId()).findFirst().ifPresent(planCombo::setSelectedItem);
        }
        updatePlanInfo();

        planCombo.addActionListener(e -> {
            updatePlanInfo();
            refreshExpiry();
        });
        joinDate.getDocument().addDocumentListener(new SimpleDocumentListener(this::refreshExpiry));

        present(720, 660);
    }

    private void updatePlanInfo() {
        Plan plan = (Plan) planCombo.getSelectedItem();
        if (plan == null) {
            planInfo.setText("No plan selected");
            return;
        }
        planInfo.setText(plan.durationLabel() + "  ·  " + Ui.money(plan.price())
                + (plan.description() == null || plan.description().isBlank() ? "" : "  ·  " + plan.description()));
    }

    private void refreshExpiry() {
        Plan plan = (Plan) planCombo.getSelectedItem();
        if (plan == null) {
            return;
        }
        try {
            LocalDate join = LocalDate.parse(joinDate.getText().trim());
            expiry.setText(join.plusDays(plan.durationDays()).toString());
        } catch (DateTimeParseException ignored) {
            // the member can still type the expiry manually
        }
    }

    private void save() {
        try {
            Plan plan = (Plan) planCombo.getSelectedItem();
            if (plan == null) {
                showError("Choose a membership plan first.");
                return;
            }
            String first = firstName.getText().trim();
            String last = lastName.getText().trim();
            if (first.isEmpty() || last.isEmpty()) {
                showError("First name and last name are required.");
                return;
            }
            LocalDate joined = parseDate(joinDate.getText(), "Join date");
            LocalDate expires = parseDate(expiry.getText(), "Expiry date");
            if (expires.isBefore(joined)) {
                showError("The expiry date cannot be before the join date.");
                return;
            }
            LocalDate birth = null;
            if (!dob.getText().trim().isEmpty()) {
                birth = parseDate(dob.getText(), "Date of birth");
            }

            Member member = new Member(
                    existing == null ? 0 : existing.id(),
                    code.getText().trim(),
                    first,
                    last,
                    nic.getText().trim(),
                    (String) gender.getSelectedItem(),
                    phone.getText().trim(),
                    email.getText().trim(),
                    birth,
                    plan.id(),
                    plan.name(),
                    joined,
                    expires,
                    (String) status.getSelectedItem(),
                    notes.getText().trim());

            if (existing == null) {
                memberDao.insert(member);
            } else {
                memberDao.update(member);
            }
            finish();
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }

    private static LocalDate parseDate(String text, String field) {
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(field + " must look like 2026-12-08.");
        }
    }

    /** Repaints the expiry field when the join date is typed. */
    private static final class SimpleDocumentListener implements javax.swing.event.DocumentListener {
        private final Runnable onChange;

        SimpleDocumentListener(Runnable onChange) {
            this.onChange = onChange;
        }

        @Override
        public void insertUpdate(javax.swing.event.DocumentEvent e) {
            onChange.run();
        }

        @Override
        public void removeUpdate(javax.swing.event.DocumentEvent e) {
            onChange.run();
        }

        @Override
        public void changedUpdate(javax.swing.event.DocumentEvent e) {
            onChange.run();
        }
    }
}
