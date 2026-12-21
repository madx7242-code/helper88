package com.example.wallpaper;

import android.app.WallpaperManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

public final class WallpaperHelper {

    public static final class Result {
        public final boolean ok;
        public final String message;

        public Result(boolean ok, String message) {
            this.ok = ok;
            this.message = message;
        }
    }

    private WallpaperHelper() {
    }

    public static Result applyWallpaperFromPath(Context context, String path) {
        if (context == null) {
            return new Result(false, "ERROR: Context is null");
        }

        if (path == null || path.trim().isEmpty()) {
            return new Result(false, "ERROR: Empty path extra");
        }

        File file = new File(path.trim()).getCanonicalFile();
        File allowed = new File("/sdcard/Download/ffopt_wallpaper.png").getCanonicalFile();
        if (!file.equals(allowed)) {
            return new Result(false, "ERROR: Only /sdcard/Download/ffopt_wallpaper.png is allowed");
        }
        if (!file.exists()) {
            return new Result(false, "ERROR: File does not exist: " + file.getAbsolutePath());
        }
        if (!file.canRead()) {
            return new Result(false, "ERROR: File is not readable (check READ_EXTERNAL_STORAGE): " + file.getAbsolutePath());
        }

        FileInputStream fis = null;
        Bitmap bitmap = null;

        try {
            fis = new FileInputStream(file);

            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inPreferredConfig = Bitmap.Config.ARGB_8888;
            options.inScaled = false;

            bitmap = BitmapFactory.decodeStream(fis, null, options);
            if (bitmap == null) {
                return new Result(false, "ERROR: BitmapFactory decode failed (unsupported or corrupt file)");
            }

            WallpaperManager wm = WallpaperManager.getInstance(context);
            if (wm == null) {
                return new Result(false, "ERROR: WallpaperManager unavailable");
            }

            // Apply strictly to FLAG_SYSTEM with zero UI interaction.
            wm.setBitmap(bitmap, null, true, WallpaperManager.FLAG_SYSTEM);

            return new Result(
                    true,
                    "SUCCESS: applied " + bitmap.getWidth() + "x" + bitmap.getHeight() + " ARGB_8888 to FLAG_SYSTEM");
        } catch (SecurityException se) {
            return new Result(false, "ERROR: SecurityException (permission denied): " + se.getMessage());
        } catch (Exception ex) {
            return new Result(false, "ERROR: WallpaperManager exception: " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
        } finally {
            if (bitmap != null && !bitmap.isRecycled()) {
                bitmap.recycle();
            }
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException ignored) {
                }
            }
        }
    }
}
