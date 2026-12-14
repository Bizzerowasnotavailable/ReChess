package jwtc.android.chess.bots;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.Random;

/**
 * One bot's opening book: positions keyed by FEN placement, side to move and castling rights, each
 * with weighted moves. The moves come from the bot's Chess.com Polyglot book.
 */
public final class BotBook {
    private final JsonObject positions;

    private BotBook(JsonObject positions) {
        this.positions = positions;
    }

    public static BotBook parse(String json) {
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        JsonObject positions =
                root.has("positions") ? root.getAsJsonObject("positions") : new JsonObject();
        return new BotBook(positions);
    }

    public int size() {
        return positions.size();
    }

    /** Returns a weighted book move in coordinate notation for the position, or null. */
    public String pick(String fen, Random random) {
        if (fen == null) {
            return null;
        }
        JsonArray moves = positions.getAsJsonArray(key(fen));
        if (moves == null || moves.size() == 0) {
            return null;
        }
        int total = 0;
        for (JsonElement element : moves) {
            total += weight(element);
        }
        if (total <= 0) {
            return null;
        }
        int roll = random.nextInt(total);
        for (JsonElement element : moves) {
            roll -= weight(element);
            if (roll < 0) {
                return toStandardCoordinate(element.getAsJsonArray().get(0).getAsString());
            }
        }
        return null;
    }

    private static int weight(JsonElement element) {
        JsonArray move = element.getAsJsonArray();
        return Math.max(0, move.get(1).getAsInt());
    }

    /** The book key: piece placement, side to move and castling rights, without the counters. */
    static String key(String fen) {
        String[] fields = fen.trim().split("\\s+");
        if (fields.length < 3) {
            return "";
        }
        return fields[0] + " " + fields[1] + " " + fields[2];
    }

    /** Polyglot writes castling as king to rook; the app uses the king's destination square. */
    static String toStandardCoordinate(String uci) {
        switch (uci) {
            case "e1h1":
                return "e1g1";
            case "e1a1":
                return "e1c1";
            case "e8h8":
                return "e8g8";
            case "e8a8":
                return "e8c8";
            default:
                return uci;
        }
    }
}
