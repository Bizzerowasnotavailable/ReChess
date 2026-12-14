package jwtc.android.chess.bots;

/**
 * Approximate playing strength for one archived bot rating. The archive holds the Chess.com
 * configuration numbers but not their engine, so a rating maps to a local search limit plus a
 * chance to play a random legal move instead of the engine's choice.
 */
public final class BotStrength {
    /** Search depth in plies, or 0 when the search is limited by time. */
    public final int depth;

    /** Search time in milliseconds, or 0 when the search is limited by depth. */
    public final int millis;

    /** Percentage of moves played at random instead of by the engine. */
    public final int blunderPercent;

    private BotStrength(int depth, int millis, int blunderPercent) {
        this.depth = depth;
        this.millis = millis;
        this.blunderPercent = blunderPercent;
    }

    /**
     * The bot the archive lists as "Mittens": its rating line says 1 as a joke, but the reference
     * bot plays at the top level, so only its displayed rating is low.
     */
    private static final String MITTENS_ID = "MittensBot";

    /** Strength for a profile: the rating, except for the joke rating of Mittens. */
    public static BotStrength forBot(BotProfile bot) {
        if (bot != null && MITTENS_ID.equals(bot.id)) {
            return forRating(3200);
        }
        return forRating(bot == null ? 0 : bot.rating);
    }

    public static BotStrength forRating(int rating) {
        int value = Math.max(0, Math.min(rating, 3200));
        if (value < 500) {
            return new BotStrength(1, 0, 55);
        }
        if (value < 800) {
            return new BotStrength(1, 0, 40);
        }
        if (value < 1100) {
            return new BotStrength(2, 0, 30);
        }
        if (value < 1400) {
            return new BotStrength(2, 0, 18);
        }
        if (value < 1700) {
            return new BotStrength(3, 0, 10);
        }
        if (value < 2000) {
            return new BotStrength(3, 0, 4);
        }
        if (value < 2300) {
            return new BotStrength(0, 500, 0);
        }
        if (value < 2600) {
            return new BotStrength(0, 1500, 0);
        }
        return new BotStrength(0, 3000, 0);
    }
}
