package com.asdc.fushi.contans;

import android.content.Context;
import android.os.Environment;
import android.util.Log;
import com.asdc.fushi.utils.StringUtil;
import java.io.File;

/* loaded from: classes.dex */
public class AppFileManager {
    private static String baseFilePath = "";
    private static AppFileManager mManager = null;
    private static String outFilePath = "";
    public static String outFolderName = "Pictures";
    private static String printFilePath = "";

    public static AppFileManager getInstance() {
        if (mManager == null) {
            mManager = new AppFileManager();
        }
        return mManager;
    }

    public String getBaseFilePath(Context context) {
        if (StringUtil.isEmpty(baseFilePath)) {
            resetBaseFilePath(context);
        }
        File file = new File(baseFilePath);
        if (!file.exists()) {
            file.mkdirs();
        }
        File file2 = new File(baseFilePath + "/.nomedia");
        if (!file2.exists()) {
            try {
                file2.createNewFile();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return baseFilePath;
    }

    public String getPrintFilePath(Context context) {
        if (StringUtil.isEmpty(printFilePath)) {
            resetPrintFilePath(context);
        }
        File file = new File(printFilePath);
        if (!file.exists()) {
            file.mkdirs();
        }
        File file2 = new File(printFilePath + "/.nomedia");
        if (!file2.exists()) {
            try {
                file2.createNewFile();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return printFilePath;
    }

    public String getPrintFileCachePath(Context context) {
        if (StringUtil.isEmpty(printFilePath)) {
            resetPrintFilePath(context);
        }
        File file = new File(printFilePath + "cache/");
        if (!file.exists()) {
            file.mkdirs();
        }
        File file2 = new File(printFilePath + "/.nomedia");
        if (!file2.exists()) {
            try {
                file2.createNewFile();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return printFilePath + "cache/";
    }

    public String getOutFilePath(Context context) {
        if (StringUtil.isEmpty(outFilePath)) {
            resetOutFilePath(context);
        }
        File file = new File(outFilePath);
        if (!file.exists()) {
            file.mkdirs();
        }
        File file2 = new File(printFilePath + "/.nomedia");
        if (!file2.exists()) {
            try {
                file2.createNewFile();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return outFilePath;
    }

    public String resetBaseFilePath(Context context) {
        if (Environment.getExternalStorageState().equals("mounted")) {
            File externalFilesDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
            if (externalFilesDir != null) {
                baseFilePath = externalFilesDir.getAbsolutePath() + "/data/";
            } else {
                baseFilePath = context.getFilesDir().getPath() + "/data/";
            }
        } else {
            baseFilePath = context.getFilesDir().getPath() + "/data/";
        }
        File file = new File(baseFilePath);
        if (!file.exists() && !file.mkdirs()) {
            return null;
        }
        File file2 = new File(baseFilePath + "/.nomedia");
        if (!file2.exists()) {
            try {
                file2.createNewFile();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return baseFilePath;
    }

    private void resetPrintFilePath(Context context) {
        if (Environment.getExternalStorageState().equals("mounted")) {
            File externalFilesDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
            if (externalFilesDir != null) {
                printFilePath = externalFilesDir.getAbsolutePath() + "/temp/";
            } else {
                printFilePath = context.getFilesDir().getPath() + "/temp/";
            }
        } else {
            printFilePath = context.getFilesDir().getPath() + "/temp/";
        }
        File file = new File(printFilePath);
        if (!file.exists()) {
            file.mkdirs();
        }
        File file2 = new File(printFilePath + "cache/");
        if (!file2.exists()) {
            file2.mkdirs();
        }
        File file3 = new File(printFilePath + "/.nomedia");
        if (file3.exists()) {
            return;
        }
        try {
            file3.createNewFile();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void resetOutFilePath(Context context) {
        if (Environment.getExternalStorageState().equals("mounted")) {
            outFilePath = Environment.getExternalStorageDirectory().getAbsolutePath() + "/fujifilm/";
        } else {
            outFilePath = "/fujifilm/";
        }
        File file = new File(outFilePath);
        if (file.exists()) {
            return;
        }
        file.mkdirs();
    }

    public static String getFilePath(Context context) {
        String str;
        if (Environment.getExternalStorageState().equals("mounted")) {
            str = Environment.getExternalStorageDirectory().getAbsolutePath() + "/" + outFolderName + "/";
        } else {
            str = "/" + outFolderName + "/";
        }
        try {
            File file = new File(str);
            if (!file.exists()) {
                Log.d("asdc1", str + " mkdirs " + file.mkdirs());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return str;
    }
}
