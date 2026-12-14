package jwtc.android.chess.bots;

import android.content.Context;
import android.util.Log;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Random;

/** A selected bot: its profile, its strength settings and its opening book. */
public final class BotOpponent {
    private static final String TAG = "BotOpponent";
    private static final String BOOK_DIR = "bots/books/";

    private final Context context;
    private final BotProfile profile;
    private final BotStrength strength;
    private BotBook book;
    private boolean bookLoaded;

    private BotOpponent(Context context, BotProfile profile) {
        this.context = context;
        this.profile = profile;
        this.strength = BotStrength.forBot(profile);
    }

    /** Loads the bot with this id, or null when the id is empty or unknown. */
    public static BotOpponent load(Context context, String id) {
        BotProfile profile = BotCatalog.find(context, id);
        if (profile == null) {
            return null;
        }
        return new BotOpponent(context.getApplicationContext(), profile);
    }

    public BotProfile profile() {
        return profile;
    }

    public BotStrength strength() {
        return strength;
    }

    public String displayName() {
        return profile.name + " (" + profile.ratingLabel() + ")";
    }

    /** A weighted opening move for the position, in coordinate notation, or null. */
    public String bookMove(String fen, Random random) {
        BotBook loaded = book();
        return loaded == null ? null : loaded.pick(fen, random);
    }

    private BotBook book() {
        if (!bookLoaded) {
            bookLoaded = true;
            if (!profile.book.isEmpty()) {
                String path = BOOK_DIR + profile.book + ".json";
                File downloaded = new File(context.getFilesDir(), path);
                try (InputStream input =
                        downloaded.isFile()
                                ? new FileInputStream(downloaded)
                                : context.getAssets().open(path)) {
                    StringBuilder text = new StringBuilder();
                    try (BufferedReader reader =
                            new BufferedReader(
                                    new InputStreamReader(input, StandardCharsets.UTF_8))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            text.append(line);
                        }
                    }
                    book = BotBook.parse(text.toString());
                } catch (Exception error) {
                    Log.w(TAG, "Cannot read " + path, error);
                }
            }
        }
        return book;
    }
}
