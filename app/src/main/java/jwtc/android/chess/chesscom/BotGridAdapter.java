package jwtc.android.chess.chesscom;

import android.content.Context;
import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import jwtc.android.chess.R;
import jwtc.android.chess.bots.BotAvatars;
import jwtc.android.chess.bots.BotProfile;

/** The bot grid, grouped the same way as the archive. */
class BotGridAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    interface OnBotClickListener {
        void onBotClick(BotProfile bot);
    }

    private static final int TYPE_SECTION = 0;
    private static final int TYPE_BOT = 1;

    private final Context context;
    private final OnBotClickListener listener;
    private final List<Object> rows = new ArrayList<>();
    private String selectedId;

    BotGridAdapter(Context context, String selectedId, OnBotClickListener listener) {
        this.context = context;
        this.selectedId = selectedId;
        this.listener = listener;
        buildRows();
    }

    private void buildRows() {
        rows.clear();
        List<BotProfile> bots = jwtc.android.chess.bots.BotCatalog.load(context);
        int start = 0;
        while (start < bots.size()) {
            String group = bots.get(start).group;
            int end = start;
            while (end < bots.size() && bots.get(end).group.equals(group)) {
                end++;
            }
            rows.add(new Section(group, end - start));
            rows.addAll(bots.subList(start, end));
            start = end;
        }
    }

    /** Rebuilds the rows after the catalog has new bots. */
    void refresh() {
        buildRows();
        notifyDataSetChanged();
    }

    boolean isSection(int position) {
        return rows.get(position) instanceof Section;
    }

    void setSelected(String id) {
        selectedId = id;
        notifyDataSetChanged();
    }

    int positionOf(String id) {
        for (int i = 0; i < rows.size(); i++) {
            Object row = rows.get(i);
            if (row instanceof BotProfile && ((BotProfile) row).id.equals(id)) {
                return i;
            }
        }
        return RecyclerView.NO_POSITION;
    }

    @Override
    public int getItemViewType(int position) {
        return isSection(position) ? TYPE_SECTION : TYPE_BOT;
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        if (viewType == TYPE_SECTION) {
            return new SectionHolder(inflater.inflate(R.layout.cc_bot_section, parent, false));
        }
        return new BotHolder(inflater.inflate(R.layout.cc_bot_tile, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Object row = rows.get(position);
        if (holder instanceof SectionHolder) {
            Section section = (Section) row;
            ((SectionHolder) holder)
                    .title.setText(
                            context.getString(
                                    R.string.cc_bot_group_count, section.group, section.count));
            return;
        }
        BotProfile bot = (BotProfile) row;
        BotHolder botHolder = (BotHolder) holder;
        botHolder.name.setText(bot.name);
        botHolder.tile.setBackgroundResource(
                bot.id.equals(selectedId) ? R.drawable.cc_tile_selected : R.drawable.cc_tile);
        Bitmap avatar = BotAvatars.get(context, bot.avatar);
        botHolder.avatar.setImageBitmap(avatar);
        botHolder.avatar.setVisibility(avatar == null ? View.INVISIBLE : View.VISIBLE);
        botHolder.itemView.setContentDescription(
                context.getString(R.string.bots_row_description, bot.name, bot.ratingLabel()));
        botHolder.itemView.setOnClickListener(v -> listener.onBotClick(bot));
    }

    private static class Section {
        final String group;
        int count;

        Section(String group, int count) {
            this.group = group;
            this.count = count;
        }
    }

    private static class SectionHolder extends RecyclerView.ViewHolder {
        final TextView title;

        SectionHolder(View view) {
            super(view);
            title = view.findViewById(R.id.TextBotSection);
        }
    }

    private static class BotHolder extends RecyclerView.ViewHolder {
        final ImageView avatar;
        final ImageView tile;
        final TextView name;

        BotHolder(View view) {
            super(view);
            avatar = view.findViewById(R.id.ImageBotTile);
            tile = avatar;
            name = view.findViewById(R.id.TextBotTileName);
        }
    }
}
