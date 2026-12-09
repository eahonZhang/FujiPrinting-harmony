package com.asdc.fushi;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Environment;
import android.util.Log;
import androidx.multidex.MultiDex;
import com.asdc.fushi.base.ActivityStackManager;
import com.asdc.fushi.contans.PrinterMessage;
import com.asdc.fushi.ffaipii.ffaipiiUtil;
import com.asdc.fushi.print.PrintWifiManager;
import com.asdc.fushi.ui.album.LocalImageHelper;
import com.asdc.fushi.utils.AppLanguageUtils;
import com.asdc.fushi.utils.ShareDataLocal;
import com.hannto.avocado.lib.AvocadoManager;
import com.hjq.permissions.XXPermissions;
import com.hjq.permissions.permission.PermissionLists;
import com.tencent.bugly.crashreport.CrashReport;
import de.greenrobot.event.EventBus;
import java.io.File;
import java.util.Stack;

/* loaded from: classes.dex */
public class MyApplication extends Application {
    public static String filepase = "";
    private static Stack<Activity> mActivityStack;
    private static MyApplication mInstance;
    private String TAG = "MyApplication";

    @Override // android.app.Application
    public void onCreate() {
        super.onCreate();
        mInstance = this;
        AppLanguageUtils.configAppLanguage(this);
        EventBus.getDefault().register(this);
        if (XXPermissions.isGrantedPermission(this, PermissionLists.getManageExternalStoragePermission())) {
            if (ShareDataLocal.getInstance(this).getUserExperience()) {
                CrashReport.initCrashReport(getApplicationContext(), "37186d42dd", false);
            }
            ffaipiiUtil.initLicense(this);
            deleteSDCatch();
        }
        if (XXPermissions.isGrantedPermission(this, PermissionLists.getBluetoothScanPermission())) {
            AvocadoManager.getInstance().initBluetooth(this);
        }
    }

    public void deleteSDCatch() {
        File externalFilesDir;
        Context applicationContext = getApplicationContext();
        if (!Environment.getExternalStorageState().equals("mounted") || (externalFilesDir = applicationContext.getExternalFilesDir(null)) == null || externalFilesDir.getAbsolutePath() == null) {
            return;
        }
        File file = new File(externalFilesDir.getAbsolutePath() + File.separator + "temp");
        if (file.exists()) {
            deleteFile(file);
        }
    }

    private void deleteFile(File file) {
        if (file.exists()) {
            if (file.isDirectory()) {
                File[] listFiles = file.listFiles();
                if (listFiles != null) {
                    for (File file2 : listFiles) {
                        deleteFile(file2);
                    }
                    return;
                }
                return;
            }
            file.delete();
        }
    }

    /* renamed from: com.asdc.fushi.MyApplication$1, reason: invalid class name */
    /* loaded from: classes.dex */
    static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$asdc$fushi$contans$PrinterMessage$Type;

        static {
            int[] iArr = new int[PrinterMessage.Type.values().length];
            $SwitchMap$com$asdc$fushi$contans$PrinterMessage$Type = iArr;
            try {
                iArr[PrinterMessage.Type.START_LISTENER.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
        }
    }

    public void onEventMainThread(PrinterMessage printerMessage) {
        if (AnonymousClass1.$SwitchMap$com$asdc$fushi$contans$PrinterMessage$Type[printerMessage.type.ordinal()] != 1) {
            return;
        }
        Log.d(this.TAG, "has received start listener message from main acvity");
        PrintWifiManager.getInstance(getApplicationContext()).init();
    }

    public static MyApplication getInstance() {
        return mInstance;
    }

    public void exit() {
        try {
            Log.d(this.TAG, "exit");
            if (LocalImageHelper.getInstance() != null) {
                LocalImageHelper.getInstance().destory();
            }
            AvocadoManager.getInstance().destroyBluetooth();
            ActivityStackManager.getInstance().finishAllActivity();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override // android.content.ContextWrapper
    protected void attachBaseContext(Context context) {
        super.attachBaseContext(context);
        MultiDex.install(this);
    }
}
