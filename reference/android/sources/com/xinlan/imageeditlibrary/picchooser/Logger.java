package com.xinlan.imageeditlibrary.picchooser;

import android.database.Cursor;
import android.os.Environment;
import android.util.Log;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Date;

/* loaded from: classes.dex */
public class Logger {
    private static final String APP = "GalleryLib";
    private static final Date date = new Date();
    private static FileWriter fw;

    public static void log(Throwable th) {
        log(th.getMessage());
        for (StackTraceElement stackTraceElement : th.getStackTrace()) {
            log(stackTraceElement.toString());
        }
    }

    public static void log(Cursor cursor) {
        cursor.moveToFirst();
        String str = "";
        for (int i = 0; i < cursor.getColumnCount(); i++) {
            str = str + cursor.getColumnName(i) + " | ";
        }
        log(str);
        while (!cursor.isAfterLast()) {
            String str2 = "";
            for (int i2 = 0; i2 < cursor.getColumnCount(); i2++) {
                str2 = str2 + cursor.getString(i2) + " | ";
            }
            log(str2);
            cursor.moveToNext();
        }
    }

    public static void log(String str) {
        Log.d(APP, str);
        try {
            if (fw == null) {
                fw = new FileWriter(new File(Environment.getExternalStorageDirectory().toString() + "/GalleryLib.log"), true);
            }
            Date date2 = date;
            date2.setTime(System.currentTimeMillis());
            fw.write(date2.toLocaleString() + " - " + str + "\n");
            fw.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    protected void finalize() throws Throwable {
        try {
            FileWriter fileWriter = fw;
            if (fileWriter != null) {
                fileWriter.close();
            }
        } finally {
            super.finalize();
        }
    }
}
