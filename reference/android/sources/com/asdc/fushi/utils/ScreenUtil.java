package com.asdc.fushi.utils;

import android.content.Context;
import android.view.Display;
import android.view.WindowManager;

/* loaded from: classes.dex */
public class ScreenUtil {
    private static Display display;
    private static ScreenUtil instance;

    public static ScreenUtil getInstance(Context context) {
        if (instance == null) {
            instance = new ScreenUtil(context);
        }
        return instance;
    }

    public ScreenUtil(Context context) {
        display = ((WindowManager) context.getApplicationContext().getSystemService("window")).getDefaultDisplay();
    }

    public int getWindowWidth() {
        return display.getWidth();
    }

    public int getWindowHeight() {
        return display.getHeight();
    }

    public int getHalfWidth() {
        return display.getWidth() / 2;
    }

    public int getQuarterWidth() {
        return display.getWidth() / 4;
    }
}
