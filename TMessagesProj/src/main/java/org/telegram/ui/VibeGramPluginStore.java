package org.telegram.ui;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

/** Data-only plugin manifests: no script execution, network, reflection or Telegram data access. */
final class VibeGramPluginStore {
    static final int MAX_BYTES = 16384;
    static final int MAX_PLUGINS = 24;
    private static final String STORE = "vibegram_plugins_v1";
    private final SharedPreferences prefs;

    VibeGramPluginStore(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(STORE, Context.MODE_PRIVATE);
    }

    static final class Plugin {
        final String id, name, version, author, action;
        final boolean enabled;
        Plugin(String id, String name, String version, String author, String action, boolean enabled) {
            this.id = id; this.name = name; this.version = version; this.author = author;
            this.action = action; this.enabled = enabled;
        }
        Plugin enabled(boolean value) {
            return new Plugin(id, name, version, author, action, value);
        }
        JSONObject json() throws JSONException {
            return new JSONObject().put("api", 1).put("id", id).put("name", name)
                    .put("version", version).put("author", author).put("action", action)
                    .put("enabled", enabled);
        }
    }

    private static String field(JSONObject obj, String key, int max) throws JSONException {
        Object value = obj.get(key);
        if (!(value instanceof String)) throw new JSONException("Invalid " + key);
        String s = ((String) value).trim();
        if (s.isEmpty() || s.length() > max || s.matches("(?s).*\\p{C}.*")) throw new JSONException("Invalid " + key);
        return s;
    }

    static Plugin parse(String source) throws JSONException {
        JSONObject obj = new JSONObject(source);
        if (!(obj.opt("api") instanceof Integer) || obj.getInt("api") != 1) throw new JSONException("Unsupported API; expected 1");
        java.util.Iterator<String> keys = obj.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            if (!key.matches("api|id|name|version|author|action")) throw new JSONException("Unsupported manifest field");
        }
        String id = field(obj, "id", 80);
        if (!id.matches("[a-z][a-z0-9._-]{2,79}")) throw new JSONException("Invalid id");
        String action = field(obj, "action", 32);
        if (!action.matches("chat_settings|privacy_settings|power_settings")) throw new JSONException("Unsupported action");
        return new Plugin(id, field(obj, "name", 64), field(obj, "version", 24), field(obj, "author", 64), action, false);
    }

    List<Plugin> list() {
        ArrayList<Plugin> result = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(prefs.getString("plugins", "[]"));
            if (array.length() > MAX_PLUGINS) throw new JSONException("Too many plugins");
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                boolean enabled = obj.optBoolean("enabled", false);
                obj.remove("enabled");
                result.add(parse(obj.toString()).enabled(enabled));
            }
        } catch (JSONException e) {
            result.clear();
            log("Stored plugin manifests could not be read.");
        }
        return result;
    }

    boolean safeMode() { return prefs.getBoolean("safe_mode", false); }
    void setSafeMode(boolean value) {
        prefs.edit().putBoolean("safe_mode", value).apply();
        log(value ? "Safe mode enabled." : "Safe mode disabled.");
    }

    private void save(List<Plugin> plugins) throws JSONException {
        JSONArray array = new JSONArray();
        for (Plugin plugin : plugins) array.put(plugin.json());
        prefs.edit().putString("plugins", array.toString()).apply();
    }

    void install(Plugin plugin) throws JSONException {
        List<Plugin> plugins = list();
        for (Plugin existing : plugins) {
            if (existing.id.equals(plugin.id)) throw new JSONException("Plugin ID already installed; remove it first");
        }
        if (plugins.size() >= MAX_PLUGINS) throw new JSONException("Plugin limit reached");
        plugins.add(plugin.enabled(false));
        save(plugins);
        log("Installed " + plugin.id + " (disabled).");
    }

    Plugin find(String id) {
        for (Plugin p : list()) if (p.id.equals(id)) return p;
        return null;
    }

    void setEnabled(String id, boolean enabled) throws JSONException {
        List<Plugin> plugins = list();
        for (int i = 0; i < plugins.size(); i++) {
            if (plugins.get(i).id.equals(id)) {
                plugins.set(i, plugins.get(i).enabled(enabled));
                save(plugins);
                log((enabled ? "Enabled " : "Disabled ") + id);
                return;
            }
        }
        throw new JSONException("Plugin not installed");
    }

    void remove(String id) throws JSONException {
        List<Plugin> plugins = list();
        for (int i = 0; i < plugins.size(); i++) {
            if (plugins.get(i).id.equals(id)) {
                plugins.remove(i);
                save(plugins);
                log("Removed " + id);
                return;
            }
        }
        throw new JSONException("Plugin not installed");
    }

    String logs() { return prefs.getString("logs", ""); }
    void clearLogs() { prefs.edit().remove("logs").apply(); }
    void log(String message) {
        String next = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.ROOT)
                .format(new java.util.Date()) + "  " + message + "\n" + logs();
        prefs.edit().putString("logs", next.substring(0, Math.min(next.length(), 8192))).apply();
    }

    static String example() {
        return "{\"api\":1,\"id\":\"vibegram.example.privacy\",\"name\":\"Privacy shortcut\","
                + "\"version\":\"1.0\",\"author\":\"VibeGram\",\"action\":\"privacy_settings\"}";
    }
}
