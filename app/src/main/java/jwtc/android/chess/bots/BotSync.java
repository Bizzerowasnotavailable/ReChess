package jwtc.android.chess.bots;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Fetches the bot archive and keeps new bots in app storage. A failed or slow download leaves the
 * built-in bots in place, and the caller is told whether the list changed.
 */
public final class BotSync {
    public interface Listener {
        void onFinished(boolean updated, boolean failed);
    }

    private static final String TAG = "BotSync";
    private static final String ARCHIVE_URL =
            "https://raw.githubusercontent.com/customlol/chess-bot-archive/main/data/archived_bots.json";
    private static final String FILE_DIR = "bots";
    private static final String FILE_NAME = "fetched-bots.json";
    private static final String AVATAR_DIR = "bots/avatars";
    private static final String BOOK_DIR = "bots/books";
    private static final String BOOK_URL =
            "https://raw.githubusercontent.com/Bizzerowasnotavailable/ReChess/builds/books/%s.json";
    private static final String PREF_LAST_CHECK = "botsLastCheck";
    private static final long CHECK_INTERVAL_MILLIS = 24L * 60L * 60L * 1000L;
    private static final int MAX_BODY_BYTES = 8 * 1024 * 1024;
    private static final int MAX_AVATAR_BYTES = 1024 * 1024;
    private static final int MAX_AVATARS_PER_RUN = 40;
    private static final int MAX_BOOK_BYTES = 2 * 1024 * 1024;
    private static final int MAX_BOOKS_PER_RUN = 8;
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
            listener.onFinished(false, false);
            return;
        }
        EXECUTOR.execute(
                () -> {
                    boolean updated = false;
                    boolean failed = false;
                    try {
                        updated = fetch(app);
                    } catch (Exception error) {
                        failed = true;
                        Log.w(TAG, "Archive check failed", error);
                    }
                    prefs.edit().putLong(PREF_LAST_CHECK, System.currentTimeMillis()).apply();
                    if (updated) {
                        BotCatalog.reload();
                    }
                    final boolean changed = updated;
                    final boolean error = failed;
                    new Handler(Looper.getMainLooper())
                            .post(() -> listener.onFinished(changed, error));
                });
    }

    private static boolean fetch(Context context) throws IOException {
        List<JsonObject> entries =
                BotArchiveParser.parseJson(
                        new String(read(ARCHIVE_URL, MAX_BODY_BYTES), StandardCharsets.UTF_8));
        if (entries.isEmpty()) {
            return false;
        }

        Set<String> known = new HashSet<>();
        Map<String, String> bundledAvatars = new HashMap<>();
        for (BotProfile bot : BotCatalog.load(context)) {
            String id = bot.id.toLowerCase(Locale.ROOT);
            known.add(id);
            if (!bot.avatar.isEmpty()) {
                bundledAvatars.put(id, bot.avatar);
            }
        }
        boolean updated = false;
        for (JsonObject bot : entries) {
            if (known.add(bot.get("id").getAsString().toLowerCase(Locale.ROOT))) {
                updated = true;
            }
        }

        if (downloadMissingBooks(context, entries)) {
            updated = true;
        }

        File avatarDir = new File(context.getFilesDir(), AVATAR_DIR);
        if (!avatarDir.isDirectory() && !avatarDir.mkdirs()) {
            throw new IOException("Cannot create " + avatarDir);
        }
        int downloads = 0;
        for (JsonObject bot : entries) {
            String id = bot.get("id").getAsString();
            String avatar = existingAvatar(avatarDir, id);
            if (avatar.isEmpty()) {
                avatar = bundledAvatars.getOrDefault(id.toLowerCase(Locale.ROOT), "");
            }
            if (avatar.isEmpty() && downloads < MAX_AVATARS_PER_RUN) {
                String image = bot.get("imageUrl").getAsString();
                if (!image.isEmpty()) {
                    avatar = downloadAvatar(avatarDir, id, image);
                    if (!avatar.isEmpty()) {
                        downloads++;
                        updated = true;
                    }
                }
            }
            bot.addProperty("avatar", avatar);
            bot.remove("imageUrl");
        }
        write(context, entries);
        return updated;
    }

    /** Fetches the converted books of new bots, at most a few per check. */
    private static boolean downloadMissingBooks(Context context, List<JsonObject> entries) {
        Set<String> names = new HashSet<>();
        for (JsonObject bot : entries) {
            String name = bot.get("book").getAsString();
            if (!name.isEmpty() && name.matches("[A-Za-z0-9._-]+") && !hasBook(context, name)) {
                names.add(name);
            }
        }
        boolean downloaded = false;
        int count = 0;
        for (String name : names) {
            if (count >= MAX_BOOKS_PER_RUN) {
                break;
            }
            if (downloadBook(context, name)) {
                downloaded = true;
                count++;
            }
        }
        return downloaded;
    }

    private static boolean hasBook(Context context, String name) {
        if (new File(context.getFilesDir(), BOOK_DIR + "/" + name + ".json").isFile()) {
            return true;
        }
        try (InputStream ignored = context.getAssets().open("bots/books/" + name + ".json")) {
            return true;
        } catch (IOException error) {
            return false;
        }
    }

    private static boolean downloadBook(Context context, String name) {
        try {
            String body =
                    new String(
                            read(
                                    String.format(java.util.Locale.ROOT, BOOK_URL, name),
                                    MAX_BOOK_BYTES),
                            StandardCharsets.UTF_8);
            if (BotBook.parse(body).size() == 0) {
                return false;
            }
            File dir = new File(context.getFilesDir(), BOOK_DIR);
            if (!dir.isDirectory() && !dir.mkdirs()) {
                return false;
            }
            File target = new File(dir, name + ".json");
            File temp = new File(dir, name + ".json.tmp");
            try (FileOutputStream output = new FileOutputStream(temp)) {
                output.write(body.getBytes(StandardCharsets.UTF_8));
            }
            if (temp.renameTo(target)) {
                return true;
            }
            // noinspection ResultOfMethodCallIgnored
            target.delete();
            return temp.renameTo(target);
        } catch (Exception error) {
            Log.w(TAG, "Book failed: " + name, error);
            return false;
        }
    }

    private static String existingAvatar(File dir, String id) {
        File[] files = dir.listFiles((parent, name) -> name.startsWith(id + "."));
        if (files == null || files.length == 0) {
            return "";
        }
        return "avatars/" + files[0].getName();
    }

    private static String downloadAvatar(File dir, String id, String imageUrl) {
        try {
            byte[] data = read(imageUrl, MAX_AVATAR_BYTES);
            String extension = extension(data);
            if (extension == null) {
                return "";
            }
            File[] old = dir.listFiles((parent, name) -> name.startsWith(id + "."));
            if (old != null) {
                for (File file : old) {
                    // noinspection ResultOfMethodCallIgnored
                    file.delete();
                }
            }
            File avatar = new File(dir, id + "." + extension);
            try (FileOutputStream output = new FileOutputStream(avatar)) {
                output.write(data);
            }
            return "avatars/" + avatar.getName();
        } catch (Exception error) {
            Log.w(TAG, "Avatar failed: " + id, error);
            return "";
        }
    }

    private static String extension(byte[] data) {
        if (data.length < 12) {
            return null;
        }
        if (data[0] == (byte) 0x89 && data[1] == 'P' && data[2] == 'N' && data[3] == 'G') {
            return "png";
        }
        if (data[0] == (byte) 0xff && data[1] == (byte) 0xd8 && data[2] == (byte) 0xff) {
            return "jpg";
        }
        if (data[0] == 'G' && data[1] == 'I' && data[2] == 'F') {
            return "gif";
        }
        if (data[0] == 'R' && data[1] == 'I' && data[2] == 'F' && data[3] == 'F') {
            return "webp";
        }
        return null;
    }

    private static void write(Context context, List<JsonObject> entries) throws IOException {
        JsonArray array = new JsonArray();
        for (JsonObject entry : entries) {
            array.add(entry);
        }
        JsonObject root = new JsonObject();
        root.add("bots", array);

        File dir = new File(context.getFilesDir(), FILE_DIR);
        if (!dir.isDirectory() && !dir.mkdirs()) {
            throw new IOException("Cannot create " + dir);
        }
        File target = new File(dir, FILE_NAME);
        File temp = new File(dir, FILE_NAME + ".tmp");
        try (FileOutputStream output = new FileOutputStream(temp)) {
            output.write(root.toString().getBytes(StandardCharsets.UTF_8));
        }
        if (!temp.renameTo(target)) {
            // noinspection ResultOfMethodCallIgnored
            target.delete();
            if (!temp.renameTo(target)) {
                throw new IOException("Cannot replace " + target);
            }
        }
    }

    private static byte[] read(String address, int maxBytes) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        connection.setConnectTimeout(TIMEOUT_MILLIS);
        connection.setReadTimeout(TIMEOUT_MILLIS);
        connection.setInstanceFollowRedirects(true);
        connection.setRequestProperty("User-Agent", "ReChess");
        try {
            int code = connection.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) {
                throw new IOException("HTTP " + code + " for " + address);
            }
            try (InputStream input = connection.getInputStream()) {
                ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                byte[] chunk = new byte[8192];
                int read;
                while ((read = input.read(chunk)) != -1) {
                    buffer.write(chunk, 0, read);
                    if (buffer.size() > maxBytes) {
                        throw new IOException("Response too large: " + address);
                    }
                }
                return buffer.toByteArray();
            }
        } finally {
            connection.disconnect();
        }
    }

    private BotSync() {}
}
