package com.musclehunters.gym.util;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.TableModel;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/** Writes the visible rows of a table to a CSV file. */
public final class CsvExporter {

    private CsvExporter() {
    }

    /** Opens a save dialog and exports the table. Returns the chosen file, or null when cancelled. */
    public static File export(JTable table, String suggestedName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export to CSV");
        chooser.setSelectedFile(new File(suggestedName));
        if (chooser.showSaveDialog(table) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File target = chooser.getSelectedFile();
        if (!target.getName().toLowerCase().endsWith(".csv")) {
            target = new File(target.getParentFile(), target.getName() + ".csv");
        }
        try {
            Files.writeString(target.toPath(), toCsv(table.getModel()), StandardCharsets.UTF_8);
            JOptionPane.showMessageDialog(table, "Exported " + table.getRowCount() + " rows to\n" + target,
                    "Export complete", JOptionPane.INFORMATION_MESSAGE);
            return target;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(table, "Could not write the file: " + e.getMessage(),
                    "Export failed", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    public static String toCsv(TableModel model) {
        StringBuilder out = new StringBuilder();
        List<String> headers = new ArrayList<>();
        for (int col = 0; col < model.getColumnCount(); col++) {
            headers.add(escape(model.getColumnName(col)));
        }
        out.append(String.join(",", headers)).append('\n');
        for (int row = 0; row < model.getRowCount(); row++) {
            List<String> cells = new ArrayList<>();
            for (int col = 0; col < model.getColumnCount(); col++) {
                Object value = model.getValueAt(row, col);
                cells.add(escape(value == null ? "" : value.toString()));
            }
            out.append(String.join(",", cells)).append('\n');
        }
        return out.toString();
    }

    private static String escape(String value) {
        String clean = value.replace("\"", "\"\"");
        if (clean.contains(",") || clean.contains("\"") || clean.contains("\n")) {
            return "\"" + clean + "\"";
        }
        return clean;
    }
}
