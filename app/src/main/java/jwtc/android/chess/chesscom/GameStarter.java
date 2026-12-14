package jwtc.android.chess.chesscom;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import jwtc.android.chess.play.PlayActivity;

/** Starts a fresh game from the new screens. */
final class GameStarter {
    private static final String PREFS = "ChessPlayer";

    static void start(Activity activity, int minutes, boolean vsBot, String botId, boolean white) {
        SharedPreferences prefs = activity.getSharedPreferences(PREFS, Activity.MODE_PRIVATE);
        long total = minutes * 60000L;
        prefs.edit()
                .putBoolean("opponent", vsBot)
                .putBoolean("myTurn", white)
                .putString("botId", botId == null ? "" : botId)
                .putString("game_pgn", null)
                .putString("FEN", null)
                .putString("setupFEN", null)
                .putLong("game_id", 0)
                .putLong("clockInitialMillies", total)
                .putLong("clockWhiteMillies", total)
                .putLong("clockBlackMillies", total)
                .putLong("clockIncrement", 0)
                .putLong("clockStartTime", System.currentTimeMillis())
                .apply();
        activity.startActivity(new Intent(activity, PlayActivity.class));
    }

    private GameStarter() {}
}
