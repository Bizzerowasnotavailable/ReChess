package jwtc.android.chess.bots;

import com.google.gson.JsonObject;

/** One archived Chess.com bot, as far as offline play needs it. */
public final class BotProfile {
    public final String id;
    public final String username;
    public final String name;
    public final String group;
    public final String year;
    public final int rating;
    public final String ratingText;
    public final int skill;
    public final String personality;
    public final String book;
    public final String description;
    public final String avatar;

    private BotProfile(JsonObject json) {
        id = string(json, "id");
        username = string(json, "username");
        name = string(json, "name");
        group = string(json, "group");
        year = string(json, "year");
        rating = json.has("rating") ? json.get("rating").getAsInt() : 0;
        ratingText = string(json, "ratingText");
        skill = json.has("skill") ? json.get("skill").getAsInt() : 0;
        personality = string(json, "personality");
        book = string(json, "book");
        description = string(json, "description");
        avatar = string(json, "avatar");
    }

    public static BotProfile from(JsonObject json) {
        return new BotProfile(json);
    }

    /** The rating as shown by the archive: its own label when it has one, the number otherwise. */
    public String ratingLabel() {
        return ratingText.isEmpty() ? Integer.toString(rating) : ratingText;
    }

    private static String string(JsonObject json, String key) {
        return json.has(key) && !json.get(key).isJsonNull() ? json.get(key).getAsString() : "";
    }
}
