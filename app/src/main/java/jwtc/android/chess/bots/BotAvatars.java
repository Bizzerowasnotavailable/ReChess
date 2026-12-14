package jwtc.android.chess.bots;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.Drawable;
import android.util.LruCache;
import androidx.core.graphics.drawable.RoundedBitmapDrawable;
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;

/** Decodes and caches the bot avatars, from the downloaded copy or the bundled one. */
public final class BotAvatars {
    /** Profiles store avatar paths relative to this folder, in assets and in app storage. */
    private static final String ASSET_DIR = "bots/";

    private static final LruCache<String, Bitmap> CACHE = new LruCache<>(32);

    /** The square avatar, or null when the bot has none. */
    public static Bitmap get(Context context, String assetPath) {
        if (assetPath == null || assetPath.isEmpty()) {
            return null;
        }
        Bitmap cached = CACHE.get(assetPath);
        if (cached != null) {
            return cached;
        }
        File downloaded = new File(context.getFilesDir(), ASSET_DIR + assetPath);
        try (InputStream input =
                downloaded.isFile()
                        ? new FileInputStream(downloaded)
                        : context.getAssets().open(ASSET_DIR + assetPath)) {
            Bitmap decoded = BitmapFactory.decodeStream(input);
            if (decoded != null) {
                CACHE.put(assetPath, decoded);
            }
            return decoded;
        } catch (Exception error) {
            return null;
        }
    }

    /** The avatar as a circle, or null when the bot has none. */
    public static Drawable round(Context context, String assetPath) {
        Bitmap bitmap = get(context, assetPath);
        if (bitmap == null) {
            return null;
        }
        RoundedBitmapDrawable drawable =
                RoundedBitmapDrawableFactory.create(context.getResources(), bitmap);
        drawable.setCircular(true);
        return drawable;
    }

    private BotAvatars() {}
}
