package config;

import model.User;
import java.util.prefs.Preferences;

// Menyimpan user yang sedang login + target celengan (disimpan per user di komputer ini)
public class Sesi {
    public static User user;
    private static final Preferences PREF = Preferences.userRoot().node("keuangan_anak_kost");

    public static double getTarget() {
        return PREF.getDouble("target_" + user.getId(), 1_000_000);
    }

    public static void setTarget(double target) {
        PREF.putDouble("target_" + user.getId(), target);
    }
}
