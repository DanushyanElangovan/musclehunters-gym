package com.musclehunters.gym.ui;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Slim horizontal bar showing a fraction between 0 and 1. */
public class HBar extends JComponent {

    private double fraction;
    private Color color;

    public HBar(double fraction, Color color) {
        setFractionInternal(fraction);
        this.color = color;
        setOpaque(false);
    }

    public void setFraction(double fraction) {
        setFractionInternal(fraction);
        repaint();
    }

    public void setColor(Color color) {
        this.color = color;
        repaint();
    }

    private void setFractionInternal(double value) {
        this.fraction = Math.max(0, Math.min(1, value));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int width = getWidth();
        int height = Math.max(6, getHeight());
        g2.setColor(new Color(0x2C3846));
        g2.fillRoundRect(0, 0, width, height, height, height);
        int filled = (int) Math.round(width * fraction);
        if (filled > 0) {
            g2.setColor(color);
            g2.fillRoundRect(0, 0, Math.max(filled, height), height, height, height);
        }
        g2.dispose();
    }
}
