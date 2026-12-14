package jwtc.android.chess.chesscom;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import androidx.annotation.NonNull;
import jwtc.android.chess.R;

/** The options opened from the match bar: the actions a player needs during a game. */
public class PlayOptionsDialog extends Dialog {
    public interface Actions {
        void flipBoard();

        void explorer();

        void shareGame();

        void saveGame();
    }

    private final Actions actions;

    public PlayOptionsDialog(@NonNull Activity activity, Actions actions) {
        super(activity);
        this.actions = actions;
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.cc_play_options);

        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setDimAmount(0.5f);
            window.setLayout(
                    (int) (getContext().getResources().getDisplayMetrics().widthPixels * 0.92f),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        findViewById(R.id.ButtonPlayOptionsClose).setOnClickListener(v -> dismiss());
        findViewById(R.id.OptionFlipBoard)
                .setOnClickListener(
                        v -> {
                            dismiss();
                            actions.flipBoard();
                        });
        findViewById(R.id.OptionExplorer)
                .setOnClickListener(
                        v -> {
                            dismiss();
                            actions.explorer();
                        });
        findViewById(R.id.OptionShareGame)
                .setOnClickListener(
                        v -> {
                            dismiss();
                            actions.shareGame();
                        });
        findViewById(R.id.OptionSaveGame)
                .setOnClickListener(
                        v -> {
                            dismiss();
                            actions.saveGame();
                        });
    }
}
