package com.asdc.fushi.utils;

import android.content.Context;
import android.content.SharedPreferences;

/* loaded from: classes.dex */
public class I2SharedPreference {
    private static String commonModeSwitchKey = "commonModeSwitch";
    private static String dataName = "I2Data";
    private static SharedPreferences.Editor editor = null;
    private static String fastModeSwitchKey = "fastModeSwitch";
    private static String idModeSwitchKey = "idModeSwitch";
    private static String masterSwitchKey = "masterSwitch";
    private static String photographSwitchKey = "photographSwitch";
    private static String puzzleSwitchKey = "puzzleSwitchKey";
    private static SharedPreferences sharedPreferences = null;
    private static String templateModeSwitchKey = "templateModeSwitch";

    private static void init(Context context) {
        if (sharedPreferences == null || editor == null) {
            SharedPreferences sharedPreferences2 = context.getApplicationContext().getSharedPreferences(dataName, 0);
            sharedPreferences = sharedPreferences2;
            editor = sharedPreferences2.edit();
        }
    }

    public static void checkMasterSwitch(Context context) {
        boolean masterSwitch = getMasterSwitch(context);
        boolean fastModeSwitch = getFastModeSwitch(context);
        boolean commonModeSwitch = getCommonModeSwitch(context);
        boolean idModeSwitch = getIdModeSwitch(context);
        boolean templateModeSwitch = getTemplateModeSwitch(context);
        boolean puzzleSwitch = getPuzzleSwitch(context);
        if (fastModeSwitch && commonModeSwitch && idModeSwitch && templateModeSwitch && puzzleSwitch && !masterSwitch) {
            init(context);
            editor.putBoolean(masterSwitchKey, !masterSwitch);
            editor.apply();
            editor = null;
            sharedPreferences = null;
        }
        if (fastModeSwitch || commonModeSwitch || idModeSwitch || templateModeSwitch || puzzleSwitch || !masterSwitch) {
            return;
        }
        init(context);
        editor.putBoolean(masterSwitchKey, !masterSwitch);
        editor.apply();
        editor = null;
        sharedPreferences = null;
    }

    public static void setMasterSwitch(Context context, boolean z) {
        init(context);
        editor.putBoolean(masterSwitchKey, z);
        editor.putBoolean(fastModeSwitchKey, z);
        editor.putBoolean(commonModeSwitchKey, z);
        editor.putBoolean(idModeSwitchKey, z);
        editor.putBoolean(templateModeSwitchKey, z);
        editor.putBoolean(photographSwitchKey, z);
        editor.putBoolean(puzzleSwitchKey, z);
        editor.apply();
        editor = null;
        sharedPreferences = null;
    }

    public static void setFastModeSwitch(Context context, boolean z) {
        init(context);
        editor.putBoolean(fastModeSwitchKey, z);
        editor.apply();
        editor = null;
    }

    public static void setCommonModeSwitch(Context context, boolean z) {
        if (editor == null) {
            init(context);
        }
        editor.putBoolean(commonModeSwitchKey, z);
        editor.apply();
        editor = null;
    }

    public static void setIdModeSwitch(Context context, boolean z) {
        if (editor == null) {
            init(context);
        }
        editor.putBoolean(idModeSwitchKey, z);
        editor.apply();
        editor = null;
    }

    public static void setTemplateModeSwitch(Context context, boolean z) {
        if (editor == null) {
            init(context);
        }
        editor.putBoolean(templateModeSwitchKey, z);
        editor.apply();
        editor = null;
    }

    public static void setPuzzleSwitch(Context context, boolean z) {
        if (editor == null) {
            init(context);
        }
        editor.putBoolean(puzzleSwitchKey, z);
        editor.apply();
        editor = null;
    }

    public static boolean getMasterSwitch(Context context) {
        init(context);
        boolean z = sharedPreferences.getBoolean(masterSwitchKey, false);
        sharedPreferences = null;
        return z;
    }

    public static boolean getFastModeSwitch(Context context) {
        init(context);
        boolean z = sharedPreferences.getBoolean(fastModeSwitchKey, false);
        sharedPreferences = null;
        return z;
    }

    public static boolean getCommonModeSwitch(Context context) {
        init(context);
        boolean z = sharedPreferences.getBoolean(commonModeSwitchKey, false);
        sharedPreferences = null;
        return z;
    }

    public static boolean getIdModeSwitch(Context context) {
        init(context);
        boolean z = sharedPreferences.getBoolean(idModeSwitchKey, false);
        sharedPreferences = null;
        return z;
    }

    public static boolean getTemplateModeSwitch(Context context) {
        init(context);
        boolean z = sharedPreferences.getBoolean(templateModeSwitchKey, false);
        sharedPreferences = null;
        return z;
    }

    public static boolean getPuzzleSwitch(Context context) {
        init(context);
        boolean z = sharedPreferences.getBoolean(puzzleSwitchKey, false);
        sharedPreferences = null;
        return z;
    }
}
