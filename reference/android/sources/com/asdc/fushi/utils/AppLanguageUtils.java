package com.asdc.fushi.utils;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.util.Log;
import com.asdc.fushi.R;
import java.util.Locale;

/* loaded from: classes.dex */
public class AppLanguageUtils {
    public static String Language_English = "English";
    public static String Language_SimplifiedChinese = "SimplifiedChinese";
    public static String Language_TraditionalChinese = "TraditionalChinese";
    private static final String TAG = "AppLanguageUtils";

    public static String getAppLanguage(Context context) {
        return context.getString(R.string.language);
    }

    public static boolean isAppLanguageEnglish(Context context) {
        String string = context.getString(R.string.language);
        return (Language_SimplifiedChinese.equals(string) || Language_TraditionalChinese.equals(string)) ? false : true;
    }

    public static void configAppLanguage(Context context) {
        Resources resources = context.getResources();
        Configuration configuration = resources.getConfiguration();
        Locale locale = configuration.locale;
        String language = locale.getLanguage();
        Log.d(TAG, "language:" + language + ",country:" + locale.getCountry());
        if (language.endsWith("zh")) {
            setConfigLocale(configuration, Locale.getDefault());
        } else {
            setConfigLocale(configuration, Locale.ENGLISH);
        }
        resources.updateConfiguration(configuration, resources.getDisplayMetrics());
    }

    private static void setConfigLocale(Configuration configuration, Locale locale) {
        configuration.setLocale(locale);
    }
}
