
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

        File file;
        File allowed;

        try {
            file = new File(path.trim()).getCanonicalFile();
            allowed = new File(
                    "/sdcard/Download/ffopt_wallpaper.png"
            ).getCanonicalFile();

        } catch (IOException e) {
            return new Result(false,
                    "ERROR: Invalid file path: " + e.getMessage());
        }

        if (!file.equals(allowed)) {
            return new Result(false,
                    "ERROR: Only /sdcard/Download/ffopt_wallpaper.png is allowed");
        }

        if (!file.exists()) {
            return new Result(false,
                    "ERROR: File does not exist: " + file.getAbsolutePath());
        }

        if (!file.canRead()) {
            return new Result(false,
                    "ERROR: File is not readable");
        }

        FileInputStream fis = null;
        Bitmap bitmap = null;

        try {
            fis = new FileInputStream(file);

            BitmapFactory.Options options =
                    new BitmapFactory.Options();

            options.inPreferredConfig = Bitmap.Config.ARGB_8888;
            options.inScaled = false;

            bitmap = BitmapFactory.decodeStream(fis, null, options);

            if (bitmap == null) {
                return new Result(false,
                        "ERROR: Bitmap decode failed");
            }

            WallpaperManager wm =
                    WallpaperManager.getInstance(context);

            wm.setBitmap(
                    bitmap,
                    null,
                    true,
                    WallpaperManager.FLAG_SYSTEM
            );

            return new Result(
                    true,
                    "SUCCESS: applied " +
                    bitmap.getWidth() + "x" +
                    bitmap.getHeight() +
                    " to FLAG_SYSTEM"
            );

        } catch (SecurityException e) {
            return new Result(false,
                    "ERROR: Permission denied: " + e.getMessage());

        } catch (Exception e) {
            return new Result(false,
                    "ERROR: " + e.getClass().getSimpleName()
                    + ": " + e.getMessage());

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
