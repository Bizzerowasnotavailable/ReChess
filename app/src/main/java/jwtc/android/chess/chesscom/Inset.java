package jwtc.android.chess.chesscom;

import android.view.View;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/** Adds the system bar insets to a root view so the black page fills the screen. */
final class Inset {
    static void apply(View root) {
        final int start = root.getPaddingLeft();
        final int top = root.getPaddingTop();
        final int end = root.getPaddingRight();
        final int bottom = root.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(
                root,
                (view, insets) -> {
                    Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    view.setPadding(
                            start + bars.left,
                            top + bars.top,
                            end + bars.right,
                            bottom + bars.bottom);
                    return insets;
                });
        ViewCompat.requestApplyInsets(root);
    }

    private Inset() {}
}
