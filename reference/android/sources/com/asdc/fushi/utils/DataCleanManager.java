package com.asdc.fushi.utils;

import android.content.Context;
import android.util.Log;
import com.asdc.fushi.contans.AppFileManager;
import java.io.File;
import java.math.BigDecimal;

/* loaded from: classes.dex */
public class DataCleanManager {
    public static String getTotalCacheSize(Context context) throws Exception {
        return getFormatSize(getFolderSize(new File(AppFileManager.getInstance().getBaseFilePath(context))) + getFolderSize(new File(AppFileManager.getInstance().getPrintFilePath(context))));
    }

    public static void clearAllCache(Context context) {
        String baseFilePath = AppFileManager.getInstance().getBaseFilePath(context);
        String printFilePath = AppFileManager.getInstance().getPrintFilePath(context);
        try {
            deleteDir(new File(baseFilePath));
            deleteDir(new File(printFilePath));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static boolean deleteDir(File file) {
        if (file != null && file.isDirectory()) {
            String[] list = file.list();
            for (int i = 0; i < list.length; i++) {
                if (!deleteDir(new File(file, list[i]))) {
                    Log.e("DataCleanManager", "delete cache file failed,path is  " + list[i]);
                }
            }
        }
        if (file.getAbsolutePath() == null) {
            return true;
        }
        File file2 = new File(file.getAbsolutePath() + System.currentTimeMillis());
        file.renameTo(file2);
        file2.delete();
        return true;
    }

    public static long getFolderSize(File file) throws Exception {
        long length;
        long j = 0;
        try {
            File[] listFiles = file.listFiles();
            if (listFiles != null && listFiles.length > 0) {
                for (int i = 0; i < listFiles.length; i++) {
                    if (listFiles[i].isDirectory()) {
                        length = getFolderSize(listFiles[i]);
                    } else {
                        length = listFiles[i].length();
                    }
                    j += length;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return j;
    }

    public static String getFormatSize(double d) {
        double d2 = d / 1024.0d;
        if (d2 < 1.0d) {
            return "0K";
        }
        double d3 = d2 / 1024.0d;
        if (d3 < 1.0d) {
            return new BigDecimal(Double.toString(d2)).setScale(2, 4).toPlainString() + "KB";
        }
        double d4 = d3 / 1024.0d;
        if (d4 < 1.0d) {
            return new BigDecimal(Double.toString(d3)).setScale(2, 4).toPlainString() + "MB";
        }
        double d5 = d4 / 1024.0d;
        if (d5 < 1.0d) {
            return new BigDecimal(Double.toString(d4)).setScale(2, 4).toPlainString() + "GB";
        }
        return new BigDecimal(d5).setScale(2, 4).toPlainString() + "TB";
    }
}
