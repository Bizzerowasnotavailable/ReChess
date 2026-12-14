package jwtc.android.chess.chesscom;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import jwtc.android.chess.R;
import jwtc.android.chess.bots.BotCatalog;
import jwtc.android.chess.bots.BotProfile;
import jwtc.android.chess.hotspotboard.HotspotBoardActivity;

/** The play menu: one time control, one green start button and the opponent rows. */
public class PlayMenuActivity extends AppCompatActivity {
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.cc_new_game);
        Inset.apply(findViewById(R.id.cc_root));
        prefs = getSharedPreferences("ChessPlayer", MODE_PRIVATE);

        bindTime();
        findViewById(R.id.ButtonTime)
                .setOnClickListener(v -> TimeControl.choose(this, prefs, this::bindTime));
        findViewById(R.id.ButtonBack).setOnClickListener(v -> finish());
        findViewById(R.id.ButtonStartGame)
                .setOnClickListener(
                        v ->
                                GameStarter.start(
                                        this,
                                        TimeControl.get(prefs),
                                        true,
                                        prefs.getString("botId", ""),
                                        true));
        findViewById(R.id.RowFriend)
                .setOnClickListener(
                        v -> startActivity(new Intent(this, HotspotBoardActivity.class)));
        findViewById(R.id.RowPerson)
                .setOnClickListener(
                        v -> GameStarter.start(this, TimeControl.get(prefs), false, "", true));
        findViewById(R.id.RowBots)
                .setOnClickListener(v -> startActivity(new Intent(this, BotsActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        bindOpponent();
    }

    private void bindTime() {
        ((TextView) findViewById(R.id.TextTime))
                .setText(TimeControl.label(this, TimeControl.get(prefs)));
    }

    private void bindOpponent() {
        BotProfile bot = BotCatalog.find(this, prefs.getString("botId", ""));
        ((TextView) findViewById(R.id.TextNewGameHint))
                .setText(
                        bot == null
                                ? getString(R.string.cc_new_game_vs_computer)
                                : getString(R.string.cc_new_game_vs, bot.name));
    }
}
