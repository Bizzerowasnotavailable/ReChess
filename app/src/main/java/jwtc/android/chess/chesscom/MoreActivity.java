package jwtc.android.chess.chesscom;

import android.content.Intent;
import android.content.pm.PackageInfo;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import jwtc.android.chess.GamesListActivity;
import jwtc.android.chess.R;
import jwtc.android.chess.activities.AccessibilityPreferences;
import jwtc.android.chess.activities.BoardPreferencesActivity;
import jwtc.android.chess.bots.BotSync;
import jwtc.android.chess.hotspotboard.HotspotBoardActivity;
import jwtc.android.chess.study.StudiesActivity;

/** Settings and secondary features, without the old tile screen. */
public class MoreActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.cc_more);
        Inset.apply(findViewById(R.id.cc_root));
        findViewById(R.id.ButtonBack).setOnClickListener(v -> finish());

        LinearLayout list = findViewById(R.id.ListMore);
        addRow(list, "💾", R.string.app_name_save_games, GamesListActivity.class);
        addRow(list, "📚", R.string.studies, StudiesActivity.class);
        addRow(list, "📡", R.string.start_wifiboard, HotspotBoardActivity.class);
        addRow(list, "🎨", R.string.start_boardpreferences, BoardPreferencesActivity.class);
        addRow(list, "♿", R.string.start_accessibility_preferences, AccessibilityPreferences.class);
        addRow(list, "⬇", R.string.cc_bots_check, v -> checkBots());
        addRow(list, "⬆", R.string.cc_check_updates, v -> checkUpdates());

        TextView version = findViewById(R.id.TextMoreVersion);
        version.setText(getString(R.string.cc_more_version, versionName()));
    }

    private String versionName() {
        try {
            PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), 0);
            return info.versionName;
        } catch (Exception error) {
            return "";
        }
    }

    /** Asks GitHub for a newer release and reports the result. */
    private void checkUpdates() {
        Toast.makeText(this, R.string.cc_checking_updates, Toast.LENGTH_SHORT).show();
        UpdateChecker.check(
                this,
                true,
                (version, url, failed) -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    if (failed) {
                        Toast.makeText(this, R.string.cc_update_failed, Toast.LENGTH_LONG).show();
                    } else if (version != null) {
                        UpdateChecker.show(this, version);
                    } else {
                        Toast.makeText(this, R.string.cc_update_latest, Toast.LENGTH_LONG).show();
                    }
                });
    }

    /** Asks the archive for new bots and reports the result. */
    private void checkBots() {
        Toast.makeText(this, R.string.cc_bots_checking, Toast.LENGTH_SHORT).show();
        BotSync.check(
                this,
                true,
                (updated, failed) ->
                        Toast.makeText(
                                        this,
                                        failed
                                                ? R.string.cc_bots_check_failed
                                                : updated
                                                        ? R.string.cc_bots_check_done
                                                        : R.string.cc_bots_check_none,
                                        Toast.LENGTH_LONG)
                                .show());
    }

    private void addRow(LinearLayout list, String icon, int titleRes, Class<?> destination) {
        addRow(
                list,
                icon,
                titleRes,
                v -> startActivity(new Intent(MoreActivity.this, destination)));
    }

    private void addRow(LinearLayout list, String icon, int titleRes, View.OnClickListener click) {
        LinearLayout row = new LinearLayout(this);
        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(56));
        params.setMargins(0, 0, 0, dp(10));
        row.setLayoutParams(params);
        row.setBackgroundResource(R.drawable.cc_card);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setClickable(true);
        row.setFocusable(true);
        row.setContentDescription(getString(titleRes));

        TextView iconView = new TextView(this);
        iconView.setText(icon);
        iconView.setTextSize(18);
        iconView.setPadding(dp(16), 0, dp(10), 0);
        iconView.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(iconView);

        TextView titleView = new TextView(this);
        LinearLayout.LayoutParams titleParams =
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        titleView.setLayoutParams(titleParams);
        titleView.setText(titleRes);
        titleView.setTextColor(getColor(R.color.ccText));
        titleView.setTextSize(16);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        row.addView(titleView);

        TextView chevron = new TextView(this);
        chevron.setText("›");
        chevron.setTextColor(getColor(R.color.ccTextDim));
        chevron.setTextSize(20);
        chevron.setPadding(dp(10), 0, dp(16), 0);
        row.addView(chevron);

        row.setOnClickListener(click);
        list.addView(row);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
