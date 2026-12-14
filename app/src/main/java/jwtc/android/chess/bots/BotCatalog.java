package jwtc.android.chess.bots;

import android.content.Context;
import android.util.Log;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The bundled bot archive: profiles only, no engine and no network. */
public final class BotCatalog {
    private static final String TAG = "BotCatalog";
    private static final String PATH = "bots/bots.json";

    private static List<BotProfile> cached;

    public static synchronized List<BotProfile> load(Context context) {
        if (cached != null) {
            return cached;
        }
        List<BotProfile> bots = new ArrayList<>();
        try (InputStream input = context.getAssets().open(PATH)) {
            JsonObject root =
                    JsonParser.parseReader(new InputStreamReader(input, StandardCharsets.UTF_8))
                            .getAsJsonObject();
            for (JsonElement element : root.getAsJsonArray("bots")) {
                bots.add(BotProfile.from(element.getAsJsonObject()));
            }
        } catch (Exception error) {
            Log.w(TAG, "Cannot read " + PATH, error);
        }
        cached = Collections.unmodifiableList(bots);
        return cached;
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

    private BotCatalog() {}
}
