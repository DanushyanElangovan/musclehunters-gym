package com.musclehunters.gym.ui.panels;

import com.musclehunters.gym.ui.HBar;
import com.musclehunters.gym.ui.Page;
import com.musclehunters.gym.ui.Ui;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.text.DecimalFormat;

/** BMI / BMR / TDEE calculator used during member onboarding. */
public class ToolsPanel extends JPanel implements Page {

    private static final String[] ACTIVITY = {
            "Sedentary — desk job, little exercise",
            "Light — 1–3 sessions a week",
            "Moderate — 3–5 sessions a week",
            "Very active — 6–7 sessions a week",
            "Athlete — twice daily training",
    };
    private static final double[] FACTORS = {1.2, 1.375, 1.55, 1.725, 1.9};

    private final JComboBox<String> gender = Ui.combo(new String[]{"Male", "Female"});
    private final JTextField age = Ui.field("28");
    private final JTextField height = Ui.field("175");
    private final JTextField weight = Ui.field("75");
    private final JComboBox<String> activity = Ui.combo(ACTIVITY);
    private final JLabel error = Ui.label(" ", 12, Font.PLAIN, Ui.DANGER);

    private final JLabel bmiValue = Ui.label("—", 46, Font.BOLD, Ui.TEXT);
    private final JLabel bmiCategory = Ui.label(" ", 13, Font.BOLD, Ui.MUTED);
    private final HBar bmiBar = new HBar(0, Ui.ACCENT);
    private final JLabel bmrValue = Ui.label("—", 22, Font.BOLD, Ui.TEXT);
    private final JLabel tdeeValue = Ui.label("—", 22, Font.BOLD, Ui.TEXT);
    private final JLabel cutValue = Ui.label("—", 18, Font.BOLD, Ui.TEXT);
    private final JLabel maintainValue = Ui.label("—", 18, Font.BOLD, Ui.TEXT);
    private final JLabel bulkValue = Ui.label("—", 18, Font.BOLD, Ui.TEXT);

    public ToolsPanel() {
        setLayout(new BorderLayout(16, 0));
        setBackground(Ui.BG);
        setBorder(new EmptyBorder(4, 4, 4, 4));
        add(form(), BorderLayout.WEST);
        add(results(), BorderLayout.CENTER);
        activity.setSelectedIndex(2);
    }

    private JPanel form() {
        JPanel card = Ui.card(new BorderLayout());
        card.setPreferredSize(new Dimension(390, 0));

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JLabel title = Ui.sectionTitle("Member assessment");
        JLabel hint = Ui.muted("Estimates use the Mifflin–St Jeor equation.");
        title.setAlignmentX(LEFT_ALIGNMENT);
        hint.setAlignmentX(LEFT_ALIGNMENT);
        hint.setBorder(new EmptyBorder(4, 0, 18, 0));

        body.add(title);
        body.add(hint);
        body.add(group("Gender", gender));
        body.add(Box.createVerticalStrut(12));
        body.add(group("Age (years)", age));
        body.add(Box.createVerticalStrut(12));
        body.add(group("Height (cm)", height));
        body.add(Box.createVerticalStrut(12));
        body.add(group("Weight (kg)", weight));
        body.add(Box.createVerticalStrut(12));

        JPanel activityGroup = Ui.fieldGroup("Activity level", activity);
        activityGroup.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        body.add(activityGroup);
        body.add(Box.createVerticalStrut(18));

        javax.swing.JButton calculate = Ui.primary("Calculate", this::calculate);
        calculate.setAlignmentX(LEFT_ALIGNMENT);
        calculate.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        body.add(calculate);
        error.setAlignmentX(LEFT_ALIGNMENT);
        error.setBorder(new EmptyBorder(10, 0, 0, 0));
        body.add(error);

        card.add(body, BorderLayout.NORTH);
        return card;
    }

    private JPanel group(String label, javax.swing.JComponent input) {
        JPanel panel = Ui.fieldGroup(label, input);
        panel.setAlignmentX(LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        return panel;
    }

    private JPanel results() {
        JPanel column = new JPanel(new BorderLayout(0, 16));
        column.setOpaque(false);

        JPanel bmiCard = Ui.card(new BorderLayout(0, 10));
        JPanel bmiHead = new JPanel();
        bmiHead.setOpaque(false);
        bmiHead.setLayout(new BoxLayout(bmiHead, BoxLayout.X_AXIS));
        JPanel bmiText = new JPanel();
        bmiText.setOpaque(false);
        bmiText.setLayout(new BoxLayout(bmiText, BoxLayout.Y_AXIS));
        bmiText.add(Ui.label("BODY MASS INDEX", 10, Font.BOLD, Ui.MUTED));
        bmiText.add(bmiValue);
        bmiText.add(bmiCategory);
        bmiCategory.setBorder(new EmptyBorder(2, 0, 0, 0));
        bmiHead.add(bmiText);
        bmiHead.add(Box.createHorizontalGlue());
        bmiCard.add(bmiHead, BorderLayout.NORTH);
        bmiBar.setPreferredSize(new Dimension(0, 10));
        bmiCard.add(bmiBar, BorderLayout.CENTER);
        JPanel scale = new JPanel(new GridLayout(1, 4));
        scale.setOpaque(false);
        scale.setBorder(new EmptyBorder(8, 0, 0, 0));
        for (String label : new String[]{"Under 18.5", "18.5–24.9", "25–29.9", "30+"}) {
            JLabel item = Ui.label(label, 10, Font.PLAIN, Ui.MUTED);
            item.setHorizontalAlignment(JLabel.CENTER);
            scale.add(item);
        }
        bmiCard.add(scale, BorderLayout.SOUTH);
        column.add(bmiCard, BorderLayout.NORTH);

        JPanel energy = Ui.card(new BorderLayout(0, 14));
        energy.add(Ui.sectionTitle("Daily energy needs"), BorderLayout.NORTH);
        JPanel numbers = new JPanel(new GridLayout(1, 2, 16, 0));
        numbers.setOpaque(false);
        numbers.add(energyTile("BASAL METABOLIC RATE", bmrValue, "Calories at complete rest"));
        numbers.add(energyTile("MAINTENANCE (TDEE)", tdeeValue, "With activity factored in"));

        JPanel targets = new JPanel(new GridLayout(1, 3, 12, 0));
        targets.setOpaque(false);
        targets.add(target("Fat loss", cutValue, Ui.WARN));
        targets.add(target("Maintain", maintainValue, Ui.SUCCESS));
        targets.add(target("Muscle gain", bulkValue, Ui.ACCENT));

        JPanel stack = Ui.panel(Ui.CARD);
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        numbers.setAlignmentX(LEFT_ALIGNMENT);
        targets.setAlignmentX(LEFT_ALIGNMENT);
        numbers.setMaximumSize(new Dimension(Integer.MAX_VALUE, 104));
        targets.setMaximumSize(new Dimension(Integer.MAX_VALUE, 88));
        stack.add(numbers);
        stack.add(Box.createVerticalStrut(14));
        stack.add(targets);
        stack.add(Box.createVerticalGlue());
        energy.add(stack, BorderLayout.CENTER);
        column.add(energy, BorderLayout.CENTER);

        JLabel note = Ui.muted("Estimates only — pair with an in-person assessment and a coach's plan.");
        column.add(note, BorderLayout.SOUTH);
        return column;
    }

    private JPanel energyTile(String label, JLabel value, String note) {
        JPanel tile = new JPanel(new BorderLayout(0, 4));
        tile.setBackground(Ui.SURFACE);
        tile.setBorder(new EmptyBorder(16, 16, 16, 16));
        tile.setOpaque(true);
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(Ui.label(label, 10, Font.BOLD, Ui.MUTED));
        text.add(value);
        text.add(Ui.muted(note));
        tile.add(text, BorderLayout.CENTER);
        return tile;
    }

    private JPanel target(String title, JLabel value, Color accent) {
        JPanel tile = new JPanel(new BorderLayout(0, 6));
        tile.setBackground(Ui.SURFACE);
        tile.setOpaque(true);
        tile.setBorder(new EmptyBorder(14, 16, 14, 16));
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel header = Ui.label(title.toUpperCase(), 10, Font.BOLD, accent);
        text.add(header);
        text.add(value);
        tile.add(text, BorderLayout.CENTER);
        return tile;
    }

    @Override
    public void onShow() {
        if (bmiValue.getText().equals("—")) {
            calculate();
        }
    }

    private void calculate() {
        try {
            int years = Integer.parseInt(age.getText().trim());
            double cm = Double.parseDouble(height.getText().trim().replace(",", ""));
            double kg = Double.parseDouble(weight.getText().trim().replace(",", ""));
            if (years < 10 || years > 100) {
                throw new IllegalArgumentException("Age should be between 10 and 100.");
            }
            if (cm < 100 || cm > 250) {
                throw new IllegalArgumentException("Height should be between 100 and 250 cm.");
            }
            if (kg < 25 || kg > 350) {
                throw new IllegalArgumentException("Weight should be between 25 and 350 kg.");
            }
            error.setText(" ");

            double meters = cm / 100;
            double bmi = kg / (meters * meters);
            double bmr = 10 * kg + 6.25 * cm - 5 * years
                    + ("Male".equals(gender.getSelectedItem()) ? 5 : -161);
            double tdee = bmr * FACTORS[Math.max(0, activity.getSelectedIndex())];

            DecimalFormat whole = new DecimalFormat("#,##0");
            DecimalFormat oneDecimal = new DecimalFormat("0.0");

            bmiValue.setText(oneDecimal.format(bmi));
            bmiCategory.setText(category(bmi));
            bmiCategory.setForeground(categoryColor(bmi));
            bmiBar.setFraction((bmi - 15) / 25);
            bmiBar.setColor(categoryColor(bmi));
            bmrValue.setText(whole.format(bmr) + " kcal");
            tdeeValue.setText(whole.format(tdee) + " kcal");
            cutValue.setText(whole.format(tdee - 500) + " kcal");
            maintainValue.setText(whole.format(tdee) + " kcal");
            bulkValue.setText(whole.format(tdee + 300) + " kcal");
        } catch (NumberFormatException e) {
            error.setText("Age, height and weight must be numbers.");
        } catch (IllegalArgumentException e) {
            error.setText(e.getMessage());
        }
    }

    private static String category(double bmi) {
        if (bmi < 18.5) {
            return "UNDERWEIGHT";
        }
        if (bmi < 25) {
            return "HEALTHY RANGE";
        }
        if (bmi < 30) {
            return "OVERWEIGHT";
        }
        return "OBESE";
    }

    private static Color categoryColor(double bmi) {
        if (bmi < 18.5) {
            return Ui.WARN;
        }
        if (bmi < 25) {
            return Ui.SUCCESS;
        }
        if (bmi < 30) {
            return Ui.WARN;
        }
        return Ui.DANGER;
    }
}
