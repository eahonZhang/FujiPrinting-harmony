package com.hjq.permissions.tools;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

/* loaded from: classes.dex */
public final class PermissionTaskHandler {
    private static final Handler HANDLER = new Handler(Looper.getMainLooper());

    public static void sendTask(Runnable runnable, long j) {
        HANDLER.postDelayed(runnable, j);
    }

    public static void sendTask(Runnable runnable, Object obj, long j) {
        if (j < 0) {
            j = 0;
        }
        HANDLER.postAtTime(runnable, obj, SystemClock.uptimeMillis() + j);
    }

    public static void cancelTask(Object obj) {
        HANDLER.removeCallbacksAndMessages(obj);
    }
}
