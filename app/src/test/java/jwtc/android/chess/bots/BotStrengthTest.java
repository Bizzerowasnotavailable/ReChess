package jwtc.android.chess.bots;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class BotStrengthTest {
    @Test
    public void everyLimitIsEitherDepthOrTime() {
        for (int rating = 0; rating <= 3500; rating += 25) {
            BotStrength strength = BotStrength.forRating(rating);
            assertTrue(strength.depth == 0 || strength.millis == 0);
            assertTrue(strength.depth >= 1 || strength.millis > 0);
            assertTrue(strength.blunderPercent >= 0 && strength.blunderPercent <= 100);
        }
    }

    @Test
    public void weakBotsBlunderMoreThanStrongBots() {
        int previous = 100;
        for (int rating = 0; rating < 2000; rating += 100) {
            BotStrength strength = BotStrength.forRating(rating);
            assertTrue(strength.blunderPercent <= previous);
            previous = strength.blunderPercent;
        }
        assertEquals(0, BotStrength.forRating(3000).blunderPercent);
    }

    @Test
    public void strongerBotsSearchDeeperOrLonger() {
        assertEquals(1, BotStrength.forRating(250).depth);
        assertEquals(3, BotStrength.forRating(1900).depth);
        assertTrue(BotStrength.forRating(2400).millis > BotStrength.forRating(2100).millis);
    }

    @Test
    public void mittensPlaysAtTheTopLevelDespiteItsJokeRating() {
        com.google.gson.JsonObject json = new com.google.gson.JsonObject();
        json.addProperty("id", "MittensBot");
        json.addProperty("name", "Mittens");
        json.addProperty("rating", 1);

        BotStrength strength = BotStrength.forBot(BotProfile.from(json));

        assertEquals(BotStrength.forRating(3200).millis, strength.millis);
        assertEquals(0, strength.blunderPercent);
        assertEquals("1", BotProfile.from(json).ratingLabel());
    }

    @Test
    public void aLowRatedBotStillPlaysWeakly() {
        com.google.gson.JsonObject json = new com.google.gson.JsonObject();
        json.addProperty("id", "SomeWeakBot");
        json.addProperty("rating", 1);

        BotStrength strength = BotStrength.forBot(BotProfile.from(json));

        assertEquals(BotStrength.forRating(1).blunderPercent, strength.blunderPercent);
    }

    @Test
    public void ratingsOutsideTheArchiveAreClamped() {
        assertEquals(
                BotStrength.forRating(0).blunderPercent,
                BotStrength.forRating(-500).blunderPercent);
        assertEquals(BotStrength.forRating(3200).millis, BotStrength.forRating(9000).millis);
    }
}
