package com.example.wallpaper;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

public class WallpaperReceiver extends BroadcastReceiver {

    private static final String TAG = "WallpaperHelper";
    public static final String ACTION_SET = "com.example.wallpaper.SET";
    public static final String EXTRA_PATH = "path";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || !ACTION_SET.equals(intent.getAction())) {
            String msg = "ERROR: Unexpected or missing intent action";
            Log.e(TAG, msg);
            setOrderedResult(false, msg);
            return;
        }

        String imagePath = intent.getStringExtra(EXTRA_PATH);
        Log.i(TAG, "Received SET request for path: " + imagePath);

        WallpaperHelper.Result result = WallpaperHelper.applyWallpaperFromPath(context, imagePath);
        if (result.ok) {
            Log.i(TAG, result.message);
        } else {
            Log.e(TAG, result.message);
        }

        setOrderedResult(result.ok, result.message);
    }

    private void setOrderedResult(boolean ok, String message) {
        if (isOrderedBroadcast()) {
            setResultCode(ok ? 1 : 0);
            setResultData(message);
        }
    }
}
