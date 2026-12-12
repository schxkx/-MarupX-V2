package org.telegram.messenger;
import android.content.Context;
import android.content.SharedPreferences;

public final class VibeGramGhost {
    private VibeGramGhost() {}
    private static SharedPreferences prefs(int account) {
        long user = UserConfig.getInstance(account).getClientUserId();
        return ApplicationLoader.applicationContext.getSharedPreferences("vibegram_ghost_" + user, Context.MODE_PRIVATE);
    }
    public static boolean get(int account, String key) {
        if (ApplicationLoader.applicationContext == null || UserConfig.getInstance(account).getClientUserId() == 0) return false;
        boolean defaultValue = key.equals("online") || key.equals("read") || key.equals("typing") || key.equals("record") || key.equals("upload") || key.equals("story");
        return prefs(account).getBoolean(key, defaultValue);
    }
    public static void set(int account, String key, boolean value) {
        if (ApplicationLoader.applicationContext == null || UserConfig.getInstance(account).getClientUserId() == 0) return;
        SharedPreferences.Editor editor = prefs(account).edit().putBoolean(key, value);
        // The visibility options are mutually exclusive when Ghost Mode is active.
        if (value && key.equals("always")) {
            editor.putBoolean("random", false);
            if (get(account, "enabled")) editor.putBoolean("online", false);
        }
        if (value && key.equals("random")) {
            editor.putBoolean("always", false);
            if (get(account, "enabled")) editor.putBoolean("online", false);
        }
        if (value && (key.equals("online") && get(account, "enabled")
                || key.equals("enabled") && get(account, "online"))) {
            editor.putBoolean("always", false).putBoolean("random", false);
        }
        editor.apply();
    }
    public static boolean hidden(int account, String key) { return get(account, "enabled") && get(account, key); }
    public static boolean hideAction(int account, int action) {
        switch (action) {
            case 0: case 10: return hidden(account, "typing");
            case 1: case 7: return hidden(account, "record");
            case 3: case 4: case 5: case 8: case 9: return hidden(account, "upload");
            default: return false;
        }
    }
    public static boolean releaseOnSend(int account, boolean reply) {
        return hidden(account,"read") && (get(account,"read_send") || reply && get(account,"read_reply"));
    }
    public static boolean appearOnline(int account, boolean normal) {
        if (hidden(account, "online")) return false;
        if (get(account, "always")) return true;
        if (get(account, "random")) {
            long slot = android.os.SystemClock.elapsedRealtime() / 70000L;
            long mixed = (slot + 31L * account) * 1103515245L + 12345L;
            return ((mixed >>> 16) & 3L) < 2;
        }
        return normal;
    }
}
