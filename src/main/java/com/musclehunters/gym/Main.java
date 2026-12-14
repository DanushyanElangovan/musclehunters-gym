package com.musclehunters.gym;

import com.musclehunters.gym.dao.SettingsDao;
import com.musclehunters.gym.db.Database;
import com.musclehunters.gym.ui.LoginFrame;
import com.musclehunters.gym.ui.Ui;

import javax.swing.SwingUtilities;
import java.util.Map;

/** Entry point: prepares the database and shows the sign-in screen. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Ui.install();
            try {
                Database.init();
                Map<String, String> settings = new SettingsDao().all();
                Ui.currency = settings.getOrDefault("gym.currency", "Rs.");
                Ui.gymName = settings.getOrDefault("gym.name", "MUSCLEHUNTERS GYM");
                Ui.gymTagline = settings.getOrDefault("gym.tagline", Ui.gymTagline);
            } catch (Exception e) {
                Ui.error(null, "The gym database could not be opened.\n\n" + e.getMessage());
                return;
            }
            new LoginFrame().setVisible(true);
        });
    }
}
