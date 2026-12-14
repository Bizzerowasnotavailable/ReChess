package jwtc.android.chess.chesscom;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import jwtc.android.chess.R;

/** Checks the GitHub releases for a newer ReChess version. */
public final class UpdateChecker {
    public interface Listener {
        /** version and url are null when there is no newer release; failed is true on no answer. */
        void onFinished(String version, String url, boolean failed);
    }

    private static final String TAG = "UpdateChecker";
    private static final String API_URL =
            "https://api.github.com/repos/Bizzerowasnotavailable/ReChess/releases/latest";
    private static final String APK_URL =
            "https://github.com/Bizzerowasnotavailable/ReChess/raw/builds/dist/ReChess-%s-release.apk";
    private static final String PREF_LAST_CHECK = "updateLastCheck";
    private static final long CHECK_INTERVAL_MILLIS = 24L * 60L * 60L * 1000L;
    private static final int MAX_BODY_BYTES = 512 * 1024;
    private static final int TIMEOUT_MILLIS = 10000;

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    /** Checks at most once a day unless forced, then reports on the main thread. */
    public static void check(Context context, boolean force, Listener listener) {
        final Context app = context.getApplicationContext();
        final SharedPreferences prefs =
                app.getSharedPreferences("ChessPlayer", Context.MODE_PRIVATE);
        if (!force
                && System.currentTimeMillis() - prefs.getLong(PREF_LAST_CHECK, 0)
                        < CHECK_INTERVAL_MILLIS) {
            listener.onFinished(null, null, false);
            return;
        }
        EXECUTOR.execute(
                () -> {
                    String version = null;
                    String url = null;
                    boolean failed = false;
                    try {
                        String body = read(API_URL);
                        JsonObject root = JsonParser.parseString(body).getAsJsonObject();
                        String tag = root.has("tag_name") ? root.get("tag_name").getAsString() : "";
                        String latest = normalize(tag);
                        if (!latest.isEmpty() && isNewer(latest, currentVersion(app))) {
                            version = latest;
                            url = String.format(Locale.ROOT, APK_URL, latest);
                        }
                    } catch (Exception error) {
                        failed = true;
                        Log.w(TAG, "Update check failed", error);
                    }
                    prefs.edit().putLong(PREF_LAST_CHECK, System.currentTimeMillis()).apply();
                    final String found = version;
                    final String link = url;
                    final boolean error = failed;
                    new Handler(Looper.getMainLooper())
                            .post(() -> listener.onFinished(found, link, error));
                });
    }

    /** Shows the update card with a link to the APK. */
    public static void show(Activity activity, String version) {
        String url = String.format(Locale.ROOT, APK_URL, version);
        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.cc_update_available)
                .setMessage(
                        activity.getString(
                                R.string.cc_update_message, version, currentVersion(activity)))
                .setNegativeButton(R.string.cc_update_later, null)
                .setPositiveButton(
                        R.string.cc_update_download,
                        (dialog, which) ->
                                activity.startActivity(
                                        new Intent(Intent.ACTION_VIEW, Uri.parse(url))))
                .show();
    }

    static String currentVersion(Context context) {
        try {
            return context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0)
                    .versionName;
        } catch (Exception error) {
            return "0";
        }
    }

    /** Compares dotted numbers, so 0.6.10 is newer than 0.6.9. */
    static boolean isNewer(String latest, String current) {
        String[] left = latest.split("\\.");
        String[] right = current.split("\\.");
        for (int i = 0; i < Math.max(left.length, right.length); i++) {
            int a = number(left, i);
            int b = number(right, i);
            if (a != b) {
                return a > b;
            }
        }
        return false;
    }

    static String normalize(String tag) {
        String text = tag == null ? "" : tag.trim();
        if (text.startsWith("v") || text.startsWith("V")) {
            text = text.substring(1);
        }
        return text.matches("[0-9]+(\\.[0-9]+)*") ? text : "";
    }

    private static int number(String[] parts, int index) {
        if (index >= parts.length) {
            return 0;
        }
        try {
            return Integer.parseInt(parts[index].replaceAll("[^0-9].*$", ""));
        } catch (NumberFormatException error) {
            return 0;
        }
    }

    private static String read(String address) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        connection.setConnectTimeout(TIMEOUT_MILLIS);
        connection.setReadTimeout(TIMEOUT_MILLIS);
        connection.setInstanceFollowRedirects(true);
        connection.setRequestProperty("User-Agent", "ReChess");
        connection.setRequestProperty("Accept", "application/vnd.github+json");
        try {
            int code = connection.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) {
                throw new IOException("HTTP " + code + " for " + address);
            }
            try (InputStream input = connection.getInputStream()) {
                ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                byte[] chunk = new byte[8192];
                int count;
                while ((count = input.read(chunk)) != -1) {
                    buffer.write(chunk, 0, count);
                    if (buffer.size() > MAX_BODY_BYTES) {
                        throw new IOException("Response too large: " + address);
                    }
                }
                return buffer.toString(StandardCharsets.UTF_8.name());
            }
        } finally {
            connection.disconnect();
        }
    }

    private UpdateChecker() {}
}
