package com.asdc.fushi.utils;

import android.util.Log;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/* loaded from: classes.dex */
public class DateUtil {
    private static SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyyMMddHHmmss", Locale.CHINESE);
    private static SimpleDateFormat simpleDateFormat6 = new SimpleDateFormat("yyyy年MM月dd日", Locale.CHINESE);
    private static SimpleDateFormat simpleDateFormat7 = new SimpleDateFormat("MMM d, yyyy", Locale.ENGLISH);
    private static SimpleDateFormat simpleDateFormat8 = new SimpleDateFormat("yyyy年MM月dd日 HH:mm", Locale.CHINESE);

    public static String getCurrentDate() {
        return simpleDateFormat6.format(new Date(System.currentTimeMillis()));
    }

    public static String getCurrentDateTimeString() {
        return simpleDateFormat.format(new Date(System.currentTimeMillis()));
    }

    public static String getTimeString(long j) {
        try {
            return simpleDateFormat6.format(new Date(j));
        } catch (Exception e) {
            Log.d("bing", "time=" + j + ",exception=" + e);
            return null;
        }
    }

    public static String getCurrentDateHourMinit() {
        return simpleDateFormat8.format(new Date(System.currentTimeMillis()));
    }

    public static long getLongTimeFromString(String str) {
        new Date();
        try {
            return simpleDateFormat6.parse(str).getTime();
        } catch (ParseException e) {
            e.printStackTrace();
            return 0L;
        } catch (Exception e2) {
            e2.printStackTrace();
            return 0L;
        }
    }

    public static Date getFileDate(String str) {
        try {
            return simpleDateFormat6.parse(str);
        } catch (ParseException | Exception unused) {
            return null;
        }
    }

    public static String getEnglishFileDateString(Date date) {
        return date == null ? "" : simpleDateFormat7.format(date);
    }
}
