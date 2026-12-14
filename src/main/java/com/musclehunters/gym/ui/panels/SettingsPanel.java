package com.musclehunters.gym.ui.panels;

import com.musclehunters.gym.dao.PlanDao;
import com.musclehunters.gym.dao.SettingsDao;
import com.musclehunters.gym.dao.UserDao;
import com.musclehunters.gym.model.Plan;
import com.musclehunters.gym.ui.MainFrame;
import com.musclehunters.gym.ui.Page;
import com.musclehunters.gym.ui.Ui;
import com.musclehunters.gym.ui.dialogs.PlanDialog;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Gym profile, membership packages and staff security. */
public class SettingsPanel extends JPanel implements Page {

    private final MainFrame frame;
    private final UserDao.User user;
    private final SettingsDao settingsDao = new SettingsDao();
    private final PlanDao planDao = new PlanDao();

    private final JTextField name = Ui.field();
    private final JTextField branch = Ui.field();
    private final JTextField address = Ui.field();
    private final JTextField phone = Ui.field();
    private final JTextField email = Ui.field();
    private final JTextField currency = Ui.field();
    private final JTextField tagline = Ui.field();
    private final JLabel profileMessage = Ui.label(" ", 12, Font.PLAIN, Ui.SUCCESS);

    private final List<Plan> plans = new ArrayList<>();
    private final DefaultTableModel planModel = Ui.model("Plan", "Duration", "Price", "Members");
    private final JTable planTable = new JTable(planModel);

    private final JPasswordField currentPassword = Ui.passwordField();
    private final JPasswordField newPassword = Ui.passwordField();
    private final JPasswordField confirmPassword = Ui.passwordField();
    private final JLabel passwordMessage = Ui.label(" ", 12, Font.PLAIN, Ui.SUCCESS);

    public SettingsPanel(MainFrame frame, UserDao.User user) {
        this.frame = frame;
        this.user = user;
        setLayout(new BorderLayout(0, 16));
        setBackground(Ui.BG);
        setBorder(new EmptyBorder(4, 4, 4, 4));

        add(profileCard(), BorderLayout.NORTH);

        JPanel row = new JPanel(new GridLayout(1, 2, 16, 0));
        row.setOpaque(false);
        row.add(plansCard());
        row.add(securityCard());
        add(row, BorderLayout.CENTER);
    }

    private JPanel profileCard() {
        JPanel card = Ui.card(new BorderLayout(0, 14));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Ui.sectionTitle("Gym profile"), BorderLayout.WEST);
        head.add(profileMessage, BorderLayout.EAST);
        card.add(head, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(0, 4, 16, 12));
        grid.setOpaque(false);
        grid.add(Ui.fieldGroup("Gym name", name));
        grid.add(Ui.fieldGroup("Branch", branch));
        grid.add(Ui.fieldGroup("Phone", phone));
        grid.add(Ui.fieldGroup("Email", email));
        grid.add(Ui.fieldGroup("Address", address));
        grid.add(Ui.fieldGroup("Currency symbol", currency));
        grid.add(Ui.fieldGroup("Tagline", tagline));
        JPanel saveHolder = new JPanel(new BorderLayout());
        saveHolder.setOpaque(false);
        saveHolder.add(Ui.primary("Save profile", this::saveProfile), BorderLayout.SOUTH);
        grid.add(saveHolder);
        card.add(grid, BorderLayout.CENTER);
        return card;
    }

    private JPanel plansCard() {
        JPanel card = Ui.card(new BorderLayout(0, 12));
        card.add(Ui.sectionTitle("Membership packages"), BorderLayout.NORTH);
        Ui.styleTable(planTable);
        planTable.setRowHeight(38);
        int[] widths = {170, 120, 120, 90};
        for (int i = 0; i < widths.length; i++) {
            planTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        card.add(Ui.scroll(planTable), BorderLayout.CENTER);

        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.setLayout(new BoxLayout(actions, BoxLayout.X_AXIS));
        actions.add(Ui.secondary("Edit", this::editPlan));
        actions.add(Box.createHorizontalStrut(8));
        JButton delete = Ui.danger("Delete");
        delete.addActionListener(e -> deletePlan());
        actions.add(delete);
        actions.add(Box.createHorizontalGlue());
        actions.add(Ui.primary("+ New plan", this::addPlan));
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private JPanel securityCard() {
        JPanel card = Ui.card(new BorderLayout(0, 12));
        card.add(Ui.sectionTitle("Staff security"), BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        JLabel signedIn = Ui.muted("Signed in as " + user.displayName() + " · " + user.role());
        signedIn.setBorder(new EmptyBorder(0, 0, 16, 0));
        signedIn.setAlignmentX(LEFT_ALIGNMENT);

        body.add(signedIn);
        body.add(group("Current password", currentPassword));
        body.add(Box.createVerticalStrut(12));
        body.add(group("New password", newPassword));
        body.add(Box.createVerticalStrut(12));
        body.add(group("Confirm new password", confirmPassword));
        body.add(Box.createVerticalStrut(16));

        JButton change = Ui.primary("Update password", this::changePassword);
        change.setAlignmentX(LEFT_ALIGNMENT);
        change.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 44));
        body.add(change);
        passwordMessage.setAlignmentX(LEFT_ALIGNMENT);
        passwordMessage.setBorder(new EmptyBorder(10, 0, 0, 0));
        body.add(passwordMessage);
        body.add(Box.createVerticalStrut(18));
        body.add(Ui.muted("Passwords are stored as PBKDF2-SHA256 hashes with a random salt."));

        JPanel content = Ui.panel(Ui.CARD);
        content.setOpaque(false);
        content.setLayout(new BorderLayout());
        content.setBorder(new EmptyBorder(14, 0, 0, 0));
        content.add(body, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JPanel group(String label, javax.swing.JComponent input) {
        JPanel panel = Ui.fieldGroup(label, input);
        panel.setAlignmentX(LEFT_ALIGNMENT);
        panel.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 64));
        return panel;
    }

    @Override
    public void onShow() {
        Map<String, String> settings = settingsDao.all();
        name.setText(settings.getOrDefault("gym.name", ""));
        branch.setText(settings.getOrDefault("gym.branch", ""));
        address.setText(settings.getOrDefault("gym.address", ""));
        phone.setText(settings.getOrDefault("gym.phone", ""));
        email.setText(settings.getOrDefault("gym.email", ""));
        currency.setText(settings.getOrDefault("gym.currency", "Rs."));
        tagline.setText(settings.getOrDefault("gym.tagline", ""));
        loadPlans();
    }

    private void loadPlans() {
        try {
            plans.clear();
            plans.addAll(planDao.findAll());
            planModel.setRowCount(0);
            for (Plan plan : plans) {
                planModel.addRow(new Object[]{
                        plan.name(),
                        plan.durationLabel(),
                        Ui.money(plan.price()),
                        planDao.memberCount(plan.id())});
            }
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }

    private void saveProfile() {
        if (name.getText().trim().isEmpty()) {
            profileMessage.setForeground(Ui.DANGER);
            profileMessage.setText("The gym needs a name.");
            return;
        }
        try {
            Map<String, String> values = new LinkedHashMap<>();
            values.put("gym.name", name.getText().trim());
            values.put("gym.branch", branch.getText().trim());
            values.put("gym.address", address.getText().trim());
            values.put("gym.phone", phone.getText().trim());
            values.put("gym.email", email.getText().trim());
            values.put("gym.currency", currency.getText().trim().isEmpty() ? "Rs." : currency.getText().trim());
            values.put("gym.tagline", tagline.getText().trim());
            settingsDao.save(values);
            Ui.currency = values.get("gym.currency");
            Ui.gymName = values.get("gym.name");
            Ui.gymTagline = values.get("gym.tagline");
            frame.applyBranding();
            profileMessage.setForeground(Ui.SUCCESS);
            profileMessage.setText("Profile saved.");
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }

    private Plan selectedPlan() {
        int row = planTable.getSelectedRow();
        if (row < 0) {
            return null;
        }
        int modelRow = planTable.convertRowIndexToModel(row);
        return modelRow >= 0 && modelRow < plans.size() ? plans.get(modelRow) : null;
    }

    private void addPlan() {
        PlanDialog dialog = new PlanDialog(javax.swing.SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);
        if (dialog.saved()) {
            loadPlans();
        }
    }

    private void editPlan() {
        Plan plan = selectedPlan();
        if (plan == null) {
            Ui.info(this, "Select a package in the table first.");
            return;
        }
        PlanDialog dialog = new PlanDialog(javax.swing.SwingUtilities.getWindowAncestor(this), plan);
        dialog.setVisible(true);
        if (dialog.saved()) {
            loadPlans();
        }
    }

    private void deletePlan() {
        Plan plan = selectedPlan();
        if (plan == null) {
            Ui.info(this, "Select the package to delete.");
            return;
        }
        int members = planDao.memberCount(plan.id());
        if (members > 0) {
            Ui.error(this, members + " members are still on " + plan.name()
                    + ". Move them to another package first.");
            return;
        }
        if (!Ui.confirm(this, "Delete the " + plan.name() + " package?")) {
            return;
        }
        try {
            planDao.delete(plan.id());
            loadPlans();
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }

    private void changePassword() {
        String current = new String(currentPassword.getPassword());
        String next = new String(newPassword.getPassword());
        String confirm = new String(confirmPassword.getPassword());
        if (current.isEmpty() || next.isEmpty()) {
            passwordMessage.setForeground(Ui.DANGER);
            passwordMessage.setText("Fill in all three password fields.");
            return;
        }
        if (!next.equals(confirm)) {
            passwordMessage.setForeground(Ui.DANGER);
            passwordMessage.setText("The new passwords do not match.");
            return;
        }
        if (next.length() < 6) {
            passwordMessage.setForeground(Ui.DANGER);
            passwordMessage.setText("Use at least six characters.");
            return;
        }
        try {
            UserDao userDao = new UserDao();
            if (userDao.authenticate(user.username(), current).isEmpty()) {
                passwordMessage.setForeground(Ui.DANGER);
                passwordMessage.setText("The current password is incorrect.");
                return;
            }
            userDao.changePassword(user.id(), next);
            currentPassword.setText("");
            newPassword.setText("");
            confirmPassword.setText("");
            passwordMessage.setForeground(Ui.SUCCESS);
            passwordMessage.setText("Password updated.");
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }
}
