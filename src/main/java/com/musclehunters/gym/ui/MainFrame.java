package com.musclehunters.gym.ui;

import com.musclehunters.gym.dao.SettingsDao;
import com.musclehunters.gym.dao.UserDao;
import com.musclehunters.gym.ui.panels.AttendancePanel;
import com.musclehunters.gym.ui.panels.DashboardPanel;
import com.musclehunters.gym.ui.panels.EquipmentPanel;
import com.musclehunters.gym.ui.panels.MembersPanel;
import com.musclehunters.gym.ui.panels.PaymentsPanel;
import com.musclehunters.gym.ui.panels.SettingsPanel;
import com.musclehunters.gym.ui.panels.ToolsPanel;
import com.musclehunters.gym.ui.panels.TrainersPanel;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Application shell: brand sidebar, page header and the active screen. */
public class MainFrame extends JFrame {

    private final UserDao.User user;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JLabel pageTitle = Ui.label("Dashboard", 22, Font.BOLD, Ui.TEXT);
    private final JLabel pageSubtitle = Ui.label("", 12, Font.PLAIN, Ui.MUTED);
    private final JLabel branchLabel = Ui.label("", 11, Font.BOLD, Ui.MUTED);
    private final Map<String, Page> pages = new LinkedHashMap<>();
    private final Map<String, NavItem> navItems = new LinkedHashMap<>();

    public MainFrame(UserDao.User user) {
        this.user = user;
        setTitle(Ui.gymName + " — Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 720));
        setSize(1340, 860);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Ui.BG);

        content.setBackground(Ui.BG);

        root.add(sidebar(), BorderLayout.WEST);
        root.add(body(), BorderLayout.CENTER);
        setContentPane(root);

        addPage("dashboard", new DashboardPanel());
        addPage("members", new MembersPanel());
        addPage("attendance", new AttendancePanel());
        addPage("payments", new PaymentsPanel());
        addPage("trainers", new TrainersPanel());
        addPage("equipment", new EquipmentPanel());
        addPage("tools", new ToolsPanel());
        addPage("settings", new SettingsPanel(this, user));

        showPage("dashboard");
    }

    private void addPage(String key, Page page) {
        pages.put(key, page);
        content.add((Component) page, key);
    }

    private JPanel sidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Ui.SURFACE);
        sidebar.setPreferredSize(new Dimension(232, 0));
        sidebar.setBorder(new EmptyBorder(24, 16, 20, 16));

        JPanel top = Ui.panel(Ui.SURFACE);
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JPanel brand = Ui.panel(Ui.SURFACE);
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.X_AXIS));
        brand.add(badge());
        JPanel names = Ui.panel(Ui.SURFACE);
        names.setOpaque(false);
        names.setLayout(new BoxLayout(names, BoxLayout.Y_AXIS));
        names.add(Ui.label("MUSCLE", 14, Font.BOLD, Ui.TEXT));
        names.add(Ui.label("HUNTERS", 14, Font.BOLD, Ui.ACCENT));
        brand.add(Box.createHorizontalStrut(10));
        brand.add(names);
        brand.add(Box.createHorizontalGlue());
        brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);

        branchLabel.setText(new SettingsDao().get("gym.branch", "Colombo · Main Branch"));
        branchLabel.setBorder(new EmptyBorder(14, 2, 22, 0));
        branchLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        top.add(brand);
        top.add(branchLabel);
        top.add(Ui.label("MANAGE", 9, Font.BOLD, new Color(0x5A6676)));
        top.add(Box.createVerticalStrut(10));
        top.add(nav("dashboard", "Dashboard", "Overview and today's activity"));
        top.add(nav("members", "Members", "Records, plans and renewals"));
        top.add(nav("attendance", "Attendance", "Front desk check-in"));
        top.add(nav("payments", "Payments", "Invoices and revenue"));
        top.add(Box.createVerticalStrut(18));
        top.add(Ui.label("OPERATIONS", 9, Font.BOLD, new Color(0x5A6676)));
        top.add(Box.createVerticalStrut(10));
        top.add(nav("trainers", "Trainers", "Coaching staff"));
        top.add(nav("equipment", "Equipment", "Floor inventory"));
        top.add(nav("tools", "Fitness tools", "BMI and calorie calculator"));
        top.add(nav("settings", "Gym settings", "Profile, plans and security"));

        JPanel bottom = Ui.panel(Ui.SURFACE);
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        JButton signOut = Ui.ghost("Sign out", this::signOut);
        signOut.setAlignmentX(Component.LEFT_ALIGNMENT);
        signOut.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        JLabel version = Ui.label("MuscleHunters v1.0 · Java 17", 10, Font.PLAIN, new Color(0x55606E));
        version.setBorder(new EmptyBorder(12, 4, 0, 0));
        version.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottom.add(signOut);
        bottom.add(version);
        bottom.add(Box.createVerticalStrut(6));

        sidebar.add(top, BorderLayout.NORTH);
        sidebar.add(bottom, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel badge() {
        JPanel badge = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Ui.ACCENT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(Color.WHITE);
                g2.setFont(Ui.bold(14));
                String text = "MH";
                int x = (getWidth() - g2.getFontMetrics().stringWidth(text)) / 2;
                g2.drawString(text, x, getHeight() / 2 + 5);
                g2.dispose();
            }
        };
        badge.setOpaque(false);
        badge.setPreferredSize(new Dimension(42, 42));
        badge.setMaximumSize(new Dimension(42, 42));
        return badge;
    }

    private JPanel body() {
        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(Ui.BG);

        JPanel header = Ui.panel(Ui.BG);
        header.setLayout(new BorderLayout());
        header.setBorder(new EmptyBorder(26, 26, 12, 26));

        JPanel titles = Ui.panel(Ui.BG);
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        pageSubtitle.setBorder(new EmptyBorder(4, 0, 0, 0));
        titles.add(pageTitle);
        titles.add(pageSubtitle);

        JPanel right = Ui.panel(Ui.BG);
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.X_AXIS));
        LocalDate today = LocalDate.now();
        JLabel day = Ui.label(
                today.format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", Locale.ENGLISH)).toUpperCase(),
                10, Font.BOLD, Ui.MUTED);
        day.setBorder(new EmptyBorder(0, 0, 0, 18));
        right.add(day);
        right.add(userChip());

        header.add(titles, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        JPanel pagesPanel = new JPanel(new BorderLayout());
        pagesPanel.setBackground(Ui.BG);
        pagesPanel.setBorder(new EmptyBorder(0, 22, 20, 22));
        pagesPanel.add(content, BorderLayout.CENTER);

        body.add(header, BorderLayout.NORTH);
        body.add(pagesPanel, BorderLayout.CENTER);
        return body;
    }

    private JPanel userChip() {
        JPanel chip = new JPanel(new BorderLayout(10, 0));
        chip.setBackground(Ui.CARD);
        chip.setBorder(new EmptyBorder(7, 10, 7, 14));

        String[] parts = user.displayName().split(" ");
        String initials = parts.length > 1
                ? (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1))
                : parts[0].substring(0, 1);
        JLabel avatar = Ui.label(initials.toUpperCase(), 12, Font.BOLD, Color.WHITE);
        avatar.setOpaque(true);
        avatar.setBackground(Ui.ACCENT);
        avatar.setBorder(new EmptyBorder(7, 9, 7, 9));
        avatar.setHorizontalAlignment(JLabel.CENTER);

        JPanel names = new JPanel();
        names.setOpaque(false);
        names.setLayout(new BoxLayout(names, BoxLayout.Y_AXIS));
        names.add(Ui.label(user.displayName(), 12, Font.BOLD, Ui.TEXT));
        names.add(Ui.label(user.role(), 10, Font.PLAIN, Ui.MUTED));

        chip.add(avatar, BorderLayout.WEST);
        chip.add(names, BorderLayout.CENTER);
        return chip;
    }

    private NavItem nav(String key, String label, String tooltip) {
        NavItem item = new NavItem(key, label);
        item.setToolTipText(tooltip);
        item.setAlignmentX(Component.LEFT_ALIGNMENT);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        item.addActionListener(e -> showPage(key));
        navItems.put(key, item);
        return item;
    }

    public void showPage(String key) {
        Page page = pages.get(key);
        if (page == null) {
            return;
        }
        cards.show(content, key);
        for (Map.Entry<String, NavItem> entry : navItems.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(key));
        }
        pageTitle.setText(switch (key) {
            case "dashboard" -> "Dashboard";
            case "members" -> "Members";
            case "attendance" -> "Attendance";
            case "payments" -> "Payments";
            case "trainers" -> "Trainers";
            case "equipment" -> "Equipment";
            case "tools" -> "Fitness tools";
            default -> "Gym settings";
        });
        pageSubtitle.setText(switch (key) {
            case "dashboard" -> "Membership health, revenue and floor activity at a glance.";
            case "members" -> "Add members, renew plans and keep contact details current.";
            case "attendance" -> "Check members in and out and review the day's visits.";
            case "payments" -> "Record membership payments and review revenue.";
            case "trainers" -> "Manage coaching staff and their specialties.";
            case "equipment" -> "Track floor inventory and maintenance status.";
            case "tools" -> "Estimate BMI, BMR and daily calorie targets for members.";
            default -> "Gym profile, membership packages and staff security.";
        });
        page.onShow();
    }

    /** Called by the settings page after the gym profile is saved. */
    public void applyBranding() {
        SettingsDao settings = new SettingsDao();
        Ui.gymName = settings.get("gym.name", "MUSCLEHUNTERS GYM");
        Ui.currency = settings.get("gym.currency", "Rs.");
        branchLabel.setText(settings.get("gym.branch", "Colombo · Main Branch"));
        setTitle(Ui.gymName + " — Management System");
        showPage("settings");
    }

    private void signOut() {
        if (!Ui.confirm(this, "Sign out of " + Ui.gymName + "?")) {
            return;
        }
        dispose();
        new LoginFrame().setVisible(true);
    }

    /** Sidebar navigation button with an accent bar when selected. */
    private static final class NavItem extends JButton {
        private boolean active;
        private boolean hover;

        NavItem(String key, String text) {
            super(text);
            setFont(Ui.font(13, Font.PLAIN));
            setForeground(Ui.MUTED);
            setHorizontalAlignment(LEFT);
            setBorder(new EmptyBorder(10, 16, 10, 12));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        void setActive(boolean active) {
            this.active = active;
            setFont(Ui.font(13, active ? Font.BOLD : Font.PLAIN));
            setForeground(active ? Ui.TEXT : Ui.MUTED);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active || hover) {
                g2.setColor(active ? Ui.CARD_ALT : new Color(0x1B232D));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }
            if (active) {
                g2.setColor(Ui.ACCENT);
                g2.fillRoundRect(0, 8, 3, getHeight() - 16, 3, 3);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
