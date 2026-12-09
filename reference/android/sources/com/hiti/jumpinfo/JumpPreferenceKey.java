package com.hiti.jumpinfo;

import android.content.Context;
import android.content.SharedPreferences;

/* loaded from: classes.dex */
public class JumpPreferenceKey {
    public static final String MODEL_DEFAULT = "MODEL_DEFAULT";
    public static final String PREFFILE = "PRINHOME";
    public static final String PRINTER_MODEL = "PRINTER_MODEL";
    private SharedPreferences sp;

    /* loaded from: classes.dex */
    public enum PHOTO_MODE {
        MODE_OUTPHOTO,
        MODE_DEFAULT,
        MODE_CLOUDALBUM
    }

    public JumpPreferenceKey(Context context) {
        this.sp = context.getSharedPreferences(PREFFILE, 0);
    }

    public JumpPreferenceKey(Context context, String str) {
        this.sp = context.getSharedPreferences(str, 0);
    }

    public void SetPreference(String str, boolean z) {
        SharedPreferences.Editor edit = this.sp.edit();
        edit.putBoolean(str, z);
        edit.commit();
    }

    public void SetPreference(String str, String str2) {
        SharedPreferences.Editor edit = this.sp.edit();
        edit.putString(str, str2);
        edit.commit();
    }

    public void SetPreference(String str, int i) {
        SharedPreferences.Editor edit = this.sp.edit();
        edit.putInt(str, i);
        edit.commit();
    }

    public void SetPreference(String str, float f) {
        SharedPreferences.Editor edit = this.sp.edit();
        edit.putFloat(str, f);
        edit.commit();
    }

    public boolean GetStatePreference(String str) {
        return this.sp.getBoolean(str, false);
    }

    public String GetPathPreference(String str) {
        return this.sp.getString(str, "");
    }

    public String GetModelPreference() {
        return this.sp.getString(PRINTER_MODEL, "");
    }

    public int GetIntPreference(String str) {
        return this.sp.getInt(str, 0);
    }

    public void CleanPreference() {
        try {
            SharedPreferences.Editor edit = this.sp.edit();
            edit.clear();
            edit.commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
