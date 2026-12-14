package jwtc.android.chess.chesscom;

import android.app.Activity;
import android.content.SharedPreferences;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import jwtc.android.chess.R;

/** The time control picked on the new game and bots screens. */
final class TimeControl {
    private static final String KEY = "ccMinutes";
    private static final int DEFAULT = 10;
    private static final int[] OPTIONS = {1, 3, 5, 10, 15, 30};

    static int get(SharedPreferences prefs) {
        return prefs.getInt(KEY, DEFAULT);
    }

    static String label(Activity activity, int minutes) {
        return activity.getString(R.string.cc_minutes, minutes);
    }

    static void choose(Activity activity, SharedPreferences prefs, Runnable onChanged) {
        int minutes = get(prefs);
        String[] labels = new String[OPTIONS.length];
        int checked = 0;
        for (int i = 0; i < OPTIONS.length; i++) {
            labels[i] = label(activity, OPTIONS[i]);
            if (OPTIONS[i] == minutes) {
                checked = i;
            }
        }
        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.cc_time_control)
                .setSingleChoiceItems(
                        labels,
                        checked,
                        (dialog, which) -> {
                            prefs.edit().putInt(KEY, OPTIONS[which]).apply();
                            dialog.dismiss();
                            onChanged.run();
                        })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private TimeControl() {}
}
