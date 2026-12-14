package com.musclehunters.gym.ui;

import com.musclehunters.gym.dao.UserDao;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.Optional;

/** Front-desk sign in. Credentials are checked against the users table. */
public class LoginFrame extends JFrame {

    private final JTextField username = Ui.field();
    private final JPasswordField password = Ui.passwordField();
    private final JLabel message = Ui.label(" ", 12, Font.PLAIN, Ui.DANGER);
    private final JButton submit = Ui.primary("Sign in");

    public LoginFrame() {
        setTitle(Ui.gymName + " — Sign in");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 620));
        setSize(1040, 660);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Ui.BG);
        root.add(hero(), BorderLayout.WEST);
        root.add(form(), BorderLayout.CENTER);
        setContentPane(root);

        password.addActionListener(e -> attemptLogin());
        submit.addActionListener(e -> attemptLogin());
        getRootPane().setDefaultButton(submit);
    }

    private JPanel hero() {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(0x1B1210), 0, getHeight(), new Color(0x0B0E12)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(0xFF5C1A, true));
                g2.fillOval(-160, getHeight() - 260, 460, 460);
                g2.setColor(new Color(0x0B0E12));
                g2.fillOval(-120, getHeight() - 220, 380, 380);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(480, 0));
        panel.setBorder(new EmptyBorder(46, 44, 40, 40));

        JPanel top = Ui.panel(Ui.BG);
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel kicker = Ui.kicker("MuscleHunters Gym · Colombo");
        JLabel title = Ui.label("TRAIN HARD.", 40, Font.BOLD, Ui.TEXT);
        JLabel title2 = Ui.label("HUNT RESULTS.", 40, Font.BOLD, Ui.ACCENT);
        JLabel tagline = Ui.label(Ui.gymTagline, 14, Font.PLAIN, Ui.MUTED);
        tagline.setBorder(new EmptyBorder(14, 0, 0, 0));

        top.add(kicker);
        top.add(Box.createVerticalStrut(20));
        top.add(title);
        top.add(title2);
        top.add(tagline);
        top.add(Box.createVerticalStrut(38));
        top.add(bullet("Members, plans and renewals"));
        top.add(Box.createVerticalStrut(12));
        top.add(bullet("Front-desk check-in"));
        top.add(Box.createVerticalStrut(12));
        top.add(bullet("Payments and invoices"));

        JLabel footer = Ui.label("© 2026 " + Ui.gymName, 11, Font.PLAIN, new Color(0x5C6878));
        panel.add(top, BorderLayout.NORTH);
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel bullet(String text) {
        JPanel row = Ui.panel(Ui.BG);
        row.setOpaque(false);
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        JLabel dot = Ui.label("•", 15, Font.BOLD, Ui.ACCENT);
        dot.setBorder(new EmptyBorder(2, 0, 0, 12));
        JLabel label = Ui.label(text, 13, Font.PLAIN, new Color(0xB9C4D2));
        row.add(dot);
        row.add(label);
        row.add(Box.createHorizontalGlue());
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        return row;
    }

    private JPanel form() {
        JPanel wrapper = new JPanel(new GridLayout(1, 1));
        wrapper.setBackground(Ui.BG);
        wrapper.setBorder(new EmptyBorder(40, 70, 40, 70));

        JPanel card = Ui.card(new BorderLayout());
        card.setBorder(new EmptyBorder(38, 38, 34, 38));

        JPanel body = Ui.panel(Ui.CARD);
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JLabel kicker = Ui.kicker("Staff access");
        JLabel title = Ui.label("Welcome back", 30, Font.BOLD, Ui.TEXT);
        title.setBorder(new EmptyBorder(8, 0, 6, 0));
        JLabel sub = Ui.muted("Sign in to manage members, attendance and payments.");
        sub.setBorder(new EmptyBorder(0, 0, 26, 0));

        JPanel userGroup = Ui.fieldGroup("Username", username);
        JPanel passGroup = Ui.fieldGroup("Password", password);
        passGroup.setBorder(new EmptyBorder(16, 0, 0, 0));

        username.setText("admin");
        password.setText("muscle123");
        message.setBorder(new EmptyBorder(12, 2, 6, 0));

        submit.setAlignmentX(Component.LEFT_ALIGNMENT);
        submit.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        submit.setPreferredSize(new Dimension(200, 44));

        JPanel demo = new JPanel(new BorderLayout());
        demo.setBackground(Ui.SURFACE);
        demo.setBorder(new EmptyBorder(12, 14, 12, 14));
        demo.add(Ui.label("Demo credentials", 10, Font.BOLD, Ui.MUTED), BorderLayout.NORTH);
        demo.add(Ui.label("admin  /  muscle123", 13, Font.BOLD, Ui.ACCENT), BorderLayout.CENTER);
        demo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        demo.setAlignmentX(Component.LEFT_ALIGNMENT);

        body.add(kicker);
        body.add(title);
        body.add(sub);
        body.add(userGroup);
        body.add(passGroup);
        body.add(message);
        body.add(Box.createVerticalStrut(6));
        body.add(submit);
        body.add(Box.createVerticalStrut(22));
        body.add(demo);

        JPanel hint = Ui.panel(Ui.CARD);
        hint.setOpaque(false);
        hint.setBorder(new EmptyBorder(18, 0, 0, 0));
        JLabel line = Ui.label("MuscleHunters · v1.0 · Java 17", 11, Font.PLAIN, new Color(0x5C6878));
        line.setHorizontalAlignment(SwingConstants.LEFT);
        hint.add(line);

        card.add(body, BorderLayout.CENTER);
        card.add(hint, BorderLayout.SOUTH);
        wrapper.add(card);
        return wrapper;
    }

    private void attemptLogin() {
        String user = username.getText().trim();
        String pass = new String(password.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            message.setText("Enter both your username and password.");
            return;
        }
        try {
            Optional<UserDao.User> result = new UserDao().authenticate(user, pass);
            if (result.isEmpty()) {
                message.setText("That username and password combination is not valid.");
                password.selectAll();
                password.requestFocusInWindow();
                return;
            }
            dispose();
            new MainFrame(result.get()).setVisible(true);
        } catch (RuntimeException e) {
            message.setText("Sign in failed: " + e.getMessage());
        }
    }
}
