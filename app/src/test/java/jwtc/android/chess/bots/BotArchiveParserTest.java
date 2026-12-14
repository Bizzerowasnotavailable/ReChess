package jwtc.android.chess.bots;

import static org.junit.Assert.assertEquals;

import com.google.gson.JsonObject;
import java.util.List;
import org.junit.Test;

public class BotArchiveParserTest {
    private static final String ARCHIVE =
            "{\"botGroups\":[{\"name\":\"Meme Bots\",\"year\":\"2021\",\"botPersonalities\":["
                    + "{\"username\":\"alpha\",\"name\":\"Alpha\",\"rating\":400,"
                    + "\"komodoSkillLevel\":3,\"book\":\"komodo\","
                    + "\"imageUrl\":\"https://example.test/a.png\"},"
                    + "{\"username\":\"ALPHA\",\"name\":\"Alpha again\",\"rating\":900},"
                    + "{\"username\":\"\",\"name\":\"No user\",\"rating\":100},"
                    + "{\"username\":\"beta\",\"rating\":999999}]},"
                    + "{\"name\":\"Other\",\"botPersonalities\":["
                    + "{\"username\":\"gamma\",\"name\":\"\"}]}]}";

    @Test
    public void skipsBlankUsernamesAndDuplicates() {
        List<JsonObject> bots = BotArchiveParser.parseJson(ARCHIVE);

        assertEquals(3, bots.size());
        assertEquals("alpha", bots.get(0).get("id").getAsString());
        assertEquals("beta", bots.get(1).get("id").getAsString());
        assertEquals("gamma", bots.get(2).get("id").getAsString());
    }

    @Test
    public void fillsDefaultsAndClampsNumbers() {
        JsonObject beta = BotArchiveParser.parseJson(ARCHIVE).get(1);

        assertEquals("beta", beta.get("name").getAsString());
        assertEquals(4000, beta.get("rating").getAsInt());
        assertEquals("Meme Bots", beta.get("group").getAsString());
        assertEquals("", beta.get("book").getAsString());
        assertEquals(0, beta.get("skill").getAsInt());
    }

    @Test
    public void keepsTheArchiveFieldsNewBotsNeed() {
        JsonObject alpha = BotArchiveParser.parseJson(ARCHIVE).get(0);

        assertEquals("Meme Bots", alpha.get("group").getAsString());
        assertEquals(3, alpha.get("skill").getAsInt());
        assertEquals("komodo", alpha.get("book").getAsString());
        assertEquals("https://example.test/a.png", alpha.get("imageUrl").getAsString());
    }
}
