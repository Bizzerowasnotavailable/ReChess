package jwtc.android.chess.bots;

import android.content.Context;
import android.util.Log;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** The bot archive: built-in profiles first, then the ones fetched from the archive. */
public final class BotCatalog {
    private static final String TAG = "BotCatalog";
    private static final String ASSET_PATH = "bots/bots.json";
    private static final String SYNC_PATH = "bots/fetched-bots.json";

    private static List<BotProfile> cached;

    public static synchronized List<BotProfile> load(Context context) {
        if (cached != null) {
            return cached;
        }
        List<BotProfile> bots = new ArrayList<>();
        read(context, false, bots);
        read(context, true, bots);
        bots.sort(
                Comparator.<BotProfile, String>comparing(bot -> bot.group.toLowerCase(Locale.ROOT))
                        .thenComparingInt(bot -> bot.rating)
                        .thenComparing(bot -> bot.name.toLowerCase(Locale.ROOT)));
        cached = Collections.unmodifiableList(bots);
        return cached;
    }

    /** Drops the cached list after a check finds new bots. */
    public static synchronized void reload() {
        cached = null;
    }

    public static BotProfile find(Context context, String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        for (BotProfile bot : load(context)) {
            if (bot.id.equals(id)) {
                return bot;
            }
        }
        return null;
    }

    private static void read(Context context, boolean synced, List<BotProfile> out) {
        Set<String> known = new HashSet<>();
        for (BotProfile bot : out) {
            known.add(bot.id.toLowerCase(Locale.ROOT));
        }
        File syncedFile = new File(context.getFilesDir(), SYNC_PATH);
        if (synced && !syncedFile.isFile()) {
            return;
        }
        try (InputStream input =
                synced ? new FileInputStream(syncedFile) : context.getAssets().open(ASSET_PATH)) {
            JsonObject root =
                    JsonParser.parseReader(new InputStreamReader(input, StandardCharsets.UTF_8))
                            .getAsJsonObject();
            for (JsonElement element : root.getAsJsonArray("bots")) {
                BotProfile bot = BotProfile.from(element.getAsJsonObject());
                if (!bot.id.isEmpty() && known.add(bot.id.toLowerCase(Locale.ROOT))) {
                    out.add(bot);
                }
            }
        } catch (Exception error) {
            Log.w(TAG, "Cannot read " + (synced ? SYNC_PATH : ASSET_PATH), error);
        }
    }

    private BotCatalog() {}
}
