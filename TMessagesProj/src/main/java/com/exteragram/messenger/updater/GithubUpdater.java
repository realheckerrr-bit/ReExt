/*

 This is the source code of Re:Ext for Android.

 Based on exteraGram (Copyright @exteraGram, 2022-2026).
 Licensed under the GNU GPL v. 3 or later, with the additional terms
 in ADDITIONAL_TERMS.md at the root of the repository.

*/

package com.exteragram.messenger.updater;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.os.Build;
import android.text.TextUtils;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.BuildVars;
import org.telegram.messenger.FileLog;
import org.telegram.tgnet.TLRPC;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * In-app updater backed by the Re:Ext GitHub releases.
 *
 * The CI publishes every branch build as a GitHub release tagged
 * {@code v<versionName>-reext-<runNumber>} with the signed APK attached.
 * Builds keep the same Android versionName (13.2.2), so the build number from
 * the tag is used together with the release publish time to detect newer
 * builds; a newer versionName always wins.
 */
public class GithubUpdater {

    public static final String OWNER = "realheckerrr-bit";
    public static final String REPO = "ReExt";
    public static final String API_LATEST_RELEASE = "https://api.github.com/repos/" + OWNER + "/" + REPO + "/releases/latest";
    public static final String RELEASES_URL = "https://github.com/" + OWNER + "/" + REPO + "/releases";

    private static final String PREFS_NAME = "reext_updater";
    private static final String PREF_DOWNLOADED_BUILD = "downloaded_build";
    private static final String PREF_DOWNLOADED_AT = "downloaded_at";
    private static final int CONNECT_TIMEOUT_MS = 15_000;
    private static final int READ_TIMEOUT_MS = 25_000;

    private static final Pattern VERSION_PATTERN = Pattern.compile("v?(\\d+(?:\\.\\d+){1,3})");
    private static final Pattern BUILD_NUMBER_PATTERN = Pattern.compile("(\\d+)$");

    public interface CheckCallback {
        void onResult(ReleaseInfo release, String error);
    }

    public interface DownloadCallback {
        void onProgress(float progress);
        void onComplete(File file);
        void onError(String message);
    }

    public static class DownloadTask {
        private final AtomicBoolean cancelled = new AtomicBoolean(false);
        private volatile HttpURLConnection connection;

        public void cancel() {
            cancelled.set(true);
            HttpURLConnection c = connection;
            if (c != null) {
                try {
                    c.disconnect();
                } catch (Throwable ignored) {
                }
            }
        }

        public boolean isCancelled() {
            return cancelled.get();
        }
    }

    public static class ReleaseInfo {
        public String tagName;
        public String name;
        public String changelog;
        public String assetName;
        public String assetUrl;
        public long assetSize;
        public String htmlUrl;
        public Date publishedAt;
        public String versionName;
        public int buildNumber;

        public String getDisplayTitle() {
            if (!TextUtils.isEmpty(name)) {
                return name;
            }
            if (!TextUtils.isEmpty(tagName)) {
                return "Re:Ext " + tagName;
            }
            return "Re:Ext " + versionName;
        }

        public TLRPC.TL_help_appUpdate toAppUpdate() {
            TLRPC.TL_help_appUpdate update = new TLRPC.TL_help_appUpdate();
            update.id = 1;
            update.version = versionName;
            update.text = changelog == null ? "" : changelog;
            update.url = htmlUrl;
            TLRPC.TL_document document = new TLRPC.TL_document();
            document.mime_type = "application/vnd.android.package-archive";
            document.size = Math.min(Integer.MAX_VALUE, Math.max(0L, assetSize));
            TLRPC.TL_documentAttributeFilename filename = new TLRPC.TL_documentAttributeFilename();
            filename.file_name = TextUtils.isEmpty(assetName) ? ("ReExt-" + versionName + ".apk") : assetName;
            document.attributes.add(filename);
            update.document = document;
            return update;
        }

        /**
         * A release is considered newer when:
         *  - its versionName is higher than the installed versionName, or
         *  - versionName matches and either the build was installed by our
         *    updater (compare build numbers), or the GitHub release was
         *    published after the installed package was last updated.
         */
        public boolean isNewerThanInstalled(Context context) {
            try {
                PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
                String installedVersion = info.versionName != null ? info.versionName : BuildVars.BUILD_VERSION_STRING;
                if (!TextUtils.isEmpty(versionName)) {
                    int cmp = compareVersions(versionName, installedVersion);
                    if (cmp > 0) {
                        return true;
                    }
                    if (cmp < 0) {
                        return false;
                    }
                }

                SharedPreferences prefs = getPrefs(context);
                int downloadedBuild = prefs.getInt(PREF_DOWNLOADED_BUILD, 0);
                long downloadedAt = prefs.getLong(PREF_DOWNLOADED_AT, 0L);
                if (downloadedBuild > 0 && downloadedAt > 0L && info.lastUpdateTime >= downloadedAt - 60_000L) {
                    // The currently installed package is a build installed through this updater.
                    return buildNumber > downloadedBuild;
                }

                if (publishedAt != null && info.lastUpdateTime > 0L) {
                    return publishedAt.getTime() > info.lastUpdateTime + 5_000L;
                }
            } catch (Throwable t) {
                FileLog.e(t);
            }
            return false;
        }
    }

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static void markBuildDownloaded(Context context, ReleaseInfo release) {
        if (context == null || release == null) {
            return;
        }
        try {
            getPrefs(context).edit()
                    .putInt(PREF_DOWNLOADED_BUILD, release.buildNumber)
                    .putLong(PREF_DOWNLOADED_AT, System.currentTimeMillis())
                    .apply();
        } catch (Throwable t) {
            FileLog.e(t);
        }
    }

    public static void fetchLatestRelease(CheckCallback callback) {
        new Thread(() -> {
            ReleaseInfo release = null;
            String error = null;
            try {
                release = fetchLatestReleaseSync();
            } catch (Throwable t) {
                FileLog.e(t);
                error = t.getMessage();
                if (TextUtils.isEmpty(error)) {
                    error = t.getClass().getSimpleName();
                }
            }
            final ReleaseInfo result = release;
            final String errorMessage = error;
            AndroidUtilities.runOnUIThread(() -> callback.onResult(result, errorMessage));
        }, "ReExt-GitHub-Check").start();
    }

    private static ReleaseInfo fetchLatestReleaseSync() throws Exception {
        HttpURLConnection connection = null;
        try {
            URL url = new URL(API_LATEST_RELEASE);
            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setInstanceFollowRedirects(true);
            connection.setRequestProperty("Accept", "application/vnd.github+json");
            connection.setRequestProperty("User-Agent", "ReExt/" + BuildVars.BUILD_VERSION_STRING);
            int code = connection.getResponseCode();
            InputStream stream = code >= 200 && code < 300 ? connection.getInputStream() : connection.getErrorStream();
            String body = readStream(stream);
            if (code != 200) {
                throw new IllegalStateException("GitHub API error " + code);
            }
            JSONObject json = new JSONObject(body);
            if (json.optBoolean("draft")) {
                throw new IllegalStateException("No published release");
            }
            if (json.optBoolean("prerelease")) {
                // Stable channel: ignore prereleases. The CI publishes normal releases.
                throw new IllegalStateException("Only prerelease available");
            }
            ReleaseInfo release = new ReleaseInfo();
            release.tagName = json.optString("tag_name", "");
            release.name = json.optString("name", "");
            release.changelog = json.optString("body", "");
            release.htmlUrl = json.optString("html_url", RELEASES_URL);
            release.publishedAt = parseTimestamp(json.optString("published_at", json.optString("created_at", "")));
            parseVersionAndBuild(release);

            JSONArray assets = json.optJSONArray("assets");
            JSONObject selectedAsset = null;
            int bestScore = -1;
            long bestSize = -1;
            if (assets != null) {
                for (int i = 0; i < assets.length(); i++) {
                    JSONObject asset = assets.optJSONObject(i);
                    if (asset == null) {
                        continue;
                    }
                    String name = asset.optString("name", "");
                    if (!name.toLowerCase(Locale.US).endsWith(".apk")) {
                        continue;
                    }
                    String downloadUrl = asset.optString("browser_download_url", "");
                    if (TextUtils.isEmpty(downloadUrl)) {
                        continue;
                    }
                    int score = scoreApkForDevice(name);
                    long size = asset.optLong("size", 0L);
                    if (selectedAsset == null || score > bestScore || (score == bestScore && size > bestSize)) {
                        selectedAsset = asset;
                        bestScore = score;
                        bestSize = size;
                    }
                }
            }
            if (selectedAsset == null) {
                throw new IllegalStateException("No APK asset in latest release");
            }
            release.assetName = selectedAsset.optString("name", "");
            release.assetUrl = selectedAsset.optString("browser_download_url", "");
            release.assetSize = selectedAsset.optLong("size", 0L);
            return release;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private static void parseVersionAndBuild(ReleaseInfo release) {
        String source = !TextUtils.isEmpty(release.tagName) ? release.tagName : release.name;
        if (!TextUtils.isEmpty(source)) {
            Matcher matcher = VERSION_PATTERN.matcher(source);
            if (matcher.find()) {
                release.versionName = matcher.group(1);
            }
            Matcher buildMatcher = BUILD_NUMBER_PATTERN.matcher(source.trim());
            if (buildMatcher.find()) {
                try {
                    release.buildNumber = Integer.parseInt(buildMatcher.group(1));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        if (TextUtils.isEmpty(release.versionName)) {
            release.versionName = BuildVars.BUILD_VERSION_STRING;
        }
    }

    private static int scoreApkForDevice(String name) {
        String lower = name.toLowerCase(Locale.US);
        String[] supportedAbis = Build.SUPPORTED_ABIS != null ? Build.SUPPORTED_ABIS : new String[0];
        for (int i = 0; i < supportedAbis.length; i++) {
            String abi = supportedAbis[i].toLowerCase(Locale.US);
            if (lower.contains(abi)) {
                return 1000 - i;
            }
            if (abi.equals("arm64-v8a") && lower.contains("arm64")) {
                return 900 - i;
            }
            if (abi.equals("armeabi-v7a") && lower.contains("arm") && !lower.contains("arm64")) {
                return 900 - i;
            }
        }
        if (lower.contains("universal")) {
            return 100;
        }
        return 0;
    }

    private static Date parseTimestamp(String value) {
        if (TextUtils.isEmpty(value)) {
            return null;
        }
        try {
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
            format.setTimeZone(TimeZone.getTimeZone("UTC"));
            return format.parse(value);
        } catch (Throwable t) {
            try {
                SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
                format.setTimeZone(TimeZone.getTimeZone("UTC"));
                return format.parse(value);
            } catch (Throwable ignored) {
                return null;
            }
        }
    }

    private static int compareVersions(String a, String b) {
        String[] pa = a.split("\\.");
        String[] pb = b.split("\\.");
        int len = Math.max(pa.length, pb.length);
        for (int i = 0; i < len; i++) {
            int va = parseVersionPart(pa, i);
            int vb = parseVersionPart(pb, i);
            if (va < vb) {
                return -1;
            }
            if (va > vb) {
                return 1;
            }
        }
        return 0;
    }

    private static int parseVersionPart(String[] parts, int index) {
        if (index >= parts.length) {
            return 0;
        }
        try {
            return Integer.parseInt(parts[index].replaceAll("[^0-9].*$", ""));
        } catch (Throwable ignored) {
            return 0;
        }
    }

    public static File getDownloadedApk(Context context, ReleaseInfo release) {
        File dir = context.getExternalFilesDir("updates");
        if (dir == null) {
            dir = new File(context.getFilesDir(), "updates");
        }
        if (!dir.exists()) {
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
        }
        String name = release.assetName;
        if (TextUtils.isEmpty(name)) {
            name = "ReExt-" + release.versionName + ".apk";
        }
        String prefix = !TextUtils.isEmpty(release.tagName) ? release.tagName : ("build-" + release.buildNumber);
        name = (prefix + "-" + name).replaceAll("[^A-Za-z0-9._-]", "_");
        return new File(dir, name);
    }

    public static DownloadTask downloadApk(Context context, ReleaseInfo release, DownloadCallback callback) {
        DownloadTask task = new DownloadTask();
        File target = getDownloadedApk(context, release);
        if (target.exists() && target.length() > 0 && (release.assetSize <= 0 || target.length() == release.assetSize)) {
            callback.onProgress(1.0f);
            callback.onComplete(target);
            return task;
        }
        final File finalTarget = target;
        Thread thread = new Thread(() -> {
            File temp = new File(finalTarget.getParentFile(), finalTarget.getName() + ".part");
            HttpURLConnection connection = null;
            try {
                //noinspection ResultOfMethodCallIgnored
                temp.delete();
                URL url = new URL(release.assetUrl);
                connection = (HttpURLConnection) url.openConnection();
                task.connection = connection;
                connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
                connection.setReadTimeout(READ_TIMEOUT_MS);
                connection.setInstanceFollowRedirects(true);
                connection.setRequestProperty("Accept", "application/octet-stream");
                connection.setRequestProperty("User-Agent", "ReExt/" + BuildVars.BUILD_VERSION_STRING);
                int code = connection.getResponseCode();
                if (code != 200) {
                    throw new IllegalStateException("HTTP " + code);
                }
                long total = connection.getContentLengthLong();
                if (total <= 0) {
                    total = release.assetSize;
                }
                long downloaded = 0L;
                long lastProgressTime = 0L;
                float lastProgress = -1f;
                byte[] buffer = new byte[32 * 1024];
                try (InputStream in = new BufferedInputStream(connection.getInputStream());
                     FileOutputStream fos = new FileOutputStream(temp);
                     BufferedOutputStream out = new BufferedOutputStream(fos)) {
                    int read;
                    while ((read = in.read(buffer)) != -1) {
                        if (task.isCancelled()) {
                            //noinspection ResultOfMethodCallIgnored
                            temp.delete();
                            return;
                        }
                        out.write(buffer, 0, read);
                        downloaded += read;
                        if (total > 0 && callback != null) {
                            long now = System.currentTimeMillis();
                            float progress = Math.min(1.0f, downloaded / (float) total);
                            if (progress - lastProgress >= 0.01f && now - lastProgressTime >= 80L) {
                                lastProgressTime = now;
                                lastProgress = progress;
                                final float progressToSend = progress;
                                AndroidUtilities.runOnUIThread(() -> callback.onProgress(progressToSend));
                            }
                        }
                    }
                }
                if (task.isCancelled()) {
                    //noinspection ResultOfMethodCallIgnored
                    temp.delete();
                    return;
                }
                if (finalTarget.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    finalTarget.delete();
                }
                if (!temp.renameTo(finalTarget)) {
                    // Fallback for filesystems where rename fails.
                    try (InputStream in = new BufferedInputStream(new java.io.FileInputStream(temp));
                         OutputStreamHolder holder = new OutputStreamHolder(finalTarget)) {
                        int read;
                        while ((read = in.read(buffer)) != -1) {
                            holder.out.write(buffer, 0, read);
                        }
                    }
                    //noinspection ResultOfMethodCallIgnored
                    temp.delete();
                }
                if (callback != null) {
                    AndroidUtilities.runOnUIThread(() -> {
                        callback.onProgress(1.0f);
                        callback.onComplete(finalTarget);
                    });
                }
            } catch (Throwable t) {
                FileLog.e(t);
                //noinspection ResultOfMethodCallIgnored
                temp.delete();
                if (!task.isCancelled() && callback != null) {
                    String message = t.getMessage();
                    if (TextUtils.isEmpty(message)) {
                        message = t.getClass().getSimpleName();
                    }
                    final String errorMessage = message;
                    AndroidUtilities.runOnUIThread(() -> callback.onError(errorMessage));
                }
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
                task.connection = null;
            }
        }, "ReExt-GitHub-Download");
        thread.start();
        return task;
    }

    private static class OutputStreamHolder implements AutoCloseable {
        final BufferedOutputStream out;

        OutputStreamHolder(File file) throws Exception {
            out = new BufferedOutputStream(new FileOutputStream(file));
        }

        @Override
        public void close() throws Exception {
            out.close();
        }
    }

    private static String readStream(InputStream stream) throws Exception {
        if (stream == null) {
            return "";
        }
        try (InputStream in = stream; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }
}
