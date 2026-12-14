package com.musclehunters.gym.ui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Small design system for the application: dark palette, rounded surfaces,
 * typography and factory helpers used by every screen.
 */
public final class Ui {

    public static final Color BG = new Color(0x0E1116);
    public static final Color SURFACE = new Color(0x141A22);
    public static final Color CARD = new Color(0x1A222C);
    public static final Color CARD_ALT = new Color(0x222C38);
    public static final Color BORDER = new Color(0x2C3846);
    public static final Color TEXT = new Color(0xE8EEF5);
    public static final Color MUTED = new Color(0x8E9CAE);
    public static final Color ACCENT = new Color(0xFF5C1A);
    public static final Color ACCENT_SOFT = new Color(0x3A2418);
    public static final Color SUCCESS = new Color(0x3FB950);
    public static final Color WARN = new Color(0xE3B341);
    public static final Color DANGER = new Color(0xF85149);

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("hh:mm a");

    public static String currency = "Rs.";
    public static String gymName = "MUSCLEHUNTERS GYM";
    public static String gymTagline = "Train Hard. Hunt Results.";

    private static final String FAMILY = pickFamily();

    private Ui() {
    }

    /* ------------------------------------------------------------------ setup */

    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // fall back to the default look and feel
        }
        UIManager.put("Panel.background", BG);
        UIManager.put("OptionPane.background", CARD);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Label.font", font(13, Font.PLAIN));
        UIManager.put("Button.font", font(13, Font.PLAIN));
        UIManager.put("Button.background", CARD_ALT);
        UIManager.put("Button.foreground", TEXT);
        UIManager.put("TextField.font", font(13, Font.PLAIN));
        UIManager.put("ComboBox.font", font(13, Font.PLAIN));
        UIManager.put("Table.font", font(13, Font.PLAIN));
        UIManager.put("Table.background", CARD);
        UIManager.put("Table.foreground", TEXT);
        UIManager.put("Table.selectionBackground", CARD_ALT);
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("TableHeader.background", SURFACE);
        UIManager.put("TableHeader.foreground", MUTED);
        UIManager.put("ScrollPane.background", CARD);
        UIManager.put("Viewport.background", CARD);
        UIManager.put("List.background", CARD_ALT);
        UIManager.put("List.foreground", TEXT);
        UIManager.put("List.selectionBackground", ACCENT);
        UIManager.put("List.selectionForeground", Color.WHITE);
        UIManager.put("ToolTip.background", CARD_ALT);
        UIManager.put("ToolTip.foreground", TEXT);
        UIManager.put("SplitPane.background", BG);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("Spinner.background", CARD_ALT);
        UIManager.put("Spinner.foreground", TEXT);
    }

    private static String pickFamily() {
        String[] wanted = {"Segoe UI Variable Text", "Segoe UI", "Inter", "Helvetica Neue", "Noto Sans", "Dialog"};
        Set<String> available = new HashSet<>(
                Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String candidate : wanted) {
            if (available.contains(candidate)) {
                return candidate;
            }
        }
        return Font.DIALOG;
    }

    public static Font font(int size, int style) {
        return new Font(FAMILY, style, size);
    }

    public static Font bold(int size) {
        return font(size, Font.BOLD);
    }

    /* ------------------------------------------------------------- typography */

    public static JLabel label(String text, int size, int style, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font(size, style));
        label.setForeground(color);
        // a few pixels of slack stop the final glyph from being clipped by the label bounds
        label.setBorder(new EmptyBorder(0, 0, 0, 10));
        return label;
    }

    public static JLabel muted(String text) {
        return label(text, 12, Font.PLAIN, MUTED);
    }

    public static JLabel heading(String text) {
        return label(text, 24, Font.BOLD, TEXT);
    }

    public static JLabel sectionTitle(String text) {
        return label(text, 15, Font.BOLD, TEXT);
    }

    public static JLabel kicker(String text) {
        JLabel label = label(text.toUpperCase(), 10, Font.BOLD, ACCENT);
        return label;
    }

    /* --------------------------------------------------------------- surfaces */

    public static JPanel panel(Color background) {
        JPanel panel = new JPanel();
        panel.setBackground(background);
        panel.setOpaque(true);
        return panel;
    }

    /** Rounded card with padding, used for every content block. */
    public static JPanel card() {
        return card(new java.awt.BorderLayout());
    }

    public static JPanel card(LayoutManager layout) {
        RoundedPanel panel = new RoundedPanel(layout);
        panel.setBorder(new EmptyBorder(18, 20, 18, 20));
        return panel;
    }

    public static JPanel card(String title, LayoutManager layout) {
        JPanel panel = card(layout);
        panel.add(sectionTitle(title), java.awt.BorderLayout.NORTH);
        return panel;
    }

    public static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color fill;
        private final boolean outline;

        public RoundedPanel(LayoutManager layout) {
            this(layout, CARD, 16, true);
        }

        public RoundedPanel(LayoutManager layout, Color fill, int radius, boolean outline) {
            super(layout);
            this.fill = fill;
            this.radius = radius;
            this.outline = outline;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            if (outline) {
                g2.setColor(new Color(0x2C3846));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /* ---------------------------------------------------------------- buttons */

    public static class RButton extends JButton {
        private final Color base;
        private final Color textColor;
        private boolean hover;

        public RButton(String text, Color base, Color textColor) {
            super(text);
            this.base = base;
            this.textColor = textColor;
            setFont(bold(13));
            setForeground(textColor);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 18, 10, 18));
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

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill = base;
            if (hover && isEnabled()) {
                fill = mix(base, Color.WHITE, 0.12);
            }
            if (!isEnabled()) {
                fill = mix(base, BG, 0.45);
            }
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }

        private static Color mix(Color a, Color b, double ratio) {
            return new Color(
                    (int) (a.getRed() + (b.getRed() - a.getRed()) * ratio),
                    (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * ratio),
                    (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * ratio));
        }
    }

    public static JButton primary(String text, Runnable action) {
        JButton button = new RButton(text, ACCENT, Color.WHITE);
        button.addActionListener(e -> action.run());
        return button;
    }

    public static JButton primary(String text) {
        return new RButton(text, ACCENT, Color.WHITE);
    }

    public static JButton secondary(String text, Runnable action) {
        JButton button = new RButton(text, CARD_ALT, TEXT);
        button.addActionListener(e -> action.run());
        return button;
    }

    public static JButton secondary(String text) {
        return new RButton(text, CARD_ALT, TEXT);
    }

    public static JButton danger(String text) {
        JButton button = new RButton(text, new Color(0x4A1F1F), new Color(0xFFB4AE));
        return button;
    }

    public static JButton ghost(String text, Runnable action) {
        JButton button = new RButton(text, SURFACE, MUTED);
        button.addActionListener(e -> action.run());
        return button;
    }

    /* ------------------------------------------------------------- text input */

    public static JTextField field() {
        JTextField field = new JTextField();
        styleInput(field);
        return field;
    }

    public static JTextField field(String value) {
        JTextField field = field();
        field.setText(value == null ? "" : value);
        return field;
    }

    public static JPasswordField passwordField() {
        JPasswordField field = new JPasswordField();
        styleInput(field);
        return field;
    }

    private static void styleInput(JTextField field) {
        field.setBackground(CARD_ALT);
        field.setForeground(TEXT);
        field.setCaretColor(ACCENT);
        field.setFont(font(13, Font.PLAIN));
        field.setOpaque(true);
        field.setBorder(new CompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(8, 10, 8, 10)));
        field.setPreferredSize(new Dimension(180, 38));
    }

    public static JTextArea textArea() {
        JTextArea area = new JTextArea(3, 20);
        area.setBackground(CARD_ALT);
        area.setForeground(TEXT);
        area.setCaretColor(ACCENT);
        area.setFont(font(13, Font.PLAIN));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(8, 10, 8, 10));
        return area;
    }

    public static void styleCombo(JComboBox<?> combo) {
        combo.setBackground(CARD_ALT);
        combo.setForeground(TEXT);
        combo.setFont(font(13, Font.PLAIN));
        combo.setBorder(new CompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(3, 6, 3, 6)));
        combo.setPreferredSize(new Dimension(180, 38));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, selected, focus);
                label.setText(value == null ? "" : value.toString());
                label.setFont(font(13, Font.PLAIN));
                label.setBackground(selected ? ACCENT : CARD_ALT);
                label.setForeground(selected ? Color.WHITE : TEXT);
                label.setBorder(new EmptyBorder(6, 8, 6, 8));
                return label;
            }
        });
        combo.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                // drawn rather than a glyph: the UI font has no reliable triangle character
                JButton arrow = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(MUTED);
                        int w = 9;
                        int h = 5;
                        int cx = getWidth() / 2;
                        int cy = getHeight() / 2;
                        g2.fillPolygon(new int[]{cx - w / 2, cx + w / 2, cx},
                                new int[]{cy - h / 2, cy - h / 2, cy + h / 2}, 3);
                        g2.dispose();
                    }
                };
                arrow.setPreferredSize(new Dimension(26, 0));
                arrow.setBackground(CARD_ALT);
                arrow.setOpaque(false);
                arrow.setContentAreaFilled(false);
                arrow.setBorder(new EmptyBorder(0, 0, 0, 0));
                arrow.setFocusPainted(false);
                return arrow;
            }

            @Override
            public void paintCurrentValueBackground(Graphics g, java.awt.Rectangle bounds, boolean hasFocus) {
                g.setColor(CARD_ALT);
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }
        });
    }

    public static <T> JComboBox<T> combo(T[] items) {
        JComboBox<T> combo = new JComboBox<>(items);
        styleCombo(combo);
        return combo;
    }

    /** Label above an input, used in the forms. */
    public static JPanel fieldGroup(String label, JComponent input) {
        JPanel group = panel(BG);
        group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));
        group.setOpaque(false);
        JLabel caption = label(label, 11, Font.BOLD, MUTED);
        caption.setBorder(new EmptyBorder(0, 2, 6, 0));
        caption.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        group.add(caption);
        group.add(input);
        return group;
    }

    /* -------------------------------------------------------------- scrolling */

    public static JScrollPane scroll(Component content) {
        JScrollPane pane = new JScrollPane(content);
        pane.setBorder(BorderFactory.createEmptyBorder());
        pane.getViewport().setBackground(CARD);
        pane.setBackground(CARD);
        pane.setOpaque(false);
        JScrollBar bar = pane.getVerticalScrollBar();
        bar.setUnitIncrement(16);
        bar.setBackground(CARD);
        bar.setPreferredSize(new Dimension(10, 0));
        styleScrollBar(bar);
        pane.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 10));
        pane.getHorizontalScrollBar().setUnitIncrement(16);
        pane.getHorizontalScrollBar().setBackground(CARD);
        styleScrollBar(pane.getHorizontalScrollBar());
        return pane;
    }

    /** Thin dark scrollbar without the default arrow buttons. */
    public static void styleScrollBar(JScrollBar bar) {
        bar.setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                thumbColor = new Color(0x3A4757);
                trackColor = CARD;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return hiddenButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return hiddenButton();
            }

            private JButton hiddenButton() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                button.setMinimumSize(new Dimension(0, 0));
                button.setMaximumSize(new Dimension(0, 0));
                button.setBorder(new EmptyBorder(0, 0, 0, 0));
                return button;
            }

            @Override
            protected void paintTrack(Graphics g, JComponent c, java.awt.Rectangle bounds) {
                g.setColor(CARD);
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, java.awt.Rectangle bounds) {
                if (bounds.width <= 0 || bounds.height <= 0) {
                    return;
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int width = Math.min(6, bounds.width);
                g2.setColor(new Color(0x3E4C5E));
                g2.fillRoundRect(bounds.x + (bounds.width - width) / 2, bounds.y + 2,
                        width, Math.max(8, bounds.height - 4), 6, 6);
                g2.dispose();
            }
        });
    }

    /* ----------------------------------------------------------------- tables */

    public static void styleTable(JTable table) {
        table.setRowHeight(42);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setBackground(CARD);
        table.setForeground(TEXT);
        table.setFont(font(13, Font.PLAIN));
        table.setSelectionBackground(new Color(0x2B3644));
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(false);
        table.setFocusable(false);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        table.getTableHeader().setDefaultRenderer(new HeaderRenderer());
        table.setDefaultRenderer(Object.class, new BodyRenderer());
        table.setDefaultRenderer(Number.class, new BodyRenderer());
    }

    public static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, false, false, row, column);
            label.setText(value == null ? "" : value.toString().toUpperCase());
            label.setFont(font(10, Font.BOLD));
            label.setForeground(MUTED);
            label.setBackground(SURFACE);
            label.setBorder(new CompoundBorder(
                    new LineBorder(BORDER, 0, false),
                    new EmptyBorder(0, 14, 0, 14)));
            return label;
        }
    }

    public static class BodyRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, selected, false, row, column);
            label.setText(value == null ? "" : value.toString());
            label.setFont(font(13, Font.PLAIN));
            label.setBorder(new EmptyBorder(0, 14, 0, 14));
            label.setOpaque(true);
            if (selected) {
                label.setBackground(table.getSelectionBackground());
                label.setForeground(TEXT);
            } else {
                label.setBackground(row % 2 == 0 ? CARD : new Color(0x1E2732));
                label.setForeground(TEXT);
            }
            return label;
        }
    }

    /** Renders a coloured status pill instead of plain text. */
    public static class PillRenderer implements TableCellRenderer {
        private final Pill pill = new Pill();

        private static final class Pill extends JPanel {
            private String text = "";
            private Color pillColor = MUTED;

            Pill() {
                setOpaque(false);
            }

            void update(String text, Color pillColor, Color rowColor) {
                this.text = text;
                this.pillColor = pillColor;
                setBackground(rowColor);
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setFont(font(11, Font.BOLD));
                FontMetrics fm = g2.getFontMetrics();
                int width = Math.min(getWidth() - 20, fm.stringWidth(text) + 22);
                int height = 24;
                int x = 14;
                int y = (getHeight() - height) / 2;
                g2.setColor(new Color(pillColor.getRed(), pillColor.getGreen(), pillColor.getBlue(), 40));
                g2.fillRoundRect(x, y, width, height, 12, 12);
                g2.setColor(pillColor);
                g2.drawString(text, x + 11, y + 16);
                g2.dispose();
            }
        }

        public static Color colorFor(String status) {
            if (status == null) {
                return MUTED;
            }
            return switch (status.toUpperCase()) {
                case "ACTIVE", "GOOD", "PAID", "COMPLETED" -> SUCCESS;
                case "EXPIRING", "SERVICE DUE", "PENDING", "FROZEN" -> WARN;
                case "EXPIRED", "NEEDS REPAIR", "INACTIVE", "OVERDUE" -> DANGER;
                default -> MUTED;
            };
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            String text = value == null ? "" : value.toString();
            Color rowColor = selected ? table.getSelectionBackground()
                    : row % 2 == 0 ? CARD : new Color(0x1E2732);
            pill.update(text, colorFor(text), rowColor);
            return pill;
        }
    }

    public static void pillColumn(JTable table, int columnIndex) {
        table.getColumnModel().getColumn(columnIndex).setCellRenderer(new PillRenderer());
    }

    /* --------------------------------------------------------------- messages */

    public static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Something went wrong", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "MuscleHunters Gym", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Please confirm",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /* --------------------------------------------------------------- printing */

    public static String money(double value) {
        return currency + " " + new DecimalFormat("#,##0.00").format(value);
    }

    public static String moneyShort(double value) {
        if (Math.abs(value) >= 1_000_000) {
            return currency + " " + new DecimalFormat("#,##0.0").format(value / 1_000_000) + "M";
        }
        if (Math.abs(value) >= 1_000) {
            return currency + " " + new DecimalFormat("#,##0.0").format(value / 1_000) + "K";
        }
        return currency + " " + new DecimalFormat("#,##0").format(value);
    }

    public static String date(LocalDate date) {
        return date == null ? "—" : date.format(DATE_FMT);
    }

    public static String dateTime(LocalDateTime dateTime) {
        return dateTime == null ? "—" : dateTime.format(DATE_FMT) + " · " + dateTime.format(TIME_FMT);
    }

    public static String time(LocalDateTime dateTime) {
        return dateTime == null ? "—" : dateTime.format(TIME_FMT);
    }

    /* ------------------------------------------------------------ composites */

    /** KPI tile with a coloured accent rule. */
    public static JPanel statCard(String label, String value, String note, Color accent) {
        JPanel card = card(new java.awt.BorderLayout());
        card.setBorder(new EmptyBorder(18, 20, 18, 20));
        JPanel left = panel(CARD);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);
        left.setBorder(new EmptyBorder(0, 14, 0, 0));

        JLabel caption = label(label.toUpperCase(), 10, Font.BOLD, MUTED);
        JLabel big = label(value, 26, Font.BOLD, TEXT);
        JLabel sub = label(note, 11, Font.PLAIN, MUTED);
        big.setBorder(new EmptyBorder(6, 0, 4, 0));
        left.add(caption);
        left.add(big);
        left.add(sub);

        JPanel stripe = new JPanel();
        stripe.setPreferredSize(new Dimension(4, 0));
        stripe.setBackground(accent);

        card.add(stripe, java.awt.BorderLayout.WEST);
        card.add(left, java.awt.BorderLayout.CENTER);
        return card;
    }

    public static JPanel gap(int width, int height) {
        JPanel gap = panel(BG);
        gap.setOpaque(false);
        gap.setPreferredSize(new Dimension(width, height));
        return gap;
    }

    public static Component strut(int height) {
        return Box.createVerticalStrut(height);
    }

    public static Border padding(int top, int left, int bottom, int right) {
        return new EmptyBorder(top, left, bottom, right);
    }

    public static JLabel centered(JLabel label) {
        label.setHorizontalAlignment(SwingConstants.CENTER);
        return label;
    }

    public static JPanel row(Component... components) {
        JPanel row = panel(BG);
        row.setOpaque(false);
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        for (int i = 0; i < components.length; i++) {
            row.add(components[i]);
            if (i < components.length - 1) {
                row.add(Box.createHorizontalStrut(10));
            }
        }
        return row;
    }

    public static void setInsets(JComponent component, Insets insets) {
        component.setBorder(new EmptyBorder(insets));
    }
}
