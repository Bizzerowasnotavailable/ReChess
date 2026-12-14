package jwtc.android.chess.chesscom;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import jwtc.android.chess.R;
import jwtc.android.chess.bots.BotAvatars;
import jwtc.android.chess.bots.BotProfile;

/** The end-of-game card: result, the bot's line, share, review and a new bot game. */
public class GameOverDialog extends Dialog {
    public interface Actions {
        void review();

        void newBot();
    }

    private final BotProfile bot;
    private final CharSequence title;
    private final CharSequence reason;
    private final CharSequence speech;
    private final String pgn;
    private final Actions actions;

    public GameOverDialog(
            @NonNull Activity activity,
            BotProfile bot,
            CharSequence title,
            CharSequence reason,
            CharSequence speech,
            String pgn,
            Actions actions) {
        super(activity);
        this.bot = bot;
        this.title = title;
        this.reason = reason;
        this.speech = speech;
        this.pgn = pgn;
        this.actions = actions;
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.cc_game_over);

        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setDimAmount(0.6f);
            window.setLayout(
                    (int) (getContext().getResources().getDisplayMetrics().widthPixels * 0.94f),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        ((TextView) findViewById(R.id.TextGameOverTitle)).setText(title);
        ((TextView) findViewById(R.id.TextGameOverReason)).setText(reason);

        View bubble = findViewById(R.id.LayoutGameOverBubble);
        if (bot == null || speech == null || speech.length() == 0) {
            bubble.setVisibility(View.GONE);
        } else {
            ((TextView) findViewById(R.id.TextGameOverSpeech)).setText(speech);
            ((ImageView) findViewById(R.id.ImageGameOverAvatar))
                    .setImageDrawable(BotAvatars.round(getContext(), bot.avatar));
        }

        findViewById(R.id.ButtonGameOverShare).setOnClickListener(v -> share());
        findViewById(R.id.ButtonGameOverClose).setOnClickListener(v -> dismiss());
        findViewById(R.id.ButtonGameReview)
                .setOnClickListener(
                        v -> {
                            dismiss();
                            actions.review();
                        });
        findViewById(R.id.ButtonNewBot)
                .setOnClickListener(
                        v -> {
                            dismiss();
                            actions.newBot();
                        });
    }

    private void share() {
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_SUBJECT, getContext().getString(R.string.cc_share_game));
        send.putExtra(Intent.EXTRA_TEXT, pgn);
        getContext()
                .startActivity(
                        Intent.createChooser(send, getContext().getString(R.string.cc_share_game)));
    }
}
