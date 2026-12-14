package com.musclehunters.gym.ui.dialogs;

import com.musclehunters.gym.ui.Ui;

import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Window;

/** Common chrome for the modal forms: header, body, error line and footer. */
public abstract class FormDialog extends JDialog {

    protected final JLabel errorLabel = Ui.label(" ", 12, Font.PLAIN, Ui.DANGER);
    private final JPanel root = new JPanel(new BorderLayout());
    private final JPanel body = new JPanel(new BorderLayout());
    protected boolean saved;

    protected FormDialog(Window owner, String title, String eyebrow, String subtitle) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        root.setBackground(Ui.BG);
        root.setBorder(new EmptyBorder(24, 28, 20, 28));

        JPanel header = Ui.panel(Ui.BG);
        header.setLayout(new javax.swing.BoxLayout(header, javax.swing.BoxLayout.Y_AXIS));
        JLabel kicker = Ui.kicker(eyebrow);
        JLabel heading = Ui.label(title, 22, Font.BOLD, Ui.TEXT);
        heading.setBorder(new EmptyBorder(4, 0, 4, 0));
        JLabel sub = Ui.muted(subtitle);
        header.add(kicker);
        header.add(heading);
        header.add(sub);

        body.setBackground(Ui.BG);
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(20, 0, 0, 0));

        root.add(header, BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        setContentPane(root);
        getContentPane().setBackground(Ui.BG);
    }

    protected void setForm(JComponent form) {
        JScrollPane pane = Ui.scroll(form);
        pane.setOpaque(false);
        pane.getViewport().setOpaque(false);
        body.add(pane, BorderLayout.CENTER);
        body.add(errorLabel, BorderLayout.SOUTH);
    }

    protected void setFooter(JComponent footer) {
        root.add(footer, BorderLayout.SOUTH);
    }

    protected void showError(String message) {
        errorLabel.setText(message == null || message.isBlank() ? " " : message);
    }

    protected void finish() {
        saved = true;
        dispose();
    }

    public boolean saved() {
        return saved;
    }

    protected void present(int width, int height) {
        setMinimumSize(new Dimension(width, Math.min(height, 720)));
        setSize(width, Math.min(height, 720));
        setLocationRelativeTo(getOwner());
    }
}
