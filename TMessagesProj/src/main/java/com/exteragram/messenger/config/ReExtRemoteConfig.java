/*

 This is the source code of Re:Ext for Android.

 Based on exteraGram (Copyright @exteraGram, 2022-2026).
 Licensed under the GNU GPL v. 3 or later, with the additional terms
 in ADDITIONAL_TERMS.md at the root of the repository.

*/

package com.exteragram.messenger.config;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLog;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Lightweight remote config for Re:Ext, hosted as a JSON file on the dedicated
 * reext-config branch. Editing that file lets badges and simple flags/content
 * change without shipping a new APK.
 *
 * The config is data only: it never executes code, installs packages, or
 * configures plugins.
 */
public final class ReExtRemoteConfig {

    public static final String CONFIG_URL = "https://raw.githubusercontent.com/realheckerrr-bit/ReExt/reext-config/reext.json";
    public static final String CONFIG_URL_FALLBACK = "https://github.com/realheckerrr-bit/ReExt/raw/reext-config/reext.json";
    public static final String CONFIG_URL_CDN = "https://cdn.jsdelivr.net/gh/realheckerrr-bit/ReExt@reext-config/reext.json";

    public static final String KEY_SCHEMA_VERSION = "schemaVersion";
    public static final String KEY_OFFICIAL_CHANNELS = "officialChannels";
    public static final String KEY_OFFICIAL_USERS = "officialUsers";

    public static final int SUPPORTED_SCHEMA_VERSION = 1;

    // Same emoji used by the client-side Re:Ext developer/official badge.
    public static final long DEFAULT_DOCUMENT_ID = 5253643754979494754L;
    private static final long[] DEFAULT_OFFICIAL_CHANNEL_IDS = {
            5704846399L,
            5956064263L
    };

    private static final String PREFS_NAME = "reext_remote_config";
    private static final String PREF_CONFIG_JSON = "config_json";
    private static final String PREF_LAST_SUCCESS = "last_success";
    private static final String PREF_LAST_ATTEMPT = "last_attempt";

    private static final long REFRESH_INTERVAL_MS = 6L * 60L * 60L * 1000L;
    private static final long RETRY_INTERVAL_MS = 10L * 60L * 1000L;
    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 10_000;
    private static final int MAX_CONFIG_BYTES = 256 * 1024;

    private static final Object LOAD_LOCK = new Object();
    private static final Object STATE_LOCK = new Object();
    private static final Object PREF_LOCK = new Object();

    private static final CopyOnWriteArrayList<Listener> listeners = new CopyOnWriteArrayList<>();
    private static final ArrayList<RefreshCallback> pendingCallbacks = new ArrayList<>();

    private static volatile SharedPreferences prefs;
    private static volatile boolean loaded;
    private static volatile JSONObject cachedConfig;
    private static volatile List<OfficialChannel> cachedOfficialChannels = defaultOfficialChannels();
    private static volatile List<OfficialUser> cachedOfficialUsers = Collections.emptyList();
    private static boolean fetchInProgress;

    private ReExtRemoteConfig() {
    }

    public static final class OfficialChannel {
        public final long id;
        public final long documentId;
        public final String text;

        public OfficialChannel(long id, long documentId, String text) {
            this.id = id;
            this.documentId = documentId;
            this.text = text;
        }
    }

    public static final class OfficialUser {
        public final long id;
        public final long documentId;
        public final String text;

        public OfficialUser(long id, long documentId, String text) {
            this.id = id;
            this.documentId = documentId;
            this.text = text;
        }
    }

    public interface Listener {
        void onConfigChanged();
    }

    public interface RefreshCallback {
        /**
         * Called on the UI thread when a refresh attempt finishes.
         *
         * @param success true when a valid config was downloaded and validated
         * @param updated true when the downloaded config differs from the cached one
         */
        void onFinished(boolean success, boolean updated);
    }

    private static SharedPreferences getPrefs() {
        SharedPreferences result = prefs;
        if (result != null) {
            return result;
        }
        synchronized (LOAD_LOCK) {
            if (prefs == null) {
                try {
                    Context context = org.telegram.messenger.ApplicationLoader.applicationContext;
                    if (context != null) {
                        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                    }
                } catch (Throwable t) {
                    FileLog.e(t);
                }
            }
            return prefs;
        }
    }

    private static void ensureLoaded() {
        if (loaded) {
            return;
        }
        synchronized (LOAD_LOCK) {
            if (loaded) {
                return;
            }
            SharedPreferences sharedPreferences = getPrefs();
            JSONObject config = null;
            if (sharedPreferences != null) {
                try {
                    String raw = sharedPreferences.getString(PREF_CONFIG_JSON, null);
                    if (!TextUtils.isEmpty(raw)) {
                        config = parseConfig(raw);
                    }
                } catch (Throwable t) {
                    FileLog.e(t);
                }
            }
            cachedConfig = config;
            cachedOfficialChannels = parseOfficialChannels(config);
            cachedOfficialUsers = parseOfficialUsers(config);
            loaded = true;
        }
    }

    public static void init() {
        ensureLoaded();
        refreshIfStale();
    }

    public static void refreshIfStale() {
        ensureLoaded();
        synchronized (STATE_LOCK) {
            if (fetchInProgress) {
                return;
            }
        }
        long now = System.currentTimeMillis();
        SharedPreferences sharedPreferences = getPrefs();
        long lastSuccess = 0L;
        long lastAttempt = 0L;
        if (sharedPreferences != null) {
            try {
                lastSuccess = sharedPreferences.getLong(PREF_LAST_SUCCESS, 0L);
                lastAttempt = sharedPreferences.getLong(PREF_LAST_ATTEMPT, 0L);
            } catch (Throwable t) {
                FileLog.e(t);
            }
        }
        if (cachedConfig != null) {
            long successAge = now - lastSuccess;
            if (successAge >= 0L && successAge < REFRESH_INTERVAL_MS) {
                return;
            }
        }
        long attemptAge = now - lastAttempt;
        if (attemptAge >= 0L && attemptAge < RETRY_INTERVAL_MS) {
            return;
        }
        fetchAsync(null);
    }

    public static void forceRefresh(RefreshCallback callback) {
        ensureLoaded();
        fetchAsync(callback);
    }

    private static void fetchAsync(RefreshCallback callback) {
        synchronized (STATE_LOCK) {
            if (callback != null) {
                pendingCallbacks.add(callback);
            }
            if (fetchInProgress) {
                return;
            }
            fetchInProgress = true;
        }
        SharedPreferences sharedPreferences = getPrefs();
        if (sharedPreferences != null) {
            sharedPreferences.edit().putLong(PREF_LAST_ATTEMPT, System.currentTimeMillis()).apply();
        }
        Thread thread = new Thread(() -> fetchConfig(sharedPreferences), "ReExt-RemoteConfig");
        thread.start();
    }

    private static void fetchConfig(SharedPreferences sharedPreferences) {
        boolean success = false;
        boolean updated = false;
        try {
            String raw = downloadConfig();
            if (raw != null) {
                JSONObject parsed = parseConfig(raw);
                if (parsed != null) {
                    success = true;
                    long now = System.currentTimeMillis();
                    synchronized (PREF_LOCK) {
                        String oldRaw = null;
                        if (sharedPreferences != null) {
                            try {
                                oldRaw = sharedPreferences.getString(PREF_CONFIG_JSON, null);
                            } catch (Throwable t) {
                                FileLog.e(t);
                            }
                        }
                        updated = !raw.equals(oldRaw) || cachedConfig == null;
                        if (updated) {
                            cachedConfig = parsed;
                            cachedOfficialChannels = parseOfficialChannels(parsed);
                            cachedOfficialUsers = parseOfficialUsers(parsed);
                        }
                        if (sharedPreferences != null) {
                            SharedPreferences.Editor editor = sharedPreferences.edit();
                            if (updated) {
                                editor.putString(PREF_CONFIG_JSON, raw);
                            }
                            editor.putLong(PREF_LAST_SUCCESS, now);
                            editor.apply();
                        }
                    }
                }
            }
        } catch (Throwable t) {
            FileLog.e(t);
        } finally {
            List<RefreshCallback> callbacks;
            synchronized (STATE_LOCK) {
                fetchInProgress = false;
                callbacks = new ArrayList<>(pendingCallbacks);
                pendingCallbacks.clear();
            }
            if (updated) {
                notifyListeners();
            }
            final boolean fetchSuccess = success;
            final boolean fetchUpdated = updated;
            for (RefreshCallback pending : callbacks) {
                try {
                    AndroidUtilities.runOnUIThread(() -> {
                        try {
                            pending.onFinished(fetchSuccess, fetchUpdated);
                        } catch (Throwable t) {
                            FileLog.e(t);
                        }
                    });
                } catch (Throwable t) {
                    FileLog.e(t);
                }
            }
        }
    }

    private static void notifyListeners() {
        for (Listener listener : listeners) {
            try {
                AndroidUtilities.runOnUIThread(() -> {
                    try {
                        listener.onConfigChanged();
                    } catch (Throwable t) {
                        FileLog.e(t);
                    }
                });
            } catch (Throwable t) {
                FileLog.e(t);
            }
        }
    }

    public static void addListener(Listener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public static void removeListener(Listener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    private static String downloadConfig() {
        String[] urls = {CONFIG_URL, CONFIG_URL_FALLBACK, CONFIG_URL_CDN};
        for (String urlString : urls) {
            HttpURLConnection connection = null;
            try {
                URL url = new URL(urlString);
                connection = (HttpURLConnection) url.openConnection();
                connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
                connection.setReadTimeout(READ_TIMEOUT_MS);
                connection.setInstanceFollowRedirects(true);
                connection.setRequestProperty("Accept", "application/json");
                connection.setRequestProperty("Cache-Control", "no-cache");
                connection.setRequestProperty("User-Agent", "ReExt-Android");
                int code = connection.getResponseCode();
                if (code != HttpURLConnection.HTTP_OK) {
                    continue;
                }
                String raw;
                try (InputStream in = connection.getInputStream()) {
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    byte[] buffer = new byte[8 * 1024];
                    int read;
                    while ((read = in.read(buffer)) != -1) {
                        if (out.size() + read > MAX_CONFIG_BYTES) {
                            throw new IllegalStateException("Remote config too large");
                        }
                        out.write(buffer, 0, read);
                    }
                    raw = out.toString(StandardCharsets.UTF_8.name()).trim();
                }
                if (parseConfig(raw) != null) {
                    return raw;
                }
            } catch (Throwable t) {
                FileLog.w("ReExtRemoteConfig fetch failed: " + t.getMessage());
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        }
        return null;
    }

    private static JSONObject parseConfig(String raw) {
        if (TextUtils.isEmpty(raw)) {
            return null;
        }
        try {
            JSONObject object = new JSONObject(raw);
            int schemaVersion = object.optInt(KEY_SCHEMA_VERSION, SUPPORTED_SCHEMA_VERSION);
            if (schemaVersion < 1 || schemaVersion > SUPPORTED_SCHEMA_VERSION) {
                return null;
            }
            if (object.has(KEY_OFFICIAL_CHANNELS) && !object.isNull(KEY_OFFICIAL_CHANNELS)) {
                Object channels = object.opt(KEY_OFFICIAL_CHANNELS);
                if (!(channels instanceof JSONArray)) {
                    return null;
                }
            }
            if (object.has(KEY_OFFICIAL_USERS) && !object.isNull(KEY_OFFICIAL_USERS)) {
                Object users = object.opt(KEY_OFFICIAL_USERS);
                if (!(users instanceof JSONArray)) {
                    return null;
                }
            }
            return object;
        } catch (JSONException e) {
            return null;
        }
    }

    private static List<OfficialChannel> defaultOfficialChannels() {
        List<OfficialChannel> result = new ArrayList<>();
        for (long id : DEFAULT_OFFICIAL_CHANNEL_IDS) {
            result.add(new OfficialChannel(id, DEFAULT_DOCUMENT_ID, null));
        }
        return Collections.unmodifiableList(result);
    }

    private static List<OfficialChannel> parseOfficialChannels(JSONObject config) {
        if (config == null || !config.has(KEY_OFFICIAL_CHANNELS) || config.isNull(KEY_OFFICIAL_CHANNELS)) {
            return defaultOfficialChannels();
        }
        Object value = config.opt(KEY_OFFICIAL_CHANNELS);
        if (!(value instanceof JSONArray)) {
            return defaultOfficialChannels();
        }
        JSONArray array = (JSONArray) value;
        Map<Long, OfficialChannel> result = new LinkedHashMap<>();
        for (int i = 0; i < array.length(); i++) {
            Object item = array.opt(i);
            if (!(item instanceof JSONObject)) {
                continue;
            }
            JSONObject entry = (JSONObject) item;
            long id = entry.optLong("id", 0L);
            if (id <= 0L) {
                continue;
            }
            long documentId = entry.optLong("documentId", DEFAULT_DOCUMENT_ID);
            if (documentId <= 0L) {
                documentId = DEFAULT_DOCUMENT_ID;
            }
            String text = entry.isNull("text") ? null : entry.optString("text", null);
            if (text != null && text.trim().isEmpty()) {
                text = null;
            }
            result.put(id, new OfficialChannel(id, documentId, text));
        }
        return Collections.unmodifiableList(new ArrayList<>(result.values()));
    }

    private static List<OfficialUser> parseOfficialUsers(JSONObject config) {
        if (config == null || !config.has(KEY_OFFICIAL_USERS) || config.isNull(KEY_OFFICIAL_USERS)) {
            return Collections.emptyList();
        }
        Object value = config.opt(KEY_OFFICIAL_USERS);
        if (!(value instanceof JSONArray)) {
            return Collections.emptyList();
        }
        JSONArray array = (JSONArray) value;
        Map<Long, OfficialUser> result = new LinkedHashMap<>();
        for (int i = 0; i < array.length(); i++) {
            Object item = array.opt(i);
            if (!(item instanceof JSONObject)) {
                continue;
            }
            JSONObject entry = (JSONObject) item;
            long id = entry.optLong("id", 0L);
            if (id <= 0L) {
                continue;
            }
            long documentId = entry.optLong("documentId", DEFAULT_DOCUMENT_ID);
            if (documentId <= 0L) {
                documentId = DEFAULT_DOCUMENT_ID;
            }
            String text = entry.isNull("text") ? null : entry.optString("text", null);
            if (text != null && text.trim().isEmpty()) {
                text = null;
            }
            result.put(id, new OfficialUser(id, documentId, text));
        }
        return Collections.unmodifiableList(new ArrayList<>(result.values()));
    }

    private static Object resolveValue(String key) {
        ensureLoaded();
        JSONObject config = cachedConfig;
        if (config == null || TextUtils.isEmpty(key)) {
            return null;
        }
        if (config.has(key)) {
            Object value = config.opt(key);
            return value == JSONObject.NULL ? null : value;
        }
        if (key.indexOf('.') < 0) {
            return null;
        }
        String[] parts = key.split("\\.");
        JSONObject current = config;
        for (int i = 0; i < parts.length; i++) {
            if (current == null || !current.has(parts[i])) {
                return null;
            }
            Object value = current.opt(parts[i]);
            if (value == JSONObject.NULL) {
                return null;
            }
            if (i == parts.length - 1) {
                return value;
            }
            if (!(value instanceof JSONObject)) {
                return null;
            }
            current = (JSONObject) value;
        }
        return null;
    }

    public static String getString(String key, String defaultValue) {
        Object value = resolveValue(key);
        if (value instanceof String) {
            return (String) value;
        }
        if (value instanceof Number || value instanceof Boolean) {
            return String.valueOf(value);
        }
        return defaultValue;
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        Object value = resolveValue(key);
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        if (value instanceof String) {
            String text = ((String) value).trim();
            if ("true".equalsIgnoreCase(text)) {
                return true;
            }
            if ("false".equalsIgnoreCase(text)) {
                return false;
            }
        }
        if (value instanceof Number) {
            return ((Number) value).intValue() != 0;
        }
        return defaultValue;
    }

    public static int getInt(String key, int defaultValue) {
        Object value = resolveValue(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value instanceof String) {
            try {
                return Integer.parseInt(((String) value).trim());
            } catch (NumberFormatException ignored) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    public static long getLong(String key, long defaultValue) {
        Object value = resolveValue(key);
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        if (value instanceof String) {
            try {
                return Long.parseLong(((String) value).trim());
            } catch (NumberFormatException ignored) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    public static List<String> getStringList(String key) {
        return getStringList(key, Collections.emptyList());
    }

    public static List<String> getStringList(String key, List<String> defaultValue) {
        Object value = resolveValue(key);
        if (!(value instanceof JSONArray)) {
            return defaultValue;
        }
        JSONArray array = (JSONArray) value;
        List<String> result = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            Object item = array.opt(i);
            if (item == null || item == JSONObject.NULL) {
                continue;
            }
            if (item instanceof String || item instanceof Number || item instanceof Boolean) {
                result.add(String.valueOf(item));
            }
        }
        return result;
    }

    public static JSONObject getConfig() {
        ensureLoaded();
        JSONObject config = cachedConfig;
        return config != null ? config : new JSONObject();
    }

    public static List<OfficialChannel> getOfficialChannels() {
        ensureLoaded();
        return cachedOfficialChannels;
    }

    public static OfficialChannel getOfficialChannel(long id) {
        ensureLoaded();
        for (OfficialChannel channel : cachedOfficialChannels) {
            if (channel.id == id) {
                return channel;
            }
        }
        return null;
    }

    public static boolean isOfficialChannel(long id) {
        return getOfficialChannel(id) != null;
    }

    public static List<OfficialUser> getOfficialUsers() {
        ensureLoaded();
        return cachedOfficialUsers;
    }

    public static OfficialUser getOfficialUser(long id) {
        ensureLoaded();
        for (OfficialUser user : cachedOfficialUsers) {
            if (user.id == id) {
                return user;
            }
        }
        return null;
    }

    public static boolean isOfficialUser(long id) {
        return getOfficialUser(id) != null;
    }
}
