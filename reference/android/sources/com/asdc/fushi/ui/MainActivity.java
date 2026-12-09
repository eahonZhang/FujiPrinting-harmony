package com.asdc.fushi.ui;

import android.app.AlertDialog;
import android.app.Dialog;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.nfc.NdefMessage;
import android.nfc.NdefRecord;
import android.nfc.NfcAdapter;
import android.nfc.NfcManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.Parcelable;
import android.text.Layout;
import android.text.SpannableStringBuilder;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.databinding.DataBindingUtil;
import androidx.viewpager2.widget.ViewPager2;
import com.asdc.fushi.MyApplication;
import com.asdc.fushi.R;
import com.asdc.fushi.base.ActivityStackManager;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.contans.FunctionConstant;
import com.asdc.fushi.contans.PrinterMessage;
import com.asdc.fushi.databinding.ActivityMainBinding;
import com.asdc.fushi.ffaipii.ffaipiiUtil;
import com.asdc.fushi.print.PrintWifiManager;
import com.asdc.fushi.print.hannto.PSPrinterManager;
import com.asdc.fushi.print.hannto.model.PsPrinterInfo;
import com.asdc.fushi.print.hannto.model.PsPrinterStatus;
import com.asdc.fushi.print.hiti.PHPrinterManager;
import com.asdc.fushi.ui.adapter.PrinterTypeViewPagerAdapter;
import com.asdc.fushi.ui.album.LocalAlbumActivity;
import com.asdc.fushi.ui.album.LocalImageHelper;
import com.asdc.fushi.ui.idcard.SavePreviewStateSingleton;
import com.asdc.fushi.ui.printer.DeviceList;
import com.asdc.fushi.ui.puzzleprint.PuzzleSelectActivity;
import com.asdc.fushi.ui.puzzleprint.SavePuzzlueStateSingleton;
import com.asdc.fushi.ui.setting.AddDateActivity;
import com.asdc.fushi.ui.setting.AutoPoweroffSetting;
import com.asdc.fushi.ui.setting.AutoPoweroffSetting2;
import com.asdc.fushi.ui.setting.CleanModeActivity;
import com.asdc.fushi.ui.setting.ColorBandRemindActivity;
import com.asdc.fushi.ui.setting.PrinterTypeActivity;
import com.asdc.fushi.ui.setting.PrinterWifiJumpActivity;
import com.asdc.fushi.ui.setting.RouteSettings2Activity;
import com.asdc.fushi.ui.setting.RouteSettingsActivity;
import com.asdc.fushi.ui.setting.WebviewActivity;
import com.asdc.fushi.ui.setting.WifiSettings2Activity;
import com.asdc.fushi.ui.setting.WifiSettingsActivity;
import com.asdc.fushi.ui.template.BitmapSingleton;
import com.asdc.fushi.utils.AppLanguageUtils;
import com.asdc.fushi.utils.DataCleanManager;
import com.asdc.fushi.utils.I2SharedPreference;
import com.asdc.fushi.utils.MyProgressUtil;
import com.asdc.fushi.utils.ShareDataLocal;
import com.asdc.fushi.utils.SpanUtils;
import com.asdc.fushi.utils.StringUtil;
import com.asdc.fushi.utils.ToastUtil;
import com.hannto.avocado.lib.SendFileListener;
import com.hannto.laser.HanntoError;
import com.hiti.nfc.ByteUtility;
import com.hiti.nfc.DataParser;
import com.hiti.nfc.Nfc;
import com.hiti.printerprotocol.printercommand.BasicCommand;
import com.hiti.printerprotocol.printercommand.ICommand;
import com.hiti.printerprotocol.printercommand.Job;
import com.hiti.utility.mdns.IMdns;
import com.hjq.permissions.OnPermissionCallback;
import com.hjq.permissions.XXPermissions;
import com.hjq.permissions.permission.PermissionLists;
import com.hjq.permissions.permission.PermissionNames;
import com.hjq.permissions.permission.base.IPermission;
import de.greenrobot.event.EventBus;
import io.netty.handler.codec.rtsp.RtspHeaders;
import java.io.File;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.TimeUnit;
import org.json.JSONObject;
import org.opencv.android.BaseLoaderCallback;
import org.opencv.android.OpenCVLoader;

/* loaded from: classes.dex */
public class MainActivity extends BaseActivity implements View.OnClickListener, ActivityCompat.OnRequestPermissionsResultCallback {
    private static final int MY_PERMISSIONS_REQUEST_BLUETOOTH = 4;
    private static final int MY_PERMISSIONS_REQUEST_BLUETOOTH_PAGE = 5;
    private static final int MY_PERMISSIONS_REQUEST_CAMERA = 1;
    private static final int MY_PERMISSIONS_REQUEST_EXTERNAL_STORAGE = 2;
    private static final int MY_PERMISSIONS_REQUEST_LOCATION = 3;
    private static final int MY_PERMISSIONS_REQUEST_MORE = 0;
    private static final long POLLING_INTERVAL = TimeUnit.SECONDS.toMillis(3);
    private static final int REQUEST_CODE_SETTING = 100;
    public static String autoPwKey = "autoPoweroff";
    public static String serialNumber = "";
    public static String ssidKey = "ssid";
    public ActivityMainBinding binding;
    private Drawable drawableBtnBlue;
    private Drawable drawableBtnGray;
    private HashMap<String, String> mConningWifi;
    private PSPrinterManager mPSPrinterManager;
    PendingIntent mPendingIntent;
    private PHPrinterManager mPhPrinterManager;
    private Handler mPollingHandler;
    private Runnable mPollingRunnable;
    private PrintCommandCallback mPrintCommandCallback;
    private PHPrinterManager.PrintInfo mPrintInfo;
    private SettingListener mSettingListener;
    private ShareDataLocal mShareDataLocal;
    private Timer mTimer;
    private TimerTask mTimerTask;
    private Handler nfcActivityHandler;
    NfcAdapter nfcAdapter;
    private AlertDialog permissionAlertDialog;
    private String printer;
    private String printpassword;
    private String printssid;
    private int scanTimerCycle;
    private Timer scanTimerOnRouter;
    private String TAG = "MainActivity";
    private String mSSID = "";
    private String mPWD = "";
    private boolean isGettingPrinterInfo = false;
    private String fwversion = "1.00";
    private boolean isUpdating = false;
    private boolean flag = false;
    private boolean isFirstOpen = false;
    private boolean isPolling = false;
    private boolean isReconnecting = false;
    private BaseLoaderCallback mLoaderCallback = new BaseLoaderCallback(this) { // from class: com.asdc.fushi.ui.MainActivity.1
        @Override // org.opencv.android.BaseLoaderCallback, org.opencv.android.LoaderCallbackInterface
        public void onManagerConnected(int i) {
            if (i != 0) {
                return;
            }
            Log.i(MainActivity.this.TAG, "OpenCV loaded successfully");
        }
    };
    private boolean isConnectFromNfc = false;
    private android.app.AlertDialog wlanDeviceAlertDialog = null;
    private int connectTimeOutNumber = 0;
    private boolean isExit = false;
    private HomeWatcherReceiver mHomeWatcherReceiver = null;
    private Handler updateHandler = null;

    private void registerReceiver() {
    }

    static /* synthetic */ int access$1408(MainActivity mainActivity) {
        int i = mainActivity.connectTimeOutNumber;
        mainActivity.connectTimeOutNumber = i + 1;
        return i;
    }

    static /* synthetic */ int access$408(MainActivity mainActivity) {
        int i = mainActivity.scanTimerCycle;
        mainActivity.scanTimerCycle = i + 1;
        return i;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        Log.d(this.TAG, "on onCreate");
        super.onCreate(bundle);
        getWindow().addFlags(128);
        getWindow().setStatusBarColor(getResources().getColor(R.color.white));
        getWindow().getDecorView().setSystemUiVisibility(8192);
        this.binding = (ActivityMainBinding) DataBindingUtil.setContentView(this, R.layout.activity_main);
        ShareDataLocal shareDataLocal = ShareDataLocal.getInstance(this);
        this.mShareDataLocal = shareDataLocal;
        shareDataLocal.setColorBandRemine(false);
        initView();
        onPrinterDisconnect();
        initWifi();
        initPrinterSDK();
        registerReceiver();
        if (this.mShareDataLocal.getPrinterType() == 0) {
            this.isFirstOpen = true;
            showPrinterTypeDialog();
        } else {
            FunctionConstant.currentPrinter = this.mShareDataLocal.getPrinterType();
            initPermissions();
        }
    }

    private void initPrinterSDK() {
        this.mPhPrinterManager = PHPrinterManager.getInstance(this);
        this.mPSPrinterManager = PSPrinterManager.getInstance();
        if (this.mShareDataLocal.getPrinterType() == 1) {
            Log.d(this.TAG, "一代机");
            this.mPrintCommandCallback = new PrintCommandCallback();
            this.mSettingListener = new SettingListener();
            this.binding.mainLayout.layoutPaperSize.setVisibility(4);
            return;
        }
        if (this.mShareDataLocal.getPrinterType() == 2) {
            Log.d(this.TAG, "二代机");
            this.mPSPrinterManager.init(this);
            this.mPSPrinterManager.discoverWlanDevice(this);
            this.binding.mainLayout.layoutPaperSize.setVisibility(4);
            return;
        }
        Log.d(this.TAG, "2pro");
        this.mPSPrinterManager.init(this);
        this.mPSPrinterManager.discoverWlanDevice(this);
        this.binding.mainLayout.layoutPaperSize.setVisibility(0);
    }

    private void initNFC() {
        NfcManager nfcManager;
        NfcAdapter defaultAdapter;
        if (!getPackageManager().hasSystemFeature("android.hardware.nfc") || (nfcManager = (NfcManager) getSystemService("nfc")) == null || (defaultAdapter = nfcManager.getDefaultAdapter()) == null || defaultAdapter.isEnabled()) {
            return;
        }
        Toast.makeText(this, getResources().getString(R.string.toast1), 0).show();
        new AlertDialog.Builder(this).setTitle(R.string.toast2).setMessage(R.string.toast3).setPositiveButton(R.string.toast4, new DialogInterface.OnClickListener() { // from class: com.asdc.fushi.ui.MainActivity.3
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.this.startActivity(new Intent("android.settings.NFC_SETTINGS"));
            }
        }).setNegativeButton(R.string.toast5, new DialogInterface.OnClickListener() { // from class: com.asdc.fushi.ui.MainActivity.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.dismiss();
            }
        }).show();
    }

    private void initWifi() {
        PrintWifiManager.getInstance(this).openWifi();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initPermissions() {
        if (System.currentTimeMillis() - this.mShareDataLocal.getLocationDeniedTime().longValue() < 172800000) {
            Log.d(this.TAG, "initPermissions: 48小时内用户已拒绝权限，跳过弹窗");
            initWifiManager();
            ffaipiiUtil.initLicense(getApplicationContext());
            onResume();
            return;
        }
        if (!XXPermissions.isGrantedPermission(this, PermissionLists.getAccessCoarseLocationPermission()) || !XXPermissions.isGrantedPermission(this, PermissionLists.getAccessFineLocationPermission()) || !XXPermissions.isGrantedPermission(this, PermissionLists.getNearbyWifiDevicesPermission())) {
            requestPermissionsDialog();
            return;
        }
        initWifiManager();
        Log.d(this.TAG, "local Image Helper reInit 1");
        ffaipiiUtil.initLicense(getApplicationContext());
        onResume();
    }

    private void requestPermissionsDialog() {
        final Dialog dialog = new Dialog(this, R.style.custom_alertDialog);
        View inflate = LayoutInflater.from(this).inflate(R.layout.activity_dialog_edit_layout, (ViewGroup) null);
        TextView textView = (TextView) inflate.findViewById(R.id.dialog_title);
        Button button = (Button) inflate.findViewById(R.id.dialog_comfirm);
        Button button2 = (Button) inflate.findViewById(R.id.dialog_cancle);
        Button button3 = (Button) inflate.findViewById(R.id.dialog_print_comfirm);
        button2.setVisibility(0);
        button2.setText(R.string.disagree);
        button.setVisibility(0);
        button.setText(R.string.agree);
        button3.setVisibility(8);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setContentView(inflate);
        textView.setText(R.string.permission_location_tip);
        if (!isFinishing() && !isDestroyed()) {
            dialog.show();
        }
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.MainActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
                MainActivity.this.requestPermissions();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.MainActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.mShareDataLocal.setLocationDeniedTime(Long.valueOf(System.currentTimeMillis()));
                dialog.dismiss();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void requestPermissions() {
        XXPermissions.with(this).permission(PermissionLists.getAccessCoarseLocationPermission()).permission(PermissionLists.getAccessFineLocationPermission()).permission(PermissionLists.getNearbyWifiDevicesPermission()).request(new OnPermissionCallback() { // from class: com.asdc.fushi.ui.MainActivity.6
            @Override // com.hjq.permissions.OnPermissionCallback
            public void onResult(List<IPermission> list, List<IPermission> list2) {
                if (!list2.isEmpty()) {
                    MainActivity.this.mShareDataLocal.setLocationDeniedTime(Long.valueOf(System.currentTimeMillis()));
                    MainActivity mainActivity = MainActivity.this;
                    mainActivity.showSettingDialog(mainActivity);
                } else {
                    MainActivity.this.initWifiManager();
                    Log.d(MainActivity.this.TAG, "local Image Helper reInit 1");
                    ffaipiiUtil.initLicense(MainActivity.this.getApplicationContext());
                    MainActivity.this.onResume();
                }
            }
        });
    }

    public void initWifiManager() {
        WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService("wifi");
        if (wifiManager != null) {
            if (ActivityCompat.checkSelfPermission(this, PermissionNames.ACCESS_FINE_LOCATION) != 0) {
                Log.d(this.TAG, "initWifiManager checkSelfPermission failure");
            } else {
                wifiManager.getConfiguredNetworks();
            }
        }
    }

    private void initView() {
        this.drawableBtnGray = getResources().getDrawable(R.drawable.main_but_bg_gray);
        this.drawableBtnBlue = getResources().getDrawable(R.drawable.main_but_bg_black);
        this.binding.mainLayout.mainTop.topSetting.setOnClickListener(this);
        this.binding.mainLayout.generalPrinting.setOnClickListener(this);
        this.binding.mainLayout.documentPrinting.setOnClickListener(this);
        this.binding.mainLayout.stencilPrinting.setOnClickListener(this);
        this.binding.mainLayout.puzzlePrinting.setOnClickListener(this);
        this.binding.mainLayout.mainHelpLayout.setOnClickListener(this);
        this.binding.drawerList.switchPrinterTypeLayout.setOnClickListener(this);
        this.binding.drawerList.switchPrinterLayout.setOnClickListener(this);
        this.binding.drawerList.wifiSettingLayout.setOnClickListener(this);
        this.binding.drawerList.routerSettingLayout.setOnClickListener(this);
        this.binding.drawerList.autoPowerOffLayout.setOnClickListener(this);
        this.binding.drawerList.mobileDeviceLayout.setOnClickListener(this);
        this.binding.drawerList.cleanModeLayout.setOnClickListener(this);
        this.binding.drawerList.addDateSettingLayout.setOnClickListener(this);
        this.binding.drawerList.i2Layout.setOnClickListener(this);
        this.binding.drawerList.clearCache.setOnClickListener(this);
        this.binding.drawerList.ribbonRemindingLayout.setOnClickListener(this);
        this.binding.drawerList.helpLayout.setOnClickListener(this);
        this.binding.drawerList.versionText.setText(StringUtil.getVersionName(this));
        this.binding.drawerList.i2Switch.setChecked(I2SharedPreference.getMasterSwitch(this));
        this.binding.drawerList.i2Switch.setOnCheckedChangeListener(new I2CheckChangeListener());
        this.binding.drawerList.userSwitch.setChecked(ShareDataLocal.getInstance(this).getUserExperience());
        this.binding.drawerList.updateLayout.setOnClickListener(this);
        this.binding.drawerList.updateLayoutRoll.setOnClickListener(this);
        this.binding.drawerList.textviewServicePrivacy.setOnClickListener(this);
        this.binding.drawerList.textviewServicePrivacyAbstract.setOnClickListener(this);
        this.binding.drawerList.textviewAppendix1.setOnClickListener(this);
        this.binding.drawerList.textviewAppendix3.setOnClickListener(this);
        this.binding.drawerList.userSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.asdc.fushi.ui.MainActivity.7
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                ShareDataLocal.getInstance(MainActivity.this).setUserExperience(z);
            }
        });
        initPolling();
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        if (i != 100) {
            return;
        }
        Log.d(this.TAG, "The user comes back from the settings page.");
    }

    public void showSettingDialog(Context context) {
        androidx.appcompat.app.AlertDialog alertDialog = this.permissionAlertDialog;
        if (alertDialog != null && alertDialog.isShowing()) {
            this.permissionAlertDialog.cancel();
        }
        androidx.appcompat.app.AlertDialog create = new AlertDialog.Builder(context).setCancelable(false).setTitle(R.string.permission_title_permission_failed).setMessage(R.string.permission_message_permission_failed).setPositiveButton(R.string.permission_setting, new DialogInterface.OnClickListener() { // from class: com.asdc.fushi.ui.MainActivity.9
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                Intent intent = new Intent("android.settings.APPLICATION_DETAILS_SETTINGS");
                intent.setData(Uri.parse("package:" + MainActivity.this.getPackageName()));
                MainActivity.this.startActivityForResult(intent, 100);
            }
        }).setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() { // from class: com.asdc.fushi.ui.MainActivity.8
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.dismiss();
            }
        }).create();
        this.permissionAlertDialog = create;
        create.show();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStart() {
        Log.d(this.TAG, "on start");
        super.onStart();
        EventBus.getDefault().register(this);
        PrintWifiManager.getInstance(getApplicationContext()).init();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStop() {
        Log.d(this.TAG, "onStop");
        EventBus.getDefault().unregister(this);
        super.onStop();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        Log.d(this.TAG, "---connection-time----on Resume");
        super.onResume();
        PrintWifiManager.getInstance(this).openWifi();
        this.binding.drawerLayout.closeDrawer(3, true);
        if (this.mShareDataLocal.getPrinterType() == 1) {
            this.binding.mainLayout.layoutPaperSize.setVisibility(4);
            Log.d(this.TAG, "一代机");
            this.binding.drawerList.cleanModeLayout.setVisibility(0);
            this.binding.drawerList.mobileDeviceLayout.setVisibility(0);
            this.binding.drawerList.helpLayout.setVisibility(0);
            if (this.mPrintCommandCallback == null) {
                this.mPrintCommandCallback = new PrintCommandCallback();
                this.mSettingListener = new SettingListener();
            }
            try {
                NfcAdapter defaultAdapter = NfcAdapter.getDefaultAdapter(getApplicationContext());
                this.nfcAdapter = defaultAdapter;
                if (defaultAdapter != null && defaultAdapter.isEnabled()) {
                    Log.e(this.TAG, "on nfcAdapter");
                    this.mPendingIntent = PendingIntent.getActivity(this, 0, new Intent(this, getClass()).addFlags(268435456), 1140850688);
                    Log.e(this.TAG, "on mPendingIntent");
                    Nfc.enableNdefExchangeMode(this.nfcAdapter, this, this.mPendingIntent);
                    Intent intent = getIntent();
                    Log.e(this.TAG, "intent.getAction = " + intent.getAction());
                    if (intent != null && intent.getAction() != null && (intent.getAction().equals("android.nfc.action.NDEF_DISCOVERED") || intent.getAction().equals("android.nfc.action.TECH_DISCOVERED") || intent.getAction().equals("android.nfc.action.TAG_DISCOVERED"))) {
                        Log.e(this.TAG, "on Nfc");
                        Nfc nfcInstance = Nfc.getNfcInstance(intent);
                        readNFC(intent);
                        if (nfcInstance != null) {
                            Log.e(this.TAG, "on null");
                        } else {
                            Log.e(this.TAG, "on showSSIDData");
                        }
                        intent.setAction("");
                    } else {
                        Log.e(this.TAG, "on !!showSSIDData");
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            Log.d(this.TAG, "二代机和二代机pro");
            if (this.mShareDataLocal.getPrinterType() == 2) {
                this.binding.mainLayout.layoutPaperSize.setVisibility(4);
            } else {
                this.binding.mainLayout.layoutPaperSize.setVisibility(0);
            }
            this.binding.drawerList.cleanModeLayout.setVisibility(8);
            this.binding.drawerList.mobileDeviceLayout.setVisibility(8);
            this.binding.drawerList.helpLayout.setVisibility(8);
            if (!this.mPSPrinterManager.isInit()) {
                this.mPSPrinterManager.init(this);
            }
        }
        if (!OpenCVLoader.initDebug()) {
            Log.d(this.TAG, "Internal OpenCV library not found. Using OpenCV Manager for initialization");
            OpenCVLoader.initAsync(OpenCVLoader.OPENCV_VERSION_3_2_0, this, this.mLoaderCallback);
        } else {
            Log.d(this.TAG, "OpenCV library found inside package. Using it!");
            this.mLoaderCallback.onManagerConnected(0);
        }
        try {
            this.binding.drawerList.cach.setText(DataCleanManager.getTotalCacheSize(this));
        } catch (Exception e2) {
            e2.printStackTrace();
        }
        Log.d(this.TAG, "PhPrinterManager.isConnecting = " + this.mPhPrinterManager.isConnecting + "&& PSPrinterManager.isConnecting = " + this.mPSPrinterManager.isConnecting);
        if (!this.mPhPrinterManager.isConnecting && !this.mPSPrinterManager.isConnecting) {
            onDisconnect();
        }
        if (this.mShareDataLocal.getPrinterType() == 1) {
            if (this.mPhPrinterManager.isConnecting && this.mPhPrinterManager.mConnType != null && IMdns.Type.Infra.equals(this.mPhPrinterManager.mConnType)) {
                Log.d(this.TAG, "on resume,execute infra");
                onPrinterConnect();
                this.mPhPrinterManager.stopCommand();
                getPrinterInfo();
            } else {
                Log.d(this.TAG, "on resume,scan printer " + System.currentTimeMillis());
                PHPrinterManager.getInstance(this).stopScan();
                PHPrinterManager.getInstance(this).scanPrinter(this, PHPrinterManager.EventType.main);
            }
            scanPrinterOnRoute();
        } else if (this.mPSPrinterManager.isConnecting) {
            onPrinterConnect();
            getPrinterInfo2();
        } else if (!this.mPSPrinterManager.isDiscovering) {
            Log.d(this.TAG, "---connection-time----on Resume  discoverWlanDevice");
            this.mPSPrinterManager.discoverWlanDevice(this);
        } else {
            Log.d(this.TAG, "---connection-time----on Resume  already discovering, skip");
        }
        ActivityStackManager.getInstance().popActivityExceptOne(this);
        if (BitmapSingleton.mBitmapSingleton != null) {
            BitmapSingleton.getInstance().release();
        }
        if (SavePreviewStateSingleton.mSavePreviewStateSingleton != null) {
            SavePreviewStateSingleton.getInstance().release();
        }
        if (SavePuzzlueStateSingleton.mSavePreviewStateSingleton != null) {
            SavePuzzlueStateSingleton.getInstance().release();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        Log.d(this.TAG, "on onPause");
        super.onPause();
        this.isPolling = false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        Log.d(this.TAG, "on onDestroy");
        this.binding.drawerLayout.closeDrawer(3);
        this.isPolling = false;
        try {
            PSPrinterManager.getInstance().disconnectWlan();
            PSPrinterManager.getInstance().stopDiscoverBeforDestory();
            HomeWatcherReceiver homeWatcherReceiver = this.mHomeWatcherReceiver;
            if (homeWatcherReceiver != null) {
                unregisterReceiver(homeWatcherReceiver);
            }
            PrintWifiManager.getInstance(getApplicationContext()).unregisterReceiver();
        } catch (Exception e) {
            e.printStackTrace();
        }
        super.onDestroy();
    }

    private void scanPrinterOnRoute() {
        if (!RouteSettingsActivity.isRouteModeUpdata || PHPrinterManager.getInstance(this).isConnecting) {
            return;
        }
        RouteSettingsActivity.isRouteModeUpdata = false;
        this.scanTimerOnRouter = new Timer();
        Log.d(this.TAG, "scanPrinterOnRoute called");
        this.scanTimerOnRouter.schedule(new TimerTask() { // from class: com.asdc.fushi.ui.MainActivity.10
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                if (PHPrinterManager.getInstance(MainActivity.this).isConnecting || MainActivity.access$408(MainActivity.this) >= 3) {
                    return;
                }
                Log.d(MainActivity.this.TAG, "scanPrinterOnRoute scan...");
                PHPrinterManager.getInstance(MainActivity.this).stopScan();
                PHPrinterManager.getInstance(MainActivity.this).scanPrinter(MainActivity.this, PHPrinterManager.EventType.main);
            }
        }, 30000L, 30000L);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes.dex */
    public class I2CheckChangeListener implements CompoundButton.OnCheckedChangeListener {
        I2CheckChangeListener() {
        }

        @Override // android.widget.CompoundButton.OnCheckedChangeListener
        public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
            I2SharedPreference.setMasterSwitch(MainActivity.this.getApplicationContext(), z);
        }
    }

    public void onEventMainThread(PrinterMessage printerMessage) {
        switch (AnonymousClass38.$SwitchMap$com$asdc$fushi$contans$PrinterMessage$Type[printerMessage.type.ordinal()]) {
            case 1:
                Log.d(this.TAG, "PRINTER_CONNECT，start " + System.currentTimeMillis());
                this.mSSID = printerMessage.message;
                if (this.mShareDataLocal.getPrinterType() == 1) {
                    this.mPhPrinterManager.stopCommand();
                    onPrinterConnect();
                    this.binding.printVersion.setText(getString(R.string.update_firmware_getinfo));
                    getPrinterInfo();
                } else {
                    this.binding.printVersion.setText(getString(R.string.update_firmware_getinfo));
                    getPrinterInfo2();
                }
                Log.d(this.TAG, "PRINTER_CONNECT，end " + System.currentTimeMillis());
                return;
            case 2:
                Log.d(this.TAG, "PRINTER_DISCONNECT，start");
                onDisconnect();
                Log.d(this.TAG, "PRINTER_DISCONNECT，end");
                return;
            case 3:
                Log.d(this.TAG, "WIFI_CONNECT，start");
                if (this.mShareDataLocal.getPrinterType() == 1) {
                    PHPrinterManager.getInstance(this).scanPrinter(this, PHPrinterManager.EventType.main);
                } else {
                    Log.d(this.TAG, "---connection-time----WIFI_CONNECT");
                    PSPrinterManager.getInstance().discoverWlanDevice(this);
                }
                Log.d(this.TAG, "WIFI_CONNECT，end");
                return;
            case 4:
                Log.d(this.TAG, "WIFI_DISCONNECT，start");
                onDisconnect();
                Log.d(this.TAG, "WIFI_DISCONNECT，end");
                return;
            case 5:
                Log.d(this.TAG, "FIND_ROUTE，start");
                if (this.mShareDataLocal.getPrinterType() == 1) {
                    Timer timer = this.scanTimerOnRouter;
                    if (timer != null) {
                        timer.cancel();
                        this.scanTimerOnRouter = null;
                    }
                    String str = printerMessage.ssid;
                    String str2 = printerMessage.pid;
                    DeviceList deviceList = DeviceList.getInstance(this);
                    deviceList.build(new DeviceList.ListCallBack() { // from class: com.asdc.fushi.ui.MainActivity.11
                        @Override // com.asdc.fushi.ui.printer.DeviceList.ListCallBack
                        public void select(int i) {
                            PHPrinterManager.getInstance(MainActivity.this).routeSelectItem(i);
                        }
                    });
                    deviceList.add(str);
                }
                Log.d(this.TAG, "FIND_ROUTE，end");
                return;
            case 6:
                onDisconnect();
                Log.d(this.TAG, "---connection-time----FIND_PRINTER_NO");
                return;
            case 7:
                android.app.AlertDialog alertDialog = this.wlanDeviceAlertDialog;
                if (alertDialog != null && alertDialog.isShowing()) {
                    this.wlanDeviceAlertDialog.dismiss();
                }
                showWlanDeviceList();
                return;
            default:
                return;
        }
    }

    private void showNoWlanDevice() {
        final Dialog dialog = new Dialog(this, R.style.custom_alertDialog);
        View inflate = LayoutInflater.from(this).inflate(R.layout.activity_dialog_device_list_layout, (ViewGroup) null);
        TextView textView = (TextView) inflate.findViewById(R.id.dialog_title);
        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) textView.getLayoutParams();
        layoutParams.height = -2;
        textView.setLayoutParams(layoutParams);
        textView.setGravity(3);
        View findViewById = inflate.findViewById(R.id.line);
        Button button = (Button) inflate.findViewById(R.id.dialog_print_comfirm);
        inflate.findViewById(R.id.dialog_cancle).setVisibility(8);
        inflate.findViewById(R.id.dialog_comfirm).setVisibility(8);
        findViewById.setVisibility(8);
        button.setText(R.string.switch_printer);
        button.setVisibility(0);
        textView.setText(R.string.printer_connection_state_off_tip);
        dialog.setContentView(inflate);
        if (!isFinishing() && !isDestroyed()) {
            dialog.show();
        }
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.MainActivity.12
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
                MainActivity.this.mPSPrinterManager.discoverWlanDevice(MainActivity.this);
            }
        });
    }

    private void showWlanDeviceList() {
        PSPrinterManager pSPrinterManager = this.mPSPrinterManager;
        if (pSPrinterManager == null || pSPrinterManager.getServiceInfoList() == null) {
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(getString(R.string.printer_list));
        ArrayAdapter arrayAdapter = new ArrayAdapter(this, android.R.layout.simple_selectable_list_item);
        final int size = this.mPSPrinterManager.getServiceInfoList().size();
        for (int i = 0; i < size; i++) {
            arrayAdapter.add(this.mPSPrinterManager.getServiceInfoList().get(i).getServiceName());
        }
        builder.setAdapter(arrayAdapter, new DialogInterface.OnClickListener() { // from class: com.asdc.fushi.ui.MainActivity.13
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i2) {
                if (size == 1) {
                    i2 = 0;
                }
                MainActivity.this.mPSPrinterManager.setNsdService(MainActivity.this.mPSPrinterManager.getServiceInfoList().get(i2));
                MainActivity.this.mPSPrinterManager.connectWlanDevice();
                dialogInterface.dismiss();
            }
        });
        this.wlanDeviceAlertDialog = builder.create();
        if (isFinishing() || isDestroyed()) {
            return;
        }
        this.wlanDeviceAlertDialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onPrinterConnect() {
        this.isReconnecting = false;
        Log.d(this.TAG, "---connection-time---- onPrinterConnect 更新页面状态");
        if (this.mShareDataLocal.getPrinterType() == 1) {
            this.mPhPrinterManager.isConnecting = true;
            this.binding.mainLayout.printerState.setText(getResources().getString(R.string.printer_connection_state_on_first));
        } else if (this.mShareDataLocal.getPrinterType() == 2) {
            this.mPSPrinterManager.isConnecting = true;
            this.binding.mainLayout.printerState.setText(getResources().getString(R.string.printer_connection_state_on_second));
        } else if (this.mShareDataLocal.getPrinterType() == 21) {
            this.mPSPrinterManager.isConnecting = true;
            this.binding.mainLayout.printerState.setText(getResources().getString(R.string.printer_connection_state_on_second_pro));
        }
        this.binding.mainLayout.printerStateTip.setText(new SpanUtils().append(getString(R.string.printer_connection_state_on_tip)).setAlign(Layout.Alignment.ALIGN_CENTER).create());
        this.binding.mainLayout.printerStateImage.setImageResource(R.mipmap.ico_connected);
    }

    private void onPrinterDisconnect() {
        this.binding.printVersion.setText(getResources().getString(R.string.printer_connection_state_off));
        if (this.mShareDataLocal.getPrinterType() == 1) {
            this.binding.mainLayout.printerState.setText(getResources().getString(R.string.printer_connection_state_off_first));
        } else if (this.mShareDataLocal.getPrinterType() == 2) {
            this.binding.mainLayout.printerState.setText(getResources().getString(R.string.printer_connection_state_off_second));
        } else if (this.mShareDataLocal.getPrinterType() == 21) {
            this.binding.mainLayout.printerState.setText(getResources().getString(R.string.printer_connection_state_off_second_pro));
            resetViewByPaperSize("");
        }
        this.binding.mainLayout.printerStateTip.setText(new SpanUtils().append(getString(R.string.printer_connection_state_off_tip)).setAlign(Layout.Alignment.ALIGN_CENTER).create());
        this.binding.mainLayout.printerStateImage.setImageResource(R.mipmap.ico_disconnected);
    }

    private void getPrinterInfo() {
        this.isGettingPrinterInfo = true;
        Log.d(this.TAG, "getPrinterInfo,meth start");
        this.mPhPrinterManager.restart();
        this.mPrintInfo = new PHPrinterManager.PrintInfo();
        this.mPhPrinterManager.setCommandListener(this.mPrintCommandCallback);
        this.mPhPrinterManager.getPrinterInfo(BasicCommand.InfoType.FirmwareVersion);
        Log.d(this.TAG, "getPrinterInfo,meth end");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getPrinterInfo2() {
        this.isGettingPrinterInfo = true;
        Log.d(this.TAG, "getPrinterInfo2, getDeviceInfo meth start");
        this.mPSPrinterManager.getDeviceInfo(new PSPrinterManager.DeviceInfoRequestListener() { // from class: com.asdc.fushi.ui.MainActivity.14
            @Override // com.asdc.fushi.print.hannto.PSPrinterManager.DeviceInfoRequestListener
            public void onResponse(boolean z, PsPrinterInfo psPrinterInfo, String str) {
                if (z && psPrinterInfo != null) {
                    MainActivity.serialNumber = psPrinterInfo.getSn_all();
                    MainActivity.this.mPSPrinterManager.setFwVersion(psPrinterInfo.getFw_ver());
                    String str2 = psPrinterInfo.getSn_all() + "\n" + psPrinterInfo.getFw_ver();
                    if (psPrinterInfo.getSku() != null && psPrinterInfo.getSku().length() > 0) {
                        str2 = psPrinterInfo.getSku() + "\n" + str2;
                    }
                    MainActivity.this.binding.printVersion.setText(str2);
                    if (psPrinterInfo.getPaper_size() == null) {
                        FunctionConstant.currentPrinter = 2;
                        MainActivity.this.mShareDataLocal.setPrinterType(2);
                        MainActivity.this.binding.mainLayout.layoutPaperSize.setVisibility(4);
                    } else {
                        FunctionConstant.currentPrinter = 2;
                        MainActivity.this.mShareDataLocal.setPrinterType(21);
                        MainActivity.this.mPSPrinterManager.setPaperSize(psPrinterInfo.getPaper_size());
                        MainActivity.this.resetViewByPaperSize(psPrinterInfo.getPaper_size());
                    }
                    MainActivity.this.startPolling();
                    MainActivity.this.onPrinterConnect();
                    if (PSPrinterManager.isNeedRollback) {
                        if (psPrinterInfo.getFw_ver().equals(PSPrinterManager.fwVersionRoll) && PSPrinterManager.fwNameRoll != null) {
                            MainActivity.this.binding.drawerList.updateImageRoll.setVisibility(0);
                            MainActivity.this.binding.drawerList.updateLayoutRoll.setVisibility(0);
                        } else {
                            MainActivity.this.binding.drawerList.updateImageRoll.setVisibility(8);
                            MainActivity.this.binding.drawerList.updateLayoutRoll.setVisibility(8);
                        }
                    }
                    ShareDataLocal.getInstance(MainActivity.this).setSerialNumber(psPrinterInfo.getSn_all());
                    MainActivity.this.isGettingPrinterInfo = false;
                    if (StringUtil.isEmpty(MainActivity.this.mSSID)) {
                        MainActivity mainActivity = MainActivity.this;
                        mainActivity.mSSID = mainActivity.getWifiName();
                    }
                    Log.d(MainActivity.this.TAG, MainActivity.this.mSSID);
                    Log.d(MainActivity.this.TAG, "getPrinterInfo2, getDeviceStatus meth start");
                    MainActivity.this.mPSPrinterManager.getDeviceStatus(new PSPrinterManager.DeviceStatusRequestListener() { // from class: com.asdc.fushi.ui.MainActivity.14.1
                        @Override // com.asdc.fushi.print.hannto.PSPrinterManager.DeviceStatusRequestListener
                        public void onResponse(boolean z2, PsPrinterStatus psPrinterStatus, String str3) {
                            if (!z2 || psPrinterStatus == null) {
                                return;
                            }
                            int battery = psPrinterStatus.getBattery();
                            if (battery == 0) {
                                ToastUtil.showToast(MainActivity.this, MainActivity.this.getString(R.string.printer_battery_ultralow));
                            } else {
                                if (battery != 1) {
                                    return;
                                }
                                ToastUtil.showToast(MainActivity.this, MainActivity.this.getString(R.string.printer_battery_low));
                            }
                        }
                    });
                    Log.d(MainActivity.this.TAG, "getPrinterInfo2, getDeviceStatus meth start");
                    if (MainActivity.this.mPSPrinterManager.isNeedUpdateFw(MainActivity.this.mShareDataLocal.getPrinterType())) {
                        MainActivity.this.binding.drawerList.ivUpdateImage.setVisibility(0);
                        if (MainActivity.this.compareTime()) {
                            MainActivity.this.updateFWLocalData();
                            MainActivity.this.startUpdateDialog();
                            return;
                        }
                        return;
                    }
                    MainActivity.this.binding.drawerList.ivUpdateImage.setVisibility(8);
                    return;
                }
                if ("获取信息超时".equals(str.trim())) {
                    MainActivity.access$1408(MainActivity.this);
                }
                if (MainActivity.this.connectTimeOutNumber >= 10) {
                    if (!MainActivity.this.isReconnecting) {
                        MainActivity.this.isReconnecting = true;
                        MainActivity.this.mPSPrinterManager.discoverWlanDevice(MainActivity.this);
                        MainActivity.this.connectTimeOutNumber = 0;
                        return;
                    } else {
                        MainActivity mainActivity2 = MainActivity.this;
                        ToastUtil.showToast(mainActivity2, mainActivity2.getString(R.string.printer_connect_error));
                        MainActivity.this.mPSPrinterManager.disconnectWlan();
                        MainActivity.this.mPSPrinterManager.connectWlanDevice();
                        MainActivity.this.connectTimeOutNumber = 0;
                        MainActivity.this.isReconnecting = false;
                        return;
                    }
                }
                new Handler().postDelayed(new Runnable() { // from class: com.asdc.fushi.ui.MainActivity.14.2
                    @Override // java.lang.Runnable
                    public void run() {
                        MainActivity.this.getPrinterInfo2();
                    }
                }, 1000L);
            }
        });
        Log.d(this.TAG, "getPrinterInfo2, getDeviceInfo meth end");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onDisconnect() {
        this.binding.printVersion.setText(getResources().getString(R.string.printer_connection_state_off));
        if (this.mShareDataLocal.getPrinterType() == 1) {
            this.binding.mainLayout.printerState.setText(getResources().getString(R.string.printer_connection_state_off_first));
        } else if (this.mShareDataLocal.getPrinterType() == 2) {
            this.binding.mainLayout.printerState.setText(getResources().getString(R.string.printer_connection_state_off_second));
        } else if (this.mShareDataLocal.getPrinterType() == 21) {
            this.binding.mainLayout.printerState.setText(getResources().getString(R.string.printer_connection_state_off_second_pro));
            resetViewByPaperSize("");
        }
        this.binding.mainLayout.printerStateTip.setText(new SpanUtils().append(getString(R.string.printer_connection_state_off_tip)).setAlign(Layout.Alignment.ALIGN_CENTER).create());
        this.binding.mainLayout.printerStateImage.setImageResource(R.mipmap.ico_disconnected);
        if (this.mShareDataLocal.getPrinterType() == 1) {
            PHPrinterManager.getInstance(this).isConnecting = false;
            PHPrinterManager.getInstance(this).stopScan();
        } else {
            PSPrinterManager.getInstance().isConnecting = false;
        }
        this.binding.drawerList.ivUpdateImage.setVisibility(8);
        this.binding.drawerList.updateImageRoll.setVisibility(8);
        if (this.isUpdating) {
            this.isUpdating = false;
            stopDeviceStatusTimerEvent();
            this.connectTimeOutNumber = 0;
            MyProgressUtil.hideProgress();
            Toast.makeText(this, R.string.update_finish2, 0).show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resetViewByPaperSize(String str) {
        if ("4x6".equals(str)) {
            this.binding.mainLayout.layoutPaperSize.setVisibility(0);
            this.binding.mainLayout.txtPaperSize3.setBackground(this.drawableBtnGray);
            this.binding.mainLayout.txtPaperSize3.setTextColor(getResources().getColor(R.color.line_color));
            this.binding.mainLayout.txtPaperSize6.setBackground(this.drawableBtnBlue);
            this.binding.mainLayout.txtPaperSize6.setTextColor(getResources().getColor(R.color.black));
            this.binding.mainLayout.puzzlePrinting.setVisibility(0);
            this.binding.mainLayout.documentPrinting.setVisibility(0);
            this.binding.mainLayout.stencilPrinting.setVisibility(0);
            return;
        }
        if ("3x3".equals(str)) {
            this.binding.mainLayout.layoutPaperSize.setVisibility(0);
            this.binding.mainLayout.txtPaperSize3.setBackground(this.drawableBtnBlue);
            this.binding.mainLayout.txtPaperSize3.setTextColor(getResources().getColor(R.color.black));
            this.binding.mainLayout.txtPaperSize6.setBackground(this.drawableBtnGray);
            this.binding.mainLayout.txtPaperSize6.setTextColor(getResources().getColor(R.color.line_color));
            this.binding.mainLayout.puzzlePrinting.setVisibility(0);
            this.binding.mainLayout.documentPrinting.setVisibility(0);
            this.binding.mainLayout.stencilPrinting.setVisibility(4);
            return;
        }
        this.binding.mainLayout.layoutPaperSize.setVisibility(0);
        this.binding.mainLayout.txtPaperSize3.setBackground(this.drawableBtnGray);
        this.binding.mainLayout.txtPaperSize3.setTextColor(getResources().getColor(R.color.line_color));
        this.binding.mainLayout.txtPaperSize6.setBackground(this.drawableBtnGray);
        this.binding.mainLayout.txtPaperSize6.setTextColor(getResources().getColor(R.color.line_color));
        this.binding.mainLayout.puzzlePrinting.setVisibility(0);
        this.binding.mainLayout.documentPrinting.setVisibility(0);
        this.binding.mainLayout.stencilPrinting.setVisibility(0);
    }

    private void initPolling() {
        this.mPollingHandler = new Handler();
        this.mPollingRunnable = new Runnable() { // from class: com.asdc.fushi.ui.MainActivity.15
            @Override // java.lang.Runnable
            public void run() {
                if (MainActivity.this.isPolling) {
                    MainActivity.this.getPrinterPaperSize();
                    MainActivity.this.mPollingHandler.postDelayed(this, MainActivity.POLLING_INTERVAL);
                }
            }
        };
    }

    public void startPolling() {
        if (this.isPolling) {
            return;
        }
        this.isPolling = true;
        this.mPollingHandler.post(this.mPollingRunnable);
        Log.d(this.TAG, "开始设备信息轮询，间隔：" + POLLING_INTERVAL + "ms");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getPrinterPaperSize() {
        this.isGettingPrinterInfo = true;
        Log.d(this.TAG, "getPrinterPaperSize, getDeviceInfo meth start");
        this.mPSPrinterManager.getDeviceInfo(new PSPrinterManager.DeviceInfoRequestListener() { // from class: com.asdc.fushi.ui.MainActivity.16
            @Override // com.asdc.fushi.print.hannto.PSPrinterManager.DeviceInfoRequestListener
            public void onResponse(boolean z, PsPrinterInfo psPrinterInfo, String str) {
                if (z && psPrinterInfo != null) {
                    if (psPrinterInfo.getPaper_size() == null) {
                        FunctionConstant.currentPrinter = 2;
                        MainActivity.this.mShareDataLocal.setPrinterType(2);
                        MainActivity.this.binding.mainLayout.layoutPaperSize.setVisibility(4);
                    } else {
                        FunctionConstant.currentPrinter = 21;
                        MainActivity.this.mShareDataLocal.setPrinterType(21);
                        MainActivity.this.mPSPrinterManager.setPaperSize(psPrinterInfo.getPaper_size());
                        MainActivity.this.resetViewByPaperSize(psPrinterInfo.getPaper_size());
                    }
                    MainActivity.this.onPrinterConnect();
                    return;
                }
                if ("获取信息超时".equals(str.trim())) {
                    MainActivity.access$1408(MainActivity.this);
                }
                if (MainActivity.this.connectTimeOutNumber >= 10) {
                    if (!MainActivity.this.isReconnecting) {
                        MainActivity.this.isReconnecting = true;
                        MainActivity.this.mPSPrinterManager.discoverWlanDevice(MainActivity.this);
                        MainActivity.this.connectTimeOutNumber = 0;
                        return;
                    } else {
                        MainActivity mainActivity = MainActivity.this;
                        ToastUtil.showToast(mainActivity, mainActivity.getString(R.string.printer_connect_error));
                        MainActivity.this.mPSPrinterManager.disconnectWlan();
                        MainActivity.this.mPSPrinterManager.connectWlanDevice();
                        MainActivity.this.connectTimeOutNumber = 0;
                        MainActivity.this.isReconnecting = false;
                        return;
                    }
                }
                MainActivity.this.getPrinterInfo2();
            }
        });
        Log.d(this.TAG, "getPrinterInfo2, getDeviceInfo meth end");
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        int id2 = view.getId();
        switch (id2) {
            case R.id.add_date_setting_layout /* 2131296322 */:
                startActivity(new Intent(this, (Class<?>) AddDateActivity.class));
                return;
            case R.id.auto_power_off_layout /* 2131296343 */:
                if (!this.mPhPrinterManager.isConnecting && !this.mPSPrinterManager.isConnecting) {
                    Toast.makeText(this, R.string.toast6, 0).show();
                    return;
                } else if (this.mShareDataLocal.getPrinterType() == 1) {
                    startActivity(new Intent(this, (Class<?>) AutoPoweroffSetting.class));
                    return;
                } else {
                    startActivity(new Intent(this, (Class<?>) AutoPoweroffSetting2.class));
                    return;
                }
            case R.id.clean_mode_layout /* 2131296389 */:
                if (!this.mPhPrinterManager.isConnecting && !this.mPSPrinterManager.isConnecting) {
                    Toast.makeText(this, R.string.toast6, 0).show();
                    return;
                } else {
                    startActivity(new Intent(this, (Class<?>) CleanModeActivity.class));
                    return;
                }
            case R.id.clear_cache /* 2131296397 */:
                cleanCacheDialog();
                return;
            case R.id.document_printing /* 2131296451 */:
                if (this.mShareDataLocal.getPrinterType() == 21 && !this.mPSPrinterManager.isConnecting) {
                    ToastUtil.showToast(this, getResources().getString(R.string.toast6));
                    return;
                }
                if (this.mShareDataLocal.getPrinterType() == 21 && this.mPSPrinterManager.isConnecting && !this.mPSPrinterManager.isPaperSizeOK()) {
                    ToastUtil.showToast(this, getResources().getString(R.string.ERROR_PRINTER_II_PAPER_NO_TRAY));
                    return;
                } else {
                    if (this.binding.drawerLayout.isDrawerOpen(3)) {
                        return;
                    }
                    SubmitMTAKVEvent("function", "name", "证件照打印");
                    Intent intent = new Intent(this, (Class<?>) LocalAlbumActivity.class);
                    intent.putExtra("classType", FunctionConstant.IdcardPrint);
                    startActivity(intent);
                    return;
                }
            case R.id.general_printing /* 2131296515 */:
                if (this.mShareDataLocal.getPrinterType() == 21 && !this.mPSPrinterManager.isConnecting) {
                    ToastUtil.showToast(this, getResources().getString(R.string.toast6));
                    return;
                }
                if (this.mShareDataLocal.getPrinterType() == 21 && this.mPSPrinterManager.isConnecting && !this.mPSPrinterManager.isPaperSizeOK()) {
                    ToastUtil.showToast(this, getResources().getString(R.string.ERROR_PRINTER_II_PAPER_NO_TRAY));
                    return;
                } else {
                    if (this.binding.drawerLayout.isDrawerOpen(3)) {
                        return;
                    }
                    SubmitMTAKVEvent("function", "name", "一般打印");
                    Intent intent2 = new Intent(this, (Class<?>) LocalAlbumActivity.class);
                    intent2.putExtra("classType", FunctionConstant.NormalPrint);
                    startActivity(intent2);
                    return;
                }
            case R.id.help_layout /* 2131296523 */:
                Intent intent3 = new Intent(this, (Class<?>) WebviewActivity.class);
                intent3.putExtra("title", getString(R.string.help));
                String appLanguage = AppLanguageUtils.getAppLanguage(getApplicationContext());
                if (AppLanguageUtils.Language_SimplifiedChinese.equals(appLanguage)) {
                    intent3.putExtra(RtspHeaders.Values.URL, "file:///android_asset/INFO_PRINGO/info_cn.html");
                } else if (AppLanguageUtils.Language_TraditionalChinese.equals(appLanguage)) {
                    intent3.putExtra(RtspHeaders.Values.URL, "file:///android_asset/INFO_PRINGO/info_tw.html");
                } else {
                    intent3.putExtra(RtspHeaders.Values.URL, "file:///android_asset/INFO_PRINGO/info_en.html");
                }
                startActivity(intent3);
                return;
            case R.id.main_help_layout /* 2131296620 */:
                this.binding.mainLayout.mainFragmentLayout.setVisibility(0);
                this.binding.mainLayout.mainHelpLayout.setVisibility(8);
                this.flag = false;
                return;
            case R.id.mobile_device_layout /* 2131296641 */:
                PackageManager packageManager = getPackageManager();
                if (packageManager.hasSystemFeature("android.hardware.nfc")) {
                    startActivity(new Intent("android.settings.NFC_SETTINGS"));
                    return;
                } else {
                    if (packageManager.hasSystemFeature("android.hardware.nfc")) {
                        return;
                    }
                    ToastUtil.showToast(this, getResources().getString(R.string.toast22));
                    return;
                }
            case R.id.puzzle_printing /* 2131296726 */:
                if (this.mShareDataLocal.getPrinterType() == 21 && !this.mPSPrinterManager.isConnecting) {
                    ToastUtil.showToast(this, getResources().getString(R.string.toast6));
                    return;
                }
                if (this.mShareDataLocal.getPrinterType() == 21 && this.mPSPrinterManager.isConnecting && !this.mPSPrinterManager.isPaperSizeOK()) {
                    ToastUtil.showToast(this, getResources().getString(R.string.ERROR_PRINTER_II_PAPER_NO_TRAY));
                    return;
                } else {
                    if (this.binding.drawerLayout.isDrawerOpen(3)) {
                        return;
                    }
                    SubmitMTAKVEvent("function", "name", "拼图打印");
                    Intent intent4 = new Intent(this, (Class<?>) PuzzleSelectActivity.class);
                    intent4.putExtra("classType", FunctionConstant.PuzzlePrint);
                    startActivity(intent4);
                    return;
                }
            case R.id.rapid_printing /* 2131296734 */:
                if (this.mShareDataLocal.getPrinterType() == 21 && !this.mPSPrinterManager.isConnecting) {
                    ToastUtil.showToast(this, getResources().getString(R.string.toast6));
                    return;
                }
                if (this.mShareDataLocal.getPrinterType() == 21 && this.mPSPrinterManager.isConnecting && !this.mPSPrinterManager.isPaperSizeOK()) {
                    ToastUtil.showToast(this, getResources().getString(R.string.ERROR_PRINTER_II_PAPER_NO_TRAY));
                    return;
                } else {
                    if (this.binding.drawerLayout.isDrawerOpen(3)) {
                        return;
                    }
                    SubmitMTAKVEvent("function", "name", "快速打印");
                    Intent intent5 = new Intent(this, (Class<?>) LocalAlbumActivity.class);
                    intent5.putExtra("classType", FunctionConstant.QuickPrint);
                    startActivity(intent5);
                    return;
                }
            case R.id.ribbon_reminding_layout /* 2131296739 */:
                if (!this.mPhPrinterManager.isConnecting && !this.mPSPrinterManager.isConnecting) {
                    Toast.makeText(this, R.string.toast6, 0).show();
                    return;
                } else {
                    startActivity(new Intent(this, (Class<?>) ColorBandRemindActivity.class));
                    return;
                }
            case R.id.router_setting_layout /* 2131296746 */:
                if (this.mShareDataLocal.getPrinterType() == 1) {
                    if (!this.mPhPrinterManager.isConnecting) {
                        Toast.makeText(this, R.string.toast6, 0).show();
                        return;
                    }
                    Intent intent6 = new Intent(this, (Class<?>) RouteSettingsActivity.class);
                    intent6.putExtra("SSID", this.mSSID);
                    intent6.putExtra("PWD", this.mPWD);
                    startActivity(intent6);
                    return;
                }
                Intent intent7 = new Intent(this, (Class<?>) RouteSettings2Activity.class);
                intent7.putExtra("SSID", this.mSSID);
                intent7.putExtra("PWD", this.mPWD);
                startActivity(intent7);
                return;
            case R.id.stencil_printing /* 2131296803 */:
                if (this.mShareDataLocal.getPrinterType() == 21 && !this.mPSPrinterManager.isConnecting) {
                    ToastUtil.showToast(this, getResources().getString(R.string.toast6));
                    return;
                }
                if (this.mShareDataLocal.getPrinterType() == 21 && this.mPSPrinterManager.isConnecting && !this.mPSPrinterManager.isPaperSizeOK()) {
                    ToastUtil.showToast(this, getResources().getString(R.string.ERROR_PRINTER_II_PAPER_NO_TRAY));
                    return;
                } else {
                    if (this.binding.drawerLayout.isDrawerOpen(3)) {
                        return;
                    }
                    SubmitMTAKVEvent("function", "name", "模板打印");
                    Intent intent8 = new Intent(this, (Class<?>) LocalAlbumActivity.class);
                    intent8.putExtra("classType", FunctionConstant.TemplatePrint);
                    startActivity(intent8);
                    return;
                }
            case R.id.switch_printer_layout /* 2131296816 */:
                startActivity(new Intent(this, (Class<?>) PrinterWifiJumpActivity.class));
                return;
            case R.id.switch_printer_type_layout /* 2131296819 */:
                startActivityForResult(new Intent(this, (Class<?>) PrinterTypeActivity.class), 0);
                return;
            case R.id.top_help /* 2131296868 */:
                if (this.flag) {
                    this.binding.mainLayout.mainFragmentLayout.setVisibility(0);
                    this.binding.mainLayout.mainHelpLayout.setVisibility(8);
                    this.flag = false;
                    return;
                } else {
                    this.flag = true;
                    this.binding.mainLayout.mainFragmentLayout.setVisibility(8);
                    this.binding.mainLayout.mainHelpLayout.setVisibility(0);
                    return;
                }
            case R.id.top_setting /* 2131296874 */:
                this.binding.drawerLayout.openDrawer(3);
                return;
            case R.id.wifi_setting_layout /* 2131296937 */:
                if (!this.mPhPrinterManager.isConnecting && !this.mPSPrinterManager.isConnecting) {
                    Toast.makeText(this, R.string.toast6, 0).show();
                    return;
                }
                if (this.mShareDataLocal.getPrinterType() == 1) {
                    Intent intent9 = new Intent(this, (Class<?>) WifiSettingsActivity.class);
                    intent9.putExtra(ssidKey, this.mSSID);
                    startActivity(intent9);
                    return;
                } else {
                    Intent intent10 = new Intent(this, (Class<?>) WifiSettings2Activity.class);
                    intent10.putExtra(ssidKey, this.mSSID);
                    startActivity(intent10);
                    return;
                }
            default:
                switch (id2) {
                    case R.id.textview_appendix1 /* 2131296851 */:
                        Intent intent11 = new Intent(this, (Class<?>) WebviewActivity.class);
                        intent11.putExtra("title", getString(R.string.appendix1));
                        intent11.putExtra(RtspHeaders.Values.URL, "file:///android_asset/INFO_PRINGO/appendix1.html");
                        startActivity(intent11);
                        return;
                    case R.id.textview_appendix3 /* 2131296852 */:
                        Intent intent12 = new Intent(this, (Class<?>) WebviewActivity.class);
                        intent12.putExtra("title", getString(R.string.appendix3));
                        intent12.putExtra(RtspHeaders.Values.URL, "file:///android_asset/INFO_PRINGO/appendix3.html");
                        startActivity(intent12);
                        return;
                    case R.id.textview_privacy /* 2131296853 */:
                        Intent intent13 = new Intent(this, (Class<?>) WebviewActivity.class);
                        intent13.putExtra("title", getString(R.string.privacy));
                        intent13.putExtra(RtspHeaders.Values.URL, "file:///android_asset/INFO_PRINGO/privacy.html");
                        startActivity(intent13);
                        return;
                    case R.id.textview_service /* 2131296854 */:
                        Intent intent14 = new Intent(this, (Class<?>) WebviewActivity.class);
                        intent14.putExtra("title", getString(R.string.service));
                        String appLanguage2 = AppLanguageUtils.getAppLanguage(getApplicationContext());
                        if (AppLanguageUtils.Language_SimplifiedChinese.equals(appLanguage2)) {
                            intent14.putExtra(RtspHeaders.Values.URL, "file:///android_asset/INFO_PRINGO/service_cn.html");
                        } else if (AppLanguageUtils.Language_TraditionalChinese.equals(appLanguage2)) {
                            intent14.putExtra(RtspHeaders.Values.URL, "file:///android_asset/INFO_PRINGO/service_tw.html");
                        } else {
                            intent14.putExtra(RtspHeaders.Values.URL, "file:///android_asset/INFO_PRINGO/service_en.html");
                        }
                        startActivity(intent14);
                        return;
                    case R.id.textview_service_privacy /* 2131296855 */:
                        Intent intent15 = new Intent(this, (Class<?>) WebviewActivity.class);
                        intent15.putExtra("title", getString(R.string.privacy));
                        intent15.putExtra(RtspHeaders.Values.URL, "file:///android_asset/INFO_PRINGO/privacy.html");
                        startActivity(intent15);
                        return;
                    case R.id.textview_service_privacy_abstract /* 2131296856 */:
                        Intent intent16 = new Intent(this, (Class<?>) WebviewActivity.class);
                        intent16.putExtra("title", getString(R.string.service_privacy_abstract));
                        intent16.putExtra(RtspHeaders.Values.URL, "file:///android_asset/INFO_PRINGO/privacy_abstract.html");
                        startActivity(intent16);
                        return;
                    default:
                        switch (id2) {
                            case R.id.update_layout /* 2131296905 */:
                                if (this.mShareDataLocal.getPrinterType() == 1) {
                                    if (!PHPrinterManager.getInstance(this).isConnecting) {
                                        Toast.makeText(this, R.string.toast78, 0).show();
                                        return;
                                    }
                                    PHPrinterManager.PrintInfo printInfo = this.mPrintInfo;
                                    if (printInfo == null || printInfo.sirmwareVersion == null) {
                                        return;
                                    }
                                    if (this.mPrintInfo.sirmwareVersion.toLowerCase().startsWith(this.fwversion)) {
                                        Log.i(this.TAG, "confirmPaperDialog");
                                        startUpdateDialog();
                                        return;
                                    } else {
                                        ToastUtil.showToast(this, getString(R.string.toast79));
                                        return;
                                    }
                                }
                                if (!PSPrinterManager.getInstance().isConnecting) {
                                    Toast.makeText(this, R.string.toast78, 0).show();
                                    return;
                                } else if (this.mPSPrinterManager.isNeedUpdateFw(this.mShareDataLocal.getPrinterType())) {
                                    this.binding.drawerList.ivUpdateImage.setVisibility(0);
                                    startUpdateDialog();
                                    return;
                                } else {
                                    ToastUtil.showToast(this, getString(R.string.toast79));
                                    return;
                                }
                            case R.id.update_layout_roll /* 2131296906 */:
                                if (this.mShareDataLocal.getPrinterType() == 2) {
                                    if (!PSPrinterManager.getInstance().isConnecting) {
                                        Toast.makeText(this, R.string.toast78, 0).show();
                                        return;
                                    } else {
                                        this.binding.drawerList.updateImageRoll.setVisibility(0);
                                        startFwRollDialog();
                                        return;
                                    }
                                }
                                return;
                            default:
                                return;
                        }
                }
        }
    }

    private void initSpannableString() {
        String string = getResources().getString(R.string.service_privacy);
        SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder();
        spannableStringBuilder.append((CharSequence) string);
        spannableStringBuilder.setSpan(new ClickableSpan() { // from class: com.asdc.fushi.ui.MainActivity.17
            @Override // android.text.style.ClickableSpan
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, (Class<?>) WebviewActivity.class);
                intent.putExtra("title", MainActivity.this.getString(R.string.service));
                String appLanguage = AppLanguageUtils.getAppLanguage(MainActivity.this.getApplicationContext());
                if (AppLanguageUtils.Language_SimplifiedChinese.equals(appLanguage)) {
                    intent.putExtra(RtspHeaders.Values.URL, "file:///android_asset/INFO_PRINGO/service_cn.html");
                } else if (AppLanguageUtils.Language_TraditionalChinese.equals(appLanguage)) {
                    intent.putExtra(RtspHeaders.Values.URL, "file:///android_asset/INFO_PRINGO/service_tw.html");
                } else {
                    intent.putExtra(RtspHeaders.Values.URL, "file:///android_asset/INFO_PRINGO/service_en.html");
                }
                MainActivity.this.startActivity(intent);
            }

            @Override // android.text.style.ClickableSpan, android.text.style.CharacterStyle
            public void updateDrawState(TextPaint textPaint) {
                super.updateDrawState(textPaint);
                textPaint.setColor(MainActivity.this.getResources().getColor(R.color.word_gray_2));
                textPaint.setUnderlineText(true);
            }
        }, 0, string.indexOf("》") + 1, 0);
        spannableStringBuilder.setSpan(new ClickableSpan() { // from class: com.asdc.fushi.ui.MainActivity.18
            @Override // android.text.style.ClickableSpan
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, (Class<?>) WebviewActivity.class);
                intent.putExtra("title", MainActivity.this.getString(R.string.privacy));
                intent.putExtra(RtspHeaders.Values.URL, "file:///android_asset/INFO_PRINGO/privacy.html");
                MainActivity.this.startActivity(intent);
            }

            @Override // android.text.style.ClickableSpan, android.text.style.CharacterStyle
            public void updateDrawState(TextPaint textPaint) {
                super.updateDrawState(textPaint);
                textPaint.setColor(MainActivity.this.getResources().getColor(R.color.word_gray_2));
                textPaint.setUnderlineText(true);
            }
        }, string.lastIndexOf("《"), string.length(), 0);
        this.binding.drawerList.textviewServicePrivacy.setMovementMethod(LinkMovementMethod.getInstance());
        this.binding.drawerList.textviewServicePrivacy.setText(spannableStringBuilder, TextView.BufferType.SPANNABLE);
    }

    private void cleanCacheDialog() {
        final Dialog dialog = new Dialog(this, R.style.custom_alertDialog);
        View inflate = LayoutInflater.from(this).inflate(R.layout.activity_dialog_edit_layout, (ViewGroup) null);
        TextView textView = (TextView) inflate.findViewById(R.id.dialog_title);
        Button button = (Button) inflate.findViewById(R.id.dialog_comfirm);
        Button button2 = (Button) inflate.findViewById(R.id.dialog_cancle);
        Button button3 = (Button) inflate.findViewById(R.id.dialog_print_comfirm);
        button2.setVisibility(0);
        button2.setText(R.string.toast5);
        button.setVisibility(0);
        button.setText(R.string.toast4);
        button3.setVisibility(8);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setContentView(inflate);
        textView.setText(R.string.toast7);
        if (!isFinishing() && !isDestroyed()) {
            dialog.show();
        }
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.MainActivity.19
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
                try {
                    DataCleanManager.clearAllCache(MainActivity.this.getApplicationContext());
                    LocalImageHelper.init(MainActivity.this.getApplicationContext());
                    MainActivity.this.binding.drawerList.cach.setText(DataCleanManager.getTotalCacheSize(MainActivity.this.getApplicationContext()));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.MainActivity.20
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
    }

    @Override // android.app.Activity, android.content.ContextWrapper, android.content.Context
    public void startActivity(Intent intent) {
        if (this.mShareDataLocal.getPrinterType() == 1) {
            this.mPhPrinterManager.stopCommand();
            this.mPhPrinterManager.stopPrintSettingCommand();
        }
        super.startActivity(intent);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int i, KeyEvent keyEvent) {
        if (keyEvent.getAction() == 0) {
            if (this.flag) {
                this.binding.mainLayout.mainFragmentLayout.setVisibility(0);
                this.binding.mainLayout.mainHelpLayout.setVisibility(8);
                this.flag = false;
            } else if (i == 4) {
                exitBy2Click();
            }
        }
        return false;
    }

    private void exitBy2Click() {
        if (!this.isExit) {
            this.isExit = true;
            Toast.makeText(this, R.string.toast32, 0).show();
            new Timer().schedule(new TimerTask() { // from class: com.asdc.fushi.ui.MainActivity.21
                @Override // java.util.TimerTask, java.lang.Runnable
                public void run() {
                    MainActivity.this.isExit = false;
                }
            }, 2000L);
        } else {
            finish();
            MyApplication.getInstance().exit();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public class PrintCommandCallback implements ICommand.IAlbum {
        @Override // com.hiti.printerprotocol.printercommand.ICommand.IBasic
        public void onCheckSdCardPlugged(Job job, String str) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onCleanDone() {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onEjectPaperJamDone() {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IList
        public void onFetchImageRatio(float f) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IAlbum
        public void onGetAlbumIdListFinished(ArrayList<Job> arrayList) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IAlbum
        public void onGetAlbumInfoFinished(Job job) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onGetOriginalImageFinished(Job job) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onGetPrinterStatusFinished(ICommand.JobStatus jobStatus, int i, String str) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IList
        public void onGetThumbnailFinished(Job job, boolean z) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IList
        public void onGetThumbnailIdListFinished(ArrayList<Job> arrayList) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onGetUnCleanNumber(int i) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onRecoveryFinished(Job job) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onSendPhotoFinished(int i, ICommand.Error error) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IBasic
        public void onShowWaitingDialog(boolean z) {
        }

        private PrintCommandCallback() {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IBasic
        public void onErrorResponse(ICommand.Error error, String str) {
            Log.i(MainActivity.this.TAG, "onErrorResponse: type" + error + ", s" + str);
            if (MainActivity.this.getString(R.string.ERROR_PRINTER_CONNECT).equals(str)) {
                PHPrinterManager.getInstance(MainActivity.this).isConnecting = false;
                PHPrinterManager.getInstance(MainActivity.this).stopCommand();
                MainActivity.this.onDisconnect();
            }
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onGetInfoResult(BasicCommand.InfoType infoType, String str) {
            Log.d(MainActivity.this.TAG, "onGetInfoResult:" + infoType);
            Log.d(MainActivity.this.TAG, "result:" + str + " " + System.currentTimeMillis());
            int i = AnonymousClass38.$SwitchMap$com$hiti$printerprotocol$printercommand$BasicCommand$InfoType[infoType.ordinal()];
            if (i == 1) {
                MainActivity.this.mPrintInfo.sirmwareVersion = str;
                MainActivity.this.mPhPrinterManager.getPrinterInfo(BasicCommand.InfoType.SerialNumber);
                return;
            }
            if (i == 2) {
                MainActivity.this.mPrintInfo.serialNumber = str;
                MainActivity.this.mPhPrinterManager.getPrinterInfo(BasicCommand.InfoType.ProductName);
                ShareDataLocal.getInstance(MainActivity.this).setSerialNumber(str);
                return;
            }
            if (i != 3) {
                return;
            }
            MainActivity.this.mPrintInfo.productName = str;
            MainActivity.this.binding.printVersion.setText(MainActivity.this.mPrintInfo.productName + "\n" + MainActivity.this.mPrintInfo.serialNumber + "\n" + MainActivity.this.mPrintInfo.sirmwareVersion);
            if (MainActivity.this.mPrintInfo.sirmwareVersion.toLowerCase().startsWith(MainActivity.this.fwversion)) {
                MainActivity.this.binding.drawerList.ivUpdateImage.setVisibility(0);
                if (MainActivity.this.compareTime()) {
                    MainActivity.this.updateFWLocalData();
                    MainActivity.this.startUpdateDialog();
                }
            } else {
                MainActivity.this.binding.drawerList.ivUpdateImage.setVisibility(8);
            }
            MainActivity.serialNumber = MainActivity.this.mPrintInfo.serialNumber;
            MainActivity.this.isGettingPrinterInfo = false;
            MainActivity.this.mPhPrinterManager.stopCommand();
            MainActivity.this.mPhPrinterManager.getPrinterSetting(MainActivity.this.mSettingListener);
        }
    }

    /* renamed from: com.asdc.fushi.ui.MainActivity$38, reason: invalid class name */
    /* loaded from: classes.dex */
    static /* synthetic */ class AnonymousClass38 {
        static final /* synthetic */ int[] $SwitchMap$com$asdc$fushi$contans$PrinterMessage$Type;
        static final /* synthetic */ int[] $SwitchMap$com$hiti$printerprotocol$printercommand$BasicCommand$InfoType;

        static {
            int[] iArr = new int[BasicCommand.InfoType.values().length];
            $SwitchMap$com$hiti$printerprotocol$printercommand$BasicCommand$InfoType = iArr;
            try {
                iArr[BasicCommand.InfoType.FirmwareVersion.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$printercommand$BasicCommand$InfoType[BasicCommand.InfoType.SerialNumber.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$printercommand$BasicCommand$InfoType[BasicCommand.InfoType.ProductName.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            int[] iArr2 = new int[PrinterMessage.Type.values().length];
            $SwitchMap$com$asdc$fushi$contans$PrinterMessage$Type = iArr2;
            try {
                iArr2[PrinterMessage.Type.PRINTER_CONNECT.ordinal()] = 1;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$asdc$fushi$contans$PrinterMessage$Type[PrinterMessage.Type.PRINTER_DISCONNECT.ordinal()] = 2;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$com$asdc$fushi$contans$PrinterMessage$Type[PrinterMessage.Type.WIFI_CONNECT.ordinal()] = 3;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$com$asdc$fushi$contans$PrinterMessage$Type[PrinterMessage.Type.WIFI_DISCONNECT.ordinal()] = 4;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$com$asdc$fushi$contans$PrinterMessage$Type[PrinterMessage.Type.FIND_ROUTE.ordinal()] = 5;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                $SwitchMap$com$asdc$fushi$contans$PrinterMessage$Type[PrinterMessage.Type.FIND_PRINTER_NO.ordinal()] = 6;
            } catch (NoSuchFieldError unused9) {
            }
            try {
                $SwitchMap$com$asdc$fushi$contans$PrinterMessage$Type[PrinterMessage.Type.FIND_PRINTER_MORE.ordinal()] = 7;
            } catch (NoSuchFieldError unused10) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes.dex */
    public class SettingListener implements ICommand.ISetting {
        @Override // com.hiti.printerprotocol.printercommand.ICommand.IBasic
        public void onCheckSdCardPlugged(Job job, String str) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IBasic
        public void onShowWaitingDialog(boolean z) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.ISetting
        public void setAutoPowerOffDone() {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.ISetting
        public void setSecurityInfoDone(String str, String str2) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.ISetting
        public void setWifiModeDone(String str, String str2) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.ISetting
        public void showUpdateFirmwareProgress(int i) {
        }

        SettingListener() {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.ISetting
        public void getSettingInfo(String str, String str2, int i) {
            Log.d(MainActivity.this.TAG, "getSettingInfo: ssid is " + str + ", password is " + str2 + ", autoPowerOffTimer is " + i);
            MainActivity.this.mPhPrinterManager.autoPowerOffTimer = i;
            MainActivity.this.mSSID = str;
            MainActivity.this.mPWD = str2;
            MainActivity.this.mPhPrinterManager.stopPrintSettingCommand();
            if (PHPrinterManager.getInstance(MainActivity.this).mConnType == IMdns.Type.AP) {
                PrintWifiManager.getInstance(MainActivity.this).savePrinter(str, str2);
            }
            Log.d(MainActivity.this.TAG, "Printer connect end " + System.currentTimeMillis());
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.ISetting
        public void updateFirmwareSentDone() {
            MainActivity.this.binding.drawerList.ivUpdateImage.setVisibility(8);
            Toast.makeText(MainActivity.this, R.string.update_finish, 0).show();
            MyProgressUtil.hideProgress();
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IBasic
        public void onErrorResponse(ICommand.Error error, String str) {
            Log.e(MainActivity.this.TAG, "onErrorResponse : " + str);
            MyProgressUtil.hideProgress();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onNewIntent(Intent intent) {
        Log.d(this.TAG, "on onNewIntent");
        super.onNewIntent(intent);
        PrintWifiManager.getInstance(this).openWifi();
        Nfc nfcInstance = Nfc.getNfcInstance(intent);
        if (nfcInstance != null) {
            showSSIDData(nfcInstance);
        }
    }

    private void showSSIDData(Nfc nfc) {
        Handler handler = new Handler() { // from class: com.asdc.fushi.ui.MainActivity.22
            @Override // android.os.Handler
            public void handleMessage(Message message) {
                MainActivity.this.conncetPrinterAfterNFCOpened(message.getData());
            }
        };
        this.nfcActivityHandler = handler;
        nfc.readNFC(handler);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void conncetPrinterAfterNFCOpened(Bundle bundle) {
        String substring;
        String str;
        try {
            NdefMessage ndefMessage = (NdefMessage) bundle.getParcelable(Nfc.NFC_DATA);
            Log.v("MainActivity", "done1");
            if (ndefMessage == null) {
                Log.v("MainActivity", "done1");
                return;
            }
            String ssid = DataParser.getSSID(ndefMessage);
            Log.v("MainActivity", "done2");
            if (ssid == null) {
                substring = "null";
                str = substring;
            } else {
                byte[] bArr = new byte[1];
                System.arraycopy(ssid.getBytes(), 0, bArr, 0, 1);
                int byte2Int = ByteUtility.byte2Int(bArr);
                substring = ssid.substring(1);
                Log.v("MainActivity", "done3");
                if (byte2Int < substring.length()) {
                    Log.v("MainActivity", "done4");
                    str = substring.substring(byte2Int);
                    substring = substring.substring(0, byte2Int);
                } else {
                    Log.v("MainActivity", "done5");
                    str = "";
                }
            }
            this.printssid = substring;
            this.printpassword = str;
            Toast.makeText(this, getResources().getString(R.string.toast66) + this.printssid, 1).show();
            Log.v("MainActivity", "done6 " + this.printssid + "," + this.printpassword);
            String printer = DataParser.getPrinter(ndefMessage);
            this.printer = printer;
            if (printer == null) {
                this.printer = "null";
            }
            Log.v("MainActivity", "done7");
            PrintWifiManager printWifiManager = PrintWifiManager.getInstance(getApplicationContext());
            printWifiManager.getActiveWifiDevice();
            if (printWifiManager.getConnectWifi().getSSID().equals("\"" + this.printssid + "\"")) {
                return;
            }
            this.isConnectFromNfc = true;
            Toast.makeText(this, getResources().getString(R.string.toast66) + this.printssid, 1).show();
            if (printWifiManager.connectPrinterWifi(this.printssid, this.printpassword) != 0) {
                Log.d(this.TAG, "connectPrinterWifi end");
                Toast.makeText(this, R.string.toast25, 0).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void readNFC(Intent intent) {
        String str;
        try {
            try {
                Parcelable[] parcelableArrayExtra = intent.getParcelableArrayExtra("android.nfc.extra.NDEF_MESSAGES");
                NdefRecord ndefRecord = ((NdefMessage) parcelableArrayExtra[0]).getRecords()[0];
                if (ndefRecord != null) {
                    String str2 = new String(ndefRecord.getPayload(), "UTF-8");
                    Log.e(this.TAG, str2);
                    try {
                        Log.e(this.TAG, new String(((NdefMessage) parcelableArrayExtra[1]).getRecords()[1].getPayload(), "UTF-8"));
                    } catch (Exception unused) {
                        Log.e(this.TAG, "-------");
                    }
                    Log.v(this.TAG, "done2");
                    byte[] bArr = new byte[1];
                    System.arraycopy(str2.getBytes(), 0, bArr, 0, 1);
                    int byte2Int = ByteUtility.byte2Int(bArr);
                    String substring = str2.substring(1);
                    Log.e(this.TAG, "done3");
                    if (byte2Int < substring.length()) {
                        Log.e(this.TAG, "done4");
                        str = substring.substring(byte2Int);
                        substring = substring.substring(0, byte2Int);
                    } else {
                        Log.e(this.TAG, "done5");
                        str = "null";
                    }
                    this.printssid = substring;
                    this.printpassword = str;
                    Log.e(this.TAG, "readNFC done6 " + this.printssid + "," + this.printpassword);
                    this.printer = str2;
                    PrintWifiManager printWifiManager = PrintWifiManager.getInstance(getApplicationContext());
                    printWifiManager.getActiveWifiDevice();
                    Log.e(this.TAG, "done8 " + this.printssid);
                    if (printWifiManager.getConnectWifi().getSSID().equals("\"" + this.printssid + "\"")) {
                        Log.e(this.TAG, "done9");
                        return;
                    }
                    Toast.makeText(this, getResources().getString(R.string.toast66) + this.printssid, 1).show();
                    Log.e(this.TAG, "done10");
                    this.isConnectFromNfc = true;
                    int connectPrinterWifi = printWifiManager.connectPrinterWifi(this.printssid, this.printpassword);
                    if (4 == connectPrinterWifi) {
                        Log.e(this.TAG, "connectPrinterWifi end CONN_RETURN_REPEAT");
                        Toast.makeText(this, R.string.toast242, 0).show();
                    } else if (connectPrinterWifi != 0) {
                        Log.e(this.TAG, "connectPrinterWifi end resultCode");
                        Toast.makeText(this, R.string.toast25, 0).show();
                    } else {
                        Log.e(this.TAG, "done11");
                    }
                }
            } catch (UnsupportedEncodingException e) {
                Log.e(this.TAG, "UnsupportedEncodingException");
                e.printStackTrace();
                Toast.makeText(this, R.string.toast25, 0).show();
            }
        } catch (Exception e2) {
            e2.printStackTrace();
            Toast.makeText(this, R.string.toast25, 0).show();
        }
    }

    /* loaded from: classes.dex */
    class HomeWatcherReceiver extends BroadcastReceiver {
        private static final String SYSTEM_DIALOG_REASON_HOME_KEY = "homekey";
        private static final String SYSTEM_DIALOG_REASON_KEY = "reason";
        private static final String SYSTEM_DIALOG_REASON_RECENT_APPS = "recentapps";

        HomeWatcherReceiver() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            Log.i(MainActivity.this.TAG, "intentAction =" + action);
            if (TextUtils.equals(action, "android.intent.action.CLOSE_SYSTEM_DIALOGS")) {
                String stringExtra = intent.getStringExtra(SYSTEM_DIALOG_REASON_KEY);
                Log.i(MainActivity.this.TAG, "reason =" + stringExtra);
                if (TextUtils.equals(SYSTEM_DIALOG_REASON_HOME_KEY, stringExtra)) {
                    Log.i(MainActivity.this.TAG, " 短按home键 app exit ");
                    if (PSPrinterManager.getInstance().isConnecting) {
                        PSPrinterManager.getInstance().disconnectWlan();
                    }
                    MainActivity.this.finish();
                    MyApplication.getInstance().exit();
                }
                if (TextUtils.equals(SYSTEM_DIALOG_REASON_RECENT_APPS, stringExtra)) {
                    Log.i(MainActivity.this.TAG, "长按home键 app exit ");
                    MainActivity.this.finish();
                    MyApplication.getInstance().exit();
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateFirmware() {
        this.mPhPrinterManager.setCommandListener(new SettingListener());
        this.mPhPrinterManager.getFirmwareInAppVersion(this).substring(0, 4);
        this.mPhPrinterManager.updateFirmware(this.mPrintInfo.sirmwareVersion.replace(".", "").substring(0, 4));
        runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.MainActivity.23
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.isUpdating = true;
                MainActivity mainActivity = MainActivity.this;
                MyProgressUtil.showProgress(mainActivity, mainActivity.getString(R.string.updating));
            }
        });
    }

    private void confirmPaperDialog() {
        final Dialog dialog = new Dialog(this, R.style.custom_alertDialog);
        View inflate = LayoutInflater.from(this).inflate(R.layout.activity_dialog_edit_layout, (ViewGroup) null);
        TextView textView = (TextView) inflate.findViewById(R.id.dialog_title);
        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) textView.getLayoutParams();
        layoutParams.height = -2;
        textView.setLayoutParams(layoutParams);
        textView.setGravity(3);
        Button button = (Button) inflate.findViewById(R.id.dialog_comfirm);
        button.setText(R.string.toast4);
        Button button2 = (Button) inflate.findViewById(R.id.dialog_cancle);
        button2.setText(R.string.toast5);
        inflate.findViewById(R.id.line).setVisibility(0);
        textView.setText(R.string.cofirm_paper_verson);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setContentView(inflate);
        if (!isFinishing() && !isDestroyed()) {
            dialog.show();
        }
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.MainActivity.24
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.MainActivity.24.1
                    @Override // java.lang.Runnable
                    public void run() {
                        MainActivity.this.startUpdateDialog();
                        dialog.dismiss();
                    }
                });
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.MainActivity.25
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.MainActivity.25.1
                    @Override // java.lang.Runnable
                    public void run() {
                        Toast.makeText(MainActivity.this, R.string.toast77, 0).show();
                    }
                });
                dialog.dismiss();
            }
        });
    }

    private void startFwRollDialog() {
        final Dialog dialog = new Dialog(this, R.style.custom_alertDialog);
        View inflate = LayoutInflater.from(this).inflate(R.layout.activity_dialog_edit_layout, (ViewGroup) null);
        TextView textView = (TextView) inflate.findViewById(R.id.dialog_title);
        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) textView.getLayoutParams();
        layoutParams.height = -2;
        textView.setLayoutParams(layoutParams);
        textView.setGravity(3);
        Button button = (Button) inflate.findViewById(R.id.dialog_comfirm);
        Button button2 = (Button) inflate.findViewById(R.id.dialog_cancle);
        button.setText(R.string.toast4);
        button2.setText(R.string.toast5);
        inflate.findViewById(R.id.line).setVisibility(0);
        textView.setText(R.string.update_warn_text_roll);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setContentView(inflate);
        if (!isFinishing() && !isDestroyed()) {
            dialog.show();
        }
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.MainActivity.26
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.MainActivity.26.1
                    @Override // java.lang.Runnable
                    public void run() {
                        MainActivity.this.updateFirmwareRoll();
                    }
                });
                dialog.dismiss();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.MainActivity.27
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateFirmwareRoll() {
        this.isUpdating = true;
        MyProgressUtil.showProgress(this, getString(R.string.update_firmware_progress_roll));
        Handler handler = new Handler() { // from class: com.asdc.fushi.ui.MainActivity.28
            @Override // android.os.Handler
            public void handleMessage(Message message) {
                PSPrinterManager.fileCopy(MainActivity.this, PSPrinterManager.fwNameRoll);
                String fwFilePath = MainActivity.this.mPSPrinterManager.getFwFilePath(MainActivity.this, PSPrinterManager.fwNameRoll);
                if (new File(fwFilePath).exists()) {
                    MainActivity.this.mPSPrinterManager.updateFw(fwFilePath, new SendFileListener() { // from class: com.asdc.fushi.ui.MainActivity.28.1
                        @Override // com.hannto.avocado.lib.SendFileListener
                        public void onCreated(boolean z, JSONObject jSONObject, HanntoError hanntoError) {
                            Log.d(MainActivity.this.TAG, "sendFileListener onCreated = " + jSONObject);
                            if (jSONObject == null) {
                                MyProgressUtil.hideProgress();
                                Toast.makeText(MainActivity.this, R.string.ERROR_PRINTER_FIRMWARE_ROLL, 0).show();
                            }
                            if (z) {
                                if (jSONObject.has("error")) {
                                    MyProgressUtil.hideProgress();
                                    Toast.makeText(MainActivity.this, R.string.ERROR_PRINTER_FIRMWARE_ROLL, 0).show();
                                    return;
                                }
                                return;
                            }
                            MyProgressUtil.hideProgress();
                            Toast.makeText(MainActivity.this, R.string.ERROR_PRINTER_FIRMWARE_ROLL, 0).show();
                        }

                        @Override // com.hannto.avocado.lib.SendFileListener
                        public void onProgressChange(boolean z, int i, HanntoError hanntoError) {
                            Log.d(MainActivity.this.TAG, "文件传输中isSuccess = " + z + " progress = " + i);
                        }

                        @Override // com.hannto.avocado.lib.SendFileListener
                        public void onFinished(boolean z, HanntoError hanntoError) {
                            Log.d(MainActivity.this.TAG, "文件传输结束 isSuccess = " + z);
                            MainActivity.this.startDeviceStatusTimerEvent();
                        }
                    });
                } else {
                    MyProgressUtil.hideProgress();
                    Toast.makeText(MainActivity.this, R.string.ERROR_PRINTER_FIRMWARE_ROLL, 0).show();
                }
            }
        };
        this.updateHandler = handler;
        handler.sendEmptyMessage(0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startUpdateDialog() {
        final Dialog dialog = new Dialog(this, R.style.custom_alertDialog);
        View inflate = LayoutInflater.from(this).inflate(R.layout.activity_dialog_edit_layout, (ViewGroup) null);
        TextView textView = (TextView) inflate.findViewById(R.id.dialog_title);
        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) textView.getLayoutParams();
        layoutParams.height = -2;
        textView.setLayoutParams(layoutParams);
        textView.setGravity(3);
        Button button = (Button) inflate.findViewById(R.id.dialog_comfirm);
        Button button2 = (Button) inflate.findViewById(R.id.dialog_cancle);
        button.setText(R.string.toast4);
        button2.setText(R.string.toast5);
        inflate.findViewById(R.id.line).setVisibility(0);
        textView.setText(R.string.update_warn_text);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setContentView(inflate);
        if (!isFinishing() && !isDestroyed()) {
            dialog.show();
        }
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.MainActivity.29
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.MainActivity.29.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (MainActivity.this.mShareDataLocal.getPrinterType() == 1) {
                            String str = MainActivity.this.mPrintInfo.sirmwareVersion;
                            if (str != null) {
                                if (str.toLowerCase().startsWith(MainActivity.this.fwversion)) {
                                    MainActivity.this.updateFirmware();
                                    return;
                                } else {
                                    Toast.makeText(MainActivity.this, R.string.toast79, 0).show();
                                    return;
                                }
                            }
                            return;
                        }
                        if (MainActivity.this.mShareDataLocal.getPrinterType() == 2) {
                            MainActivity.this.updateFirmware2();
                        } else {
                            MainActivity.this.updateFirmware3();
                        }
                    }
                });
                dialog.dismiss();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.MainActivity.30
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateFWLocalData() {
        SharedPreferences.Editor edit = getSharedPreferences("updateFW", 0).edit();
        edit.putLong("day", System.currentTimeMillis());
        edit.apply();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean compareTime() {
        Long valueOf = Long.valueOf(getSharedPreferences("updateFW", 0).getLong("day", 0L));
        return valueOf.longValue() == 0 || Long.valueOf((System.currentTimeMillis() - valueOf.longValue()) / 86400000).longValue() >= 7;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateFirmware2() {
        this.isUpdating = true;
        MyProgressUtil.showProgress(this, getString(R.string.update_firmware_progress2));
        Handler handler = new Handler() { // from class: com.asdc.fushi.ui.MainActivity.31
            @Override // android.os.Handler
            public void handleMessage(Message message) {
                PSPrinterManager.fileCopy(MainActivity.this, PSPrinterManager.fwName);
                String fwFilePath = MainActivity.this.mPSPrinterManager.getFwFilePath(MainActivity.this, PSPrinterManager.fwName);
                if (new File(fwFilePath).exists()) {
                    MainActivity.this.mPSPrinterManager.updateFw(fwFilePath, new SendFileListener() { // from class: com.asdc.fushi.ui.MainActivity.31.1
                        @Override // com.hannto.avocado.lib.SendFileListener
                        public void onCreated(boolean z, JSONObject jSONObject, HanntoError hanntoError) {
                            Log.d(MainActivity.this.TAG, "sendFileListener onCreated = " + jSONObject);
                            if (jSONObject == null) {
                                MyProgressUtil.hideProgress();
                                Toast.makeText(MainActivity.this, R.string.ERROR_PRINTER_FIRMWARE_UPDATE, 0).show();
                            }
                            if (z) {
                                if (jSONObject.has("error")) {
                                    MyProgressUtil.hideProgress();
                                    Toast.makeText(MainActivity.this, R.string.ERROR_PRINTER_FIRMWARE_UPDATE, 0).show();
                                    return;
                                }
                                return;
                            }
                            MyProgressUtil.hideProgress();
                            Toast.makeText(MainActivity.this, R.string.ERROR_PRINTER_FIRMWARE_UPDATE, 0).show();
                        }

                        @Override // com.hannto.avocado.lib.SendFileListener
                        public void onProgressChange(boolean z, int i, HanntoError hanntoError) {
                            Log.d(MainActivity.this.TAG, "文件传输中isSuccess = " + z + " progress = " + i);
                        }

                        @Override // com.hannto.avocado.lib.SendFileListener
                        public void onFinished(boolean z, HanntoError hanntoError) {
                            Log.d(MainActivity.this.TAG, "文件传输结束 isSuccess = " + z);
                            MainActivity.this.startDeviceStatusTimerEvent();
                        }
                    });
                } else {
                    MyProgressUtil.hideProgress();
                    Toast.makeText(MainActivity.this, R.string.ERROR_PRINTER_FIRMWARE_UPDATE, 0).show();
                }
            }
        };
        this.updateHandler = handler;
        handler.sendEmptyMessage(0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateFirmware3() {
        this.isUpdating = true;
        if (StringUtil.isEmpty(PSPrinterManager.fwNamePro)) {
            Toast.makeText(this, R.string.BURN_FIRMWARE_SAME_VERSION, 0).show();
            return;
        }
        MyProgressUtil.showProgress(this, getString(R.string.update_firmware_progress2));
        Handler handler = new Handler() { // from class: com.asdc.fushi.ui.MainActivity.32
            @Override // android.os.Handler
            public void handleMessage(Message message) {
                PSPrinterManager.fileCopy(MainActivity.this, PSPrinterManager.fwNamePro);
                String fwFilePath = MainActivity.this.mPSPrinterManager.getFwFilePath(MainActivity.this, PSPrinterManager.fwNamePro);
                if (new File(fwFilePath).exists()) {
                    MainActivity.this.mPSPrinterManager.updateFw(fwFilePath, new SendFileListener() { // from class: com.asdc.fushi.ui.MainActivity.32.1
                        @Override // com.hannto.avocado.lib.SendFileListener
                        public void onCreated(boolean z, JSONObject jSONObject, HanntoError hanntoError) {
                            Log.d(MainActivity.this.TAG, "sendFileListener onCreated = " + jSONObject);
                            if (jSONObject == null) {
                                MyProgressUtil.hideProgress();
                                Toast.makeText(MainActivity.this, R.string.ERROR_PRINTER_FIRMWARE_UPDATE, 0).show();
                            }
                            if (z) {
                                if (jSONObject.has("error")) {
                                    MyProgressUtil.hideProgress();
                                    Toast.makeText(MainActivity.this, R.string.ERROR_PRINTER_FIRMWARE_UPDATE, 0).show();
                                    return;
                                }
                                return;
                            }
                            MyProgressUtil.hideProgress();
                            Toast.makeText(MainActivity.this, R.string.ERROR_PRINTER_FIRMWARE_UPDATE, 0).show();
                        }

                        @Override // com.hannto.avocado.lib.SendFileListener
                        public void onProgressChange(boolean z, int i, HanntoError hanntoError) {
                            Log.d(MainActivity.this.TAG, "文件传输中isSuccess = " + z + " progress = " + i);
                        }

                        @Override // com.hannto.avocado.lib.SendFileListener
                        public void onFinished(boolean z, HanntoError hanntoError) {
                            Log.d(MainActivity.this.TAG, "文件传输结束 isSuccess = " + z);
                            MainActivity.this.startDeviceStatusTimerEvent();
                        }
                    });
                } else {
                    MyProgressUtil.hideProgress();
                    Toast.makeText(MainActivity.this, R.string.ERROR_PRINTER_FIRMWARE_UPDATE, 0).show();
                }
            }
        };
        this.updateHandler = handler;
        handler.sendEmptyMessage(0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startDeviceStatusTimerEvent() {
        if (this.mTimer == null || this.mTimerTask == null) {
            this.mTimer = new Timer();
            TimerTask timerTask = new TimerTask() { // from class: com.asdc.fushi.ui.MainActivity.33
                @Override // java.util.TimerTask, java.lang.Runnable
                public void run() {
                    Log.d(MainActivity.this.TAG, "mTimerTask run");
                    MainActivity.this.getPrinterStatus();
                }
            };
            this.mTimerTask = timerTask;
            this.mTimer.schedule(timerTask, 20L, 3000L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopDeviceStatusTimerEvent() {
        Log.d(this.TAG, "stopDeviceStatusTimerEvent");
        Timer timer = this.mTimer;
        if (timer != null) {
            timer.cancel();
        }
        TimerTask timerTask = this.mTimerTask;
        if (timerTask != null) {
            timerTask.cancel();
        }
        this.mTimer = null;
        this.mTimerTask = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getPrinterStatus() {
        this.mPSPrinterManager.getDeviceStatus(new PSPrinterManager.DeviceStatusRequestListener() { // from class: com.asdc.fushi.ui.MainActivity.34
            @Override // com.asdc.fushi.print.hannto.PSPrinterManager.DeviceStatusRequestListener
            public void onResponse(boolean z, PsPrinterStatus psPrinterStatus, String str) {
                if (z) {
                    MainActivity.this.connectTimeOutNumber = 0;
                    return;
                }
                if ("获取信息超时".equals(str.trim())) {
                    MainActivity.access$1408(MainActivity.this);
                }
                if (MainActivity.this.connectTimeOutNumber >= 10) {
                    if (!MainActivity.this.isReconnecting) {
                        MainActivity.this.isReconnecting = true;
                        MainActivity.this.mPSPrinterManager.discoverWlanDevice(MainActivity.this);
                        MainActivity.this.connectTimeOutNumber = 0;
                    } else {
                        MainActivity.this.mPSPrinterManager.isConnecting = false;
                        MainActivity.this.onDisconnect();
                        MainActivity.this.stopDeviceStatusTimerEvent();
                        MainActivity.this.connectTimeOutNumber = 0;
                        MainActivity.this.isReconnecting = false;
                    }
                }
            }
        });
    }

    private void showPrinterTypeDialog() {
        final Dialog dialog = new Dialog(this, R.style.main_custom_alertDialog);
        dialog.setCanceledOnTouchOutside(false);
        View inflate = LayoutInflater.from(this).inflate(R.layout.dialog_printertype_choose, (ViewGroup) null);
        final Drawable drawable = getResources().getDrawable(R.drawable.color_000000);
        drawable.setBounds(0, 0, drawable.getMinimumWidth(), drawable.getMinimumHeight());
        final Drawable drawable2 = getResources().getDrawable(R.drawable.color_9fa0a0);
        drawable2.setBounds(0, 0, drawable2.getMinimumWidth(), drawable2.getMinimumHeight());
        View inflate2 = getLayoutInflater().inflate(R.layout.dialog_printertype_choose_view1, (ViewGroup) null);
        View inflate3 = getLayoutInflater().inflate(R.layout.dialog_printertype_choose_view2, (ViewGroup) null);
        ArrayList arrayList = new ArrayList();
        arrayList.add(inflate2);
        arrayList.add(inflate3);
        final ViewPager2 viewPager2 = (ViewPager2) inflate.findViewById(R.id.view_pager);
        final ImageView imageView = (ImageView) inflate.findViewById(R.id.imageview_first_tip);
        final ImageView imageView2 = (ImageView) inflate.findViewById(R.id.imageview_second_tip);
        viewPager2.setAdapter(new PrinterTypeViewPagerAdapter(arrayList, new PrinterTypeViewPagerAdapter.PrinterTypeListener() { // from class: com.asdc.fushi.ui.MainActivity.35
            @Override // com.asdc.fushi.ui.adapter.PrinterTypeViewPagerAdapter.PrinterTypeListener
            public void onPrinterSelect(int i) {
                dialog.dismiss();
                FunctionConstant.currentPrinter = i;
                ShareDataLocal.getInstance(MainActivity.this).setPrinterType(i);
                if (i == 1) {
                    ToastUtil.showToast(MainActivity.this, MainActivity.this.getString(R.string.printer_selected) + MainActivity.this.getString(R.string.printer_first_info) + MainActivity.this.getString(R.string.printer));
                } else if (i == 2) {
                    ToastUtil.showToast(MainActivity.this, MainActivity.this.getString(R.string.printer_selected) + MainActivity.this.getString(R.string.printer_second_info) + MainActivity.this.getString(R.string.printer));
                } else if (i == 21) {
                    ToastUtil.showToast(MainActivity.this, MainActivity.this.getString(R.string.printer_selected) + MainActivity.this.getString(R.string.printer_second_pro_info) + MainActivity.this.getString(R.string.printer));
                }
                MainActivity.this.initPermissions();
            }

            @Override // com.asdc.fushi.ui.adapter.PrinterTypeViewPagerAdapter.PrinterTypeListener
            public void onPageSelected(int i) {
                viewPager2.setCurrentItem(i);
                if (i == 0) {
                    imageView.setImageDrawable(drawable);
                    imageView2.setImageDrawable(drawable2);
                } else {
                    imageView.setImageDrawable(drawable2);
                    imageView2.setImageDrawable(drawable);
                }
            }
        }));
        viewPager2.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() { // from class: com.asdc.fushi.ui.MainActivity.36
            @Override // androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback
            public void onPageScrolled(int i, float f, int i2) {
                super.onPageScrolled(i, f, i2);
            }

            @Override // androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback
            public void onPageSelected(int i) {
                super.onPageSelected(i);
                if (i == 0) {
                    imageView.setImageDrawable(drawable);
                    imageView2.setImageDrawable(drawable2);
                } else {
                    imageView.setImageDrawable(drawable2);
                    imageView2.setImageDrawable(drawable);
                }
            }

            @Override // androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback
            public void onPageScrollStateChanged(int i) {
                super.onPageScrollStateChanged(i);
            }
        });
        dialog.setContentView(inflate);
        dialog.setOnKeyListener(new DialogInterface.OnKeyListener() { // from class: com.asdc.fushi.ui.MainActivity.37
            @Override // android.content.DialogInterface.OnKeyListener
            public boolean onKey(DialogInterface dialogInterface, int i, KeyEvent keyEvent) {
                return i == 4 && keyEvent.getAction() == 1;
            }
        });
        if (isFinishing() || isDestroyed()) {
            return;
        }
        dialog.show();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i2 == -1 && i == 0) {
            onDisconnect();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String getWifiName() {
        return ((WifiManager) getApplicationContext().getSystemService("wifi")).getConnectionInfo().getSSID().replaceAll("\"", "");
    }
}
