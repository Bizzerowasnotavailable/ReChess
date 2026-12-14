package jwtc.android.chess.chesscom;

import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import jwtc.android.chess.R;
import jwtc.android.chess.bots.BotAvatars;
import jwtc.android.chess.bots.BotCatalog;
import jwtc.android.chess.bots.BotProfile;
import jwtc.android.chess.bots.BotSync;

/** Pick a bot from the archive grid and start a game against it. */
public class BotsActivity extends AppCompatActivity {
    private static final int COLUMNS = 5;

    private SharedPreferences prefs;
    private List<BotProfile> bots;
    private BotGridAdapter adapter;
    private BotProfile selected;
    private boolean white = true;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.cc_bots);
        Inset.apply(findViewById(R.id.cc_root));
        prefs = getSharedPreferences("ChessPlayer", MODE_PRIVATE);
        bots = BotCatalog.load(this);

        selected = BotCatalog.find(this, prefs.getString("botId", ""));
        if (selected == null && !bots.isEmpty()) {
            selected = bots.get(0);
        }
        white = prefs.getBoolean("ccPlayWhite", true);

        RecyclerView list = findViewById(R.id.ListBots);
        GridLayoutManager layout = new GridLayoutManager(this, COLUMNS);
        layout.setSpanSizeLookup(
                new GridLayoutManager.SpanSizeLookup() {
                    @Override
                    public int getSpanSize(int position) {
                        return adapter != null && adapter.isSection(position) ? COLUMNS : 1;
                    }
                });
        list.setLayoutManager(layout);
        adapter = new BotGridAdapter(this, selected == null ? "" : selected.id, this::select);
        list.setAdapter(adapter);
        list.post(
                () -> {
                    int position = adapter.positionOf(selected == null ? "" : selected.id);
                    if (position != RecyclerView.NO_POSITION) {
                        layout.scrollToPositionWithOffset(position, 0);
                    }
                });

        findViewById(R.id.ButtonBack).setOnClickListener(v -> finish());
        findViewById(R.id.ButtonBotTime)
                .setOnClickListener(v -> TimeControl.choose(this, prefs, this::bindTime));
        findViewById(R.id.ButtonBotSide).setOnClickListener(v -> toggleSide());
        findViewById(R.id.ButtonBotPlay).setOnClickListener(v -> play());

        bindTime();
        bindSide();
        bindSelected();

        BotSync.check(
                this,
                false,
                (updated, failed) -> {
                    if (!updated) {
                        return;
                    }
                    bots = BotCatalog.load(this);
                    adapter.refresh();
                    bindSelected();
                });
    }

    private void select(BotProfile bot) {
        selected = bot;
        prefs.edit().putString("botId", bot.id).apply();
        adapter.setSelected(bot.id);
        bindSelected();
    }

    private void bindSelected() {
        if (selected == null) {
            return;
        }
        String speech =
                selected.description.isEmpty()
                        ? getString(R.string.cc_bot_speech_fallback)
                        : selected.description;
        ((TextView) findViewById(R.id.TextBotSpeech)).setText(speech);
        ((TextView) findViewById(R.id.TextBotTitle)).setText(selected.name);
        ((TextView) findViewById(R.id.TextBotRating)).setText(selected.ratingLabel());
        ((TextView) findViewById(R.id.TextBotGroup)).setText(selected.group);
        ImageView bubble = findViewById(R.id.ImageBotBubble);
        Bitmap avatar = BotAvatars.get(this, selected.avatar);
        bubble.setImageBitmap(avatar);
    }

    private void bindTime() {
        ((TextView) findViewById(R.id.TextBotTime))
                .setText(TimeControl.label(this, TimeControl.get(prefs)));
    }

    private void bindSide() {
        ((TextView) findViewById(R.id.TextBotSide))
                .setText(white ? R.string.cc_white : R.string.cc_black);
    }

    private void toggleSide() {
        white = !white;
        prefs.edit().putBoolean("ccPlayWhite", white).apply();
        bindSide();
    }

    private void play() {
        if (selected == null) {
            return;
        }
        GameStarter.start(this, TimeControl.get(prefs), true, selected.id, white);
    }
}
