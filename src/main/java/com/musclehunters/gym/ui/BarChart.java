package com.musclehunters.gym.ui;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.Map;

/** Lightweight rounded bar chart drawn with Java2D. */
public class BarChart extends JPanel {

    private Map<String, Double> data = new LinkedHashMap<>();

    public BarChart() {
        setOpaque(false);
    }

    public void setData(Map<String, Double> data) {
        this.data = data == null ? new LinkedHashMap<>() : data;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int left = 8;
        int right = 8;
        int top = 28;
        int bottom = 26;
        int chartHeight = height - top - bottom;

        if (data.isEmpty() || chartHeight <= 10) {
            g2.setColor(Ui.MUTED);
            g2.setFont(Ui.font(12, java.awt.Font.PLAIN));
            g2.drawString("No revenue recorded yet", left, height / 2);
            g2.dispose();
            return;
        }

        double max = data.values().stream().mapToDouble(Double::doubleValue).max().orElse(1);
        if (max <= 0) {
            max = 1;
        }

        int count = data.size();
        int slot = (width - left - right) / count;
        int barWidth = Math.min(52, Math.max(18, slot / 2));
        int index = 0;

        // horizontal grid lines
        g2.setStroke(new BasicStroke(1f));
        for (int i = 0; i <= 3; i++) {
            int y = top + chartHeight - (chartHeight * i / 3);
            g2.setColor(new Color(0x2C3846));
            g2.drawLine(left, y, width - right, y);
        }

        for (Map.Entry<String, Double> entry : data.entrySet()) {
            int x = left + slot * index + (slot - barWidth) / 2;
            int barHeight = (int) Math.round(entry.getValue() / max * (chartHeight - 18));
            if (barHeight < 4) {
                barHeight = 4;
            }
            int y = top + chartHeight - barHeight;

            g2.setColor(new Color(0xFF5C1A));
            g2.fillRoundRect(x, y, barWidth, barHeight, 8, 8);
            if (barHeight > 12) {
                g2.setColor(new Color(0xFF8B54, true));
                g2.fillRoundRect(x, y, barWidth, Math.min(10, barHeight), 8, 8);
            }

            g2.setFont(Ui.font(10, java.awt.Font.BOLD));
            g2.setColor(Ui.TEXT);
            String value = Ui.moneyShort(entry.getValue());
            FontMetrics fm = g2.getFontMetrics();
            if (fm.stringWidth(value) < slot + 10) {
                g2.drawString(value, x + (barWidth - fm.stringWidth(value)) / 2, y - 8);
            }

            g2.setFont(Ui.font(11, java.awt.Font.PLAIN));
            g2.setColor(Ui.MUTED);
            FontMetrics labelMetrics = g2.getFontMetrics();
            g2.drawString(entry.getKey(),
                    x + (barWidth - labelMetrics.stringWidth(entry.getKey())) / 2,
                    top + chartHeight + 18);
            index++;
        }
        g2.dispose();
    }
}
