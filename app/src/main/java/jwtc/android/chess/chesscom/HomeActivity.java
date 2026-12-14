package jwtc.android.chess.chesscom;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;
import jwtc.android.chess.GamesListActivity;
import jwtc.android.chess.R;
import jwtc.android.chess.bots.BotAvatars;
import jwtc.android.chess.bots.BotCatalog;
import jwtc.android.chess.bots.BotProfile;
import jwtc.android.chess.practice.PracticeActivity;
import jwtc.android.chess.puzzle.PuzzleActivity;

/** The start screen of the fork: a dark page with cards and one green action. */
public class HomeActivity extends AppCompatActivity {
    private static final int STRIP_SIZE = 8;

    private SharedPreferences prefs;
    private List<BotProfile> bots;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.cc_home);
        Inset.apply(findViewById(R.id.cc_root));
        prefs = getSharedPreferences("ChessPlayer", MODE_PRIVATE);
        bots = BotCatalog.load(this);

        ((TextView) findViewById(R.id.TextStatBotsValue)).setText(Integer.toString(bots.size()));

        findViewById(R.id.ButtonHomePlay)
                .setOnClickListener(v -> startActivity(new Intent(this, PlayMenuActivity.class)));
        findViewById(R.id.CardBot).setOnClickListener(v -> openBots());
        findViewById(R.id.ButtonHomeBotPlay).setOnClickListener(v -> openBots());
        findViewById(R.id.TextHomeBotsAll).setOnClickListener(v -> openBots());
        findViewById(R.id.CardStatBots).setOnClickListener(v -> openBots());
        findViewById(R.id.CardPuzzles).setOnClickListener(v -> openPuzzles());
        findViewById(R.id.ButtonSolve).setOnClickListener(v -> openPuzzles());
        findViewById(R.id.CardStatPuzzles).setOnClickListener(v -> openPuzzles());
        findViewById(R.id.CardStatPractice)
                .setOnClickListener(v -> startActivity(new Intent(this, PracticeActivity.class)));
        findViewById(R.id.NavPuzzles).setOnClickListener(v -> openPuzzles());
        findViewById(R.id.NavLearn)
                .setOnClickListener(v -> startActivity(new Intent(this, PracticeActivity.class)));
        findViewById(R.id.NavMore)
                .setOnClickListener(v -> startActivity(new Intent(this, MoreActivity.class)));
        findViewById(R.id.NavWatch)
                .setOnClickListener(v -> startActivity(new Intent(this, GamesListActivity.class)));

        UpdateChecker.check(
                this,
                false,
                (version, url, failed) -> {
                    if (version != null && !isFinishing() && !isDestroyed()) {
                        UpdateChecker.show(this, version);
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        bindBot();
    }

    private void bindBot() {
        BotProfile bot = BotCatalog.find(this, prefs.getString("botId", ""));
        if (bot == null && !bots.isEmpty()) {
            bot = bots.get(0);
        }
        if (bot == null) {
            return;
        }
        ((TextView) findViewById(R.id.TextHomeBotName)).setText(bot.name);
        ((TextView) findViewById(R.id.TextHomeBotMeta))
                .setText(getString(R.string.bots_row_meta, bot.ratingLabel(), bot.group));
        ImageView image = findViewById(R.id.ImageHomeBot);
        Bitmap avatar = BotAvatars.get(this, bot.avatar);
        image.setImageBitmap(avatar);
        image.setVisibility(avatar == null ? View.GONE : View.VISIBLE);
        fillStrip();
    }

    private void fillStrip() {
        LinearLayout strip = findViewById(R.id.LayoutHomeBots);
        strip.removeAllViews();
        int shown = 0;
        for (BotProfile bot : bots) {
            if (shown >= STRIP_SIZE) {
                break;
            }
            Bitmap avatar = BotAvatars.get(this, bot.avatar);
            if (avatar == null) {
                continue;
            }
            ImageView image = new ImageView(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(52), dp(52));
            params.setMarginEnd(dp(8));
            image.setLayoutParams(params);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            image.setBackgroundResource(R.drawable.cc_tile);
            image.setContentDescription(bot.name);
            image.setImageBitmap(avatar);
            image.setOnClickListener(v -> openBots());
            strip.addView(image);
            shown++;
        }
        strip.setGravity(Gravity.CENTER_VERTICAL);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void openPuzzles() {
        startActivity(new Intent(this, PuzzleActivity.class));
    }

    private void openBots() {
        startActivity(new Intent(this, BotsActivity.class));
    }
}
