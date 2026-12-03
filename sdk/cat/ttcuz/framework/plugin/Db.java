package cat.ttcuz.framework.plugin;

import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONObject;

/**
 * A plugin's own key-value store (API 5, permission "db"): strings, numbers, flags and JSON objects, kept on the phone
 * apart from the plugin's settings. Each write is saved at once; reads are instant.
 */
public final class Db {
    /** Told when a key changes, with its new value (null when it was removed). */
    public interface Watch { void changed(String value); }

    private final SharedPreferences store;
    private final List<SharedPreferences.OnSharedPreferenceChangeListener> watching = new ArrayList<>();

    Db(SharedPreferences store) { this.store = store; }

    public String get(String key, String fallback) { Object v = store.getAll().get(key); return v == null ? fallback : String.valueOf(v); }
    public long getLong(String key, long fallback) { try { return Long.parseLong(get(key, String.valueOf(fallback))); } catch (NumberFormatException e) { return fallback; } }
    public boolean getBoolean(String key, boolean fallback) { String v = get(key, null); return v == null ? fallback : Boolean.parseBoolean(v); }

    public Db put(String key, String value) { check(key); store.edit().putString(key, value).apply(); return this; }
    public Db put(String key, long value) { return put(key, String.valueOf(value)); }
    public Db put(String key, boolean value) { return put(key, String.valueOf(value)); }

    /** A JSON object kept under a key; null when there is none or it does not parse. */
    public JSONObject getJson(String key) { String v = get(key, null); if (v == null) return null; try { return new JSONObject(v); } catch (Exception e) { return null; } }
    public Db putJson(String key, JSONObject value) { return put(key, value == null ? null : value.toString()); }

    public Db remove(String key) { store.edit().remove(key).apply(); return this; }
    public Db clear() { store.edit().clear().apply(); return this; }
    public boolean has(String key) { return store.contains(key); }

    /** Every key starting with prefix ("" for all), sorted. */
    public List<String> keys(String prefix) {
        List<String> out = new ArrayList<>();
        for (String key : store.getAll().keySet()) if (prefix == null || key.startsWith(prefix)) out.add(key);
        java.util.Collections.sort(out);
        return out;
    }

    /** Calls back on the main thread whenever this key is written or removed, until the plugin stops. */
    public void watch(final String key, final Watch watch) {
        SharedPreferences.OnSharedPreferenceChangeListener listener = (prefs, changed) -> {
            if (key.equals(changed)) watch.changed(get(key, null));
        };
        synchronized (watching) { watching.add(listener); }
        store.registerOnSharedPreferenceChangeListener(listener);
    }

    void close() {
        synchronized (watching) {
            for (SharedPreferences.OnSharedPreferenceChangeListener l : watching) store.unregisterOnSharedPreferenceChangeListener(l);
            watching.clear();
        }
    }

    private static void check(String key) {
        if (key == null || key.isEmpty() || key.length() > 200) throw new IllegalArgumentException("Invalid db key");
    }
}
