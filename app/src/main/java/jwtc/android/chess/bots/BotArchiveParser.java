package jwtc.android.chess.bots;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Turns the archive's grouped bot list into the flat entries the app bundles. The archive is not
 * ours, so every field is checked and every bad entry is skipped instead of trusted.
 */
public final class BotArchiveParser {
    private static final int MAX_BOTS = 2000;
    private static final int MAX_RATING = 4000;
    private static final int MAX_SKILL = 25;

    /** Sanitized entries in the bundled JSON shape, plus the image URL for the avatar download. */
    public static List<JsonObject> parseJson(String body) {
        List<JsonObject> bots = new ArrayList<>();
        if (body == null || body.trim().isEmpty()) {
            return bots;
        }
        JsonObject root = JsonParser.parseString(body).getAsJsonObject();
        JsonArray groups = root.getAsJsonArray("botGroups");
        if (groups == null) {
            return bots;
        }
        Set<String> usernames = new HashSet<>();
        Set<String> ids = new HashSet<>();
        for (JsonElement groupElement : groups) {
            if (!groupElement.isJsonObject()) {
                continue;
            }
            JsonObject group = groupElement.getAsJsonObject();
            JsonArray entries = group.getAsJsonArray("botPersonalities");
            if (entries == null) {
                continue;
            }
            String groupName = string(group, "name");
            String groupYear = string(group, "year");
            for (JsonElement entry : entries) {
                if (bots.size() >= MAX_BOTS) {
                    return bots;
                }
                if (!entry.isJsonObject()) {
                    continue;
                }
                JsonObject bot = entry.getAsJsonObject();
                String username = string(bot, "username");
                if (username.isEmpty() || !usernames.add(username.toLowerCase(Locale.ROOT))) {
                    continue;
                }
                JsonObject out = new JsonObject();
                out.addProperty("id", uniqueId(slug(username), ids));
                out.addProperty("username", username);
                out.addProperty("name", first(string(bot, "name"), username));
                out.addProperty("group", first(string(bot, "classification"), groupName));
                out.addProperty("year", first(groupYear, string(bot, "_archiveYear")));
                out.addProperty("rating", clamp(intValue(bot, "rating"), 0, MAX_RATING));
                out.addProperty("ratingText", string(bot, "ratingText"));
                out.addProperty("skill", clamp(intValue(bot, "komodoSkillLevel"), 0, MAX_SKILL));
                out.addProperty("personality", string(bot, "personality"));
                out.addProperty("book", string(bot, "book"));
                out.addProperty("description", string(bot, "description"));
                out.addProperty("avatar", "");
                out.addProperty(
                        "imageUrl",
                        first(string(bot, "imageUrl"), string(bot, "avatarWithoutBackground")));
                bots.add(out);
            }
        }
        return bots;
    }

    public static List<BotProfile> parse(String body) {
        List<BotProfile> profiles = new ArrayList<>();
        for (JsonObject json : parseJson(body)) {
            profiles.add(BotProfile.from(json));
        }
        return profiles;
    }

    static String slug(String text) {
        String slug = text.replaceAll("[^A-Za-z0-9._-]+", "_").replaceAll("^_+|_+$", "");
        return slug.isEmpty() ? "bot" : slug;
    }

    private static String uniqueId(String slug, Set<String> used) {
        String id = slug;
        int suffix = 2;
        while (!used.add(id.toLowerCase(Locale.ROOT))) {
            id = slug + "-" + suffix;
            suffix++;
        }
        return id;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static String first(String value, String fallback) {
        return value.isEmpty() ? fallback : value;
    }

    private static int intValue(JsonObject json, String key) {
        JsonElement element = json.get(key);
        if (element == null || element.isJsonNull() || !element.isJsonPrimitive()) {
            return 0;
        }
        try {
            return element.getAsInt();
        } catch (RuntimeException error) {
            return 0;
        }
    }

    private static String string(JsonObject json, String key) {
        JsonElement element = json.get(key);
        if (element == null || element.isJsonNull() || !element.isJsonPrimitive()) {
            return "";
        }
        try {
            return element.getAsString().trim();
        } catch (RuntimeException error) {
            return "";
        }
    }

    private BotArchiveParser() {}
}
