package jwtc.android.chess.play;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.LruCache;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import jwtc.android.chess.R;
import jwtc.android.chess.bots.BotCatalog;
import jwtc.android.chess.bots.BotProfile;

/** Bot rows grouped by archive group, with a search filter. */
class BotPickerAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    interface OnBotClickListener {
        void onBotClick(BotProfile bot);
    }

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_BOT = 1;

    private final Context context;
    private final OnBotClickListener listener;
    private final List<BotProfile> bots;
    private final List<Object> rows = new ArrayList<>();
    private final LruCache<String, Bitmap> avatars = new LruCache<>(48);

    BotPickerAdapter(Context context, OnBotClickListener listener) {
        this.context = context;
        this.listener = listener;
        this.bots = BotCatalog.load(context);
        filter("");
    }

    void filter(String query) {
        String needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        rows.clear();
        String group = null;
        for (BotProfile bot : bots) {
            if (!needle.isEmpty() && !matches(bot, needle)) {
                continue;
            }
            if (!bot.group.equals(group)) {
                group = bot.group;
                rows.add(group);
            }
            rows.add(bot);
        }
        notifyDataSetChanged();
    }

    private static boolean matches(BotProfile bot, String needle) {
        return bot.name.toLowerCase(Locale.ROOT).contains(needle)
                || bot.group.toLowerCase(Locale.ROOT).contains(needle)
                || bot.username.toLowerCase(Locale.ROOT).contains(needle);
    }

    @Override
    public int getItemViewType(int position) {
        return rows.get(position) instanceof BotProfile ? TYPE_BOT : TYPE_HEADER;
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        if (viewType == TYPE_HEADER) {
            return new HeaderHolder(inflater.inflate(R.layout.bot_picker_header, parent, false));
        }
        return new BotHolder(inflater.inflate(R.layout.bot_picker_row, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Object row = rows.get(position);
        if (holder instanceof HeaderHolder) {
            ((HeaderHolder) holder).title.setText((String) row);
            return;
        }
        BotProfile bot = (BotProfile) row;
        BotHolder botHolder = (BotHolder) holder;
        botHolder.name.setText(bot.name);
        botHolder.meta.setText(
                context.getString(R.string.bots_row_meta, bot.ratingLabel(), bot.group));
        botHolder.itemView.setContentDescription(
                context.getString(R.string.bots_row_description, bot.name, bot.ratingLabel()));
        botHolder.itemView.setOnClickListener(v -> listener.onBotClick(bot));
        botHolder.avatar.setImageBitmap(avatar(bot));
        botHolder.avatar.setVisibility(bot.avatar.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private Bitmap avatar(BotProfile bot) {
        if (bot.avatar.isEmpty()) {
            return null;
        }
        Bitmap cached = avatars.get(bot.avatar);
        if (cached != null) {
            return cached;
        }
        try (InputStream input = context.getAssets().open(bot.avatar)) {
            Bitmap decoded = BitmapFactory.decodeStream(input);
            if (decoded != null) {
                avatars.put(bot.avatar, decoded);
            }
            return decoded;
        } catch (Exception error) {
            return null;
        }
    }

    private static class HeaderHolder extends RecyclerView.ViewHolder {
        final TextView title;

        HeaderHolder(View view) {
            super(view);
            title = view.findViewById(R.id.TextViewBotGroup);
        }
    }

    private static class BotHolder extends RecyclerView.ViewHolder {
        final ImageView avatar;
        final TextView name;
        final TextView meta;

        BotHolder(View view) {
            super(view);
            avatar = view.findViewById(R.id.ImageBotAvatar);
            name = view.findViewById(R.id.TextViewBotName);
            meta = view.findViewById(R.id.TextViewBotMeta);
        }
    }
}
