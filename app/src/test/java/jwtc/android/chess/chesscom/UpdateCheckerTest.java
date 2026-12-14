package jwtc.android.chess.chesscom;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class UpdateCheckerTest {
    @Test
    public void newerNumbersWin() {
        assertTrue(UpdateChecker.isNewer("0.7.0", "0.6.9"));
        assertTrue(UpdateChecker.isNewer("0.6.10", "0.6.9"));
        assertTrue(UpdateChecker.isNewer("1.0", "0.9.9"));
        assertFalse(UpdateChecker.isNewer("0.6.9", "0.6.9"));
        assertFalse(UpdateChecker.isNewer("0.6.8", "0.6.9"));
    }

    @Test
    public void normalizeStripsTheTagPrefix() {
        assertEquals("1.2.3", UpdateChecker.normalize("v1.2.3"));
        assertEquals("1.2.3", UpdateChecker.normalize(" V1.2.3 "));
        assertEquals("", UpdateChecker.normalize("nightly"));
        assertEquals("", UpdateChecker.normalize(null));
    }
}
