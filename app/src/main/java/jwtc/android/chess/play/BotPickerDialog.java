package jwtc.android.chess.play;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import jwtc.android.chess.R;
import jwtc.android.chess.bots.BotProfile;
import jwtc.android.chess.helpers.MaterialResultDialog;

/** Picks the archived bot the engine plays as. */
public class BotPickerDialog extends MaterialResultDialog<Bundle> {
    public interface OnBotPicked {
        /** Null means the generic computer instead of an archived bot. */
        void onBotPicked(@Nullable BotProfile bot);
    }

    public BotPickerDialog(
            @NonNull Context context, @Nullable String currentId, OnBotPicked listener) {
        super(context, (requestCode, data) -> {}, 0);
        setContentView(R.layout.bot_picker);
        setTitle(R.string.title_pick_bot);

        RecyclerView list = findViewById(R.id.RecyclerViewBots);
        list.setLayoutManager(new LinearLayoutManager(context));
        list.setHasFixedSize(false);
        BotPickerAdapter adapter =
                new BotPickerAdapter(
                        context,
                        bot -> {
                            listener.onBotPicked(bot);
                            dismiss();
                        });
        list.setAdapter(adapter);

        EditText search = findViewById(R.id.EditSearchBot);
        search.addTextChangedListener(
                new TextWatcher() {
                    @Override
                    public void beforeTextChanged(
                            CharSequence text, int start, int count, int after) {}

                    @Override
                    public void onTextChanged(
                            CharSequence text, int start, int before, int count) {}

                    @Override
                    public void afterTextChanged(Editable text) {
                        adapter.filter(text == null ? "" : text.toString());
                    }
                });

        findViewById(R.id.ButtonGenericBot)
                .setOnClickListener(
                        v -> {
                            listener.onBotPicked(null);
                            dismiss();
                        });

        setNegativeButton(R.string.button_cancel, v -> dismiss());
    }
}
