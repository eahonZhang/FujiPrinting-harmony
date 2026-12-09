package com.asdc.fushi.utils;

import android.content.Context;
import android.content.SharedPreferences;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public class ShareDataLocal {
    private static ShareDataLocal cm;
    private static SharedPreferences.Editor editor;
    private static SharedPreferences sharedPreferences;

    public static ShareDataLocal getInstance(Context context) {
        if (cm == null) {
            cm = new ShareDataLocal();
            SharedPreferences sharedPreferences2 = context.getSharedPreferences("ScanContent", 0);
            sharedPreferences = sharedPreferences2;
            editor = sharedPreferences2.edit();
        }
        return cm;
    }

    private ShareDataLocal() {
    }

    public boolean getAgreedAgreement() {
        return sharedPreferences.getBoolean("agreedAgreement", false);
    }

    public void setAgreedAgreement(boolean z) {
        editor.putBoolean("agreedAgreement", z);
        editor.commit();
    }

    public boolean getDatZipCopyed() {
        return sharedPreferences.getBoolean("datZipCopyed", false);
    }

    public void setDatZipCopyed(boolean z) {
        editor.putBoolean("datZipCopyed", z);
        editor.commit();
    }

    public String getDateFormat() {
        return sharedPreferences.getString("dateformat", "dd/mm/yy");
    }

    public void setDateFormat(String str) {
        editor.putString("dateformat", str);
        editor.commit();
    }

    public int getDateTextPosition() {
        return sharedPreferences.getInt("datepositionId", R.string.bottom_left);
    }

    public void setDateTextPosition(int i) {
        editor.putInt("datepositionId", i);
        editor.commit();
    }

    public int getDateTextColor() {
        return sharedPreferences.getInt("datecolorId", R.string.White);
    }

    public void setDateTextColor(int i) {
        editor.putInt("datecolorId", i);
        editor.commit();
    }

    public void setSelectPageTipShow(boolean z) {
        editor.putBoolean("SelectPageTipShow", z);
        editor.commit();
    }

    public boolean getSelectPageTipShow() {
        return sharedPreferences.getBoolean("SelectPageTipShow", true);
    }

    public void setUserAgreed(boolean z) {
        editor.putBoolean("UserAgreed", z);
        editor.commit();
    }

    public boolean getUserAgreed() {
        return sharedPreferences.getBoolean("UserAgreed", false);
    }

    public void setUserExperience(boolean z) {
        editor.putBoolean("UserExperience", z);
        editor.commit();
    }

    public boolean getUserExperience() {
        return sharedPreferences.getBoolean("UserExperience", true);
    }

    public int getAPKVersionCode() {
        return sharedPreferences.getInt("APKVersionCode", 102);
    }

    public void setAPKVersionCode(int i) {
        editor.putInt("APKVersionCode", i);
        editor.commit();
    }

    public String getSerialNumber() {
        return sharedPreferences.getString("serialnumber", "");
    }

    public void setSerialNumber(String str) {
        editor.putString("serialnumber", str);
        editor.commit();
    }

    public void setColorBandRemine(boolean z) {
        editor.putBoolean("ColorBandRemine", z);
        editor.commit();
    }

    public boolean getColorBandRemine() {
        return sharedPreferences.getBoolean("ColorBandRemine", false);
    }

    public int getPrintedPhotosNumber() {
        return sharedPreferences.getInt("PrintedPhotosNumber", 0);
    }

    public void setPrintedPhotosNumber(int i) {
        editor.putInt("PrintedPhotosNumber", i);
        editor.commit();
    }

    public int getPrinterType() {
        return sharedPreferences.getInt("PrinterType", 0);
    }

    public void setPrinterType(int i) {
        editor.putInt("PrinterType", i);
        editor.commit();
    }

    public Long getLocationDeniedTime() {
        return Long.valueOf(sharedPreferences.getLong("location_denied_time", 0L));
    }

    public void setLocationDeniedTime(Long l) {
        editor.putLong("location_denied_time", l.longValue());
        editor.commit();
    }
}
