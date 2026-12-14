package jwtc.android.chess.bots;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import org.junit.Test;

public class BotBookTest {
    private static final String START = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq";
    private static final String CASTLING = "r3k2r/8/8/8/8/8/8/R3K2R w KQkq";
    private static final String POSITIONS =
            "{\"positions\":{\""
                    + START
                    + "\":[[\"e2e4\",3],[\"d2d4\",1]],\""
                    + CASTLING
                    + "\":[[\"e1h1\",5],[\"e1a1\",2]]}}";

    private static BotBook book() {
        return BotBook.parse(POSITIONS);
    }

    @Test
    public void picksOnlyMovesStoredForThePosition() {
        BotBook book = book();
        Random random = new Random(7);
        Set<String> moves = new HashSet<>();
        moves.add("e2e4");
        moves.add("d2d4");
        for (int i = 0; i < 200; i++) {
            assertTrue(moves.contains(book.pick(START + " - 0 1", random)));
        }
    }

    @Test
    public void unknownPositionHasNoBookMove() {
        assertNull(book().pick("8/8/8/8/8/8/8/K6k w - 0 1", new Random(1)));
        assertNull(book().pick(null, new Random(1)));
    }

    @Test
    public void keysIgnoreMoveCountersAndEnPassant() {
        assertEquals(START, BotBook.key(START + " - 12 34"));
        assertEquals("", BotBook.key("nonsense"));
    }

    @Test
    public void castlingIsRewrittenToTheKingsDestinationSquare() {
        assertEquals("e1g1", BotBook.toStandardCoordinate("e1h1"));
        assertEquals("e1c1", BotBook.toStandardCoordinate("e1a1"));
        assertEquals("e8g8", BotBook.toStandardCoordinate("e8h8"));
        assertEquals("e8c8", BotBook.toStandardCoordinate("e8a8"));
        assertEquals("e2e4", BotBook.toStandardCoordinate("e2e4"));
        assertEquals("e7e8q", BotBook.toStandardCoordinate("e7e8q"));
    }

    @Test
    public void bookMoveIsPickedFromTheRightPosition() {
        BotBook book = book();
        for (int i = 0; i < 50; i++) {
            String move = book.pick(CASTLING + " - 3 2", new Random(i));
            assertTrue("e1g1".equals(move) || "e1c1".equals(move));
        }
    }
}
