package com.asdc.fushi.ui.printer;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.location.LocationManager;
import android.net.wifi.SupplicantState;
import android.net.wifi.WifiInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListAdapter;
import android.widget.Toast;
import androidx.databinding.DataBindingUtil;
import com.asdc.fushi.R;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.contans.PrinterMessage;
import com.asdc.fushi.databinding.ActivityAddPrinterBinding;
import com.asdc.fushi.print.PrintWifiManager;
import com.asdc.fushi.print.hiti.PHPrinterManager;
import com.asdc.fushi.ui.printer.DeviceList;
import com.asdc.fushi.utils.MyProgressUtil;
import com.asdc.fushi.utils.ToastUtil;
import de.greenrobot.event.EventBus;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/* loaded from: classes.dex */
public class AddPrinterActivity extends BaseActivity implements View.OnClickListener {
    private ArrayAdapter<String> arrayWifiAdapter;
    ActivityAddPrinterBinding binding;
    private Dialog gpsDialog;
    private Runnable mConnRunnable;
    private Timer mConnTimer;
    private String mCurrentWifi;
    private PrintWifiManager mPHWifiManager;
    private List<PrintWifiManager.WifiDeviceInfo> mWifiDeviceInfoList;
    private WifiInfo mWifiInfo;
    private List<String> wifiListString = new ArrayList();
    private HashMap<String, String> mConningWifi = new HashMap<>();
    private Handler mHandler = new Handler(Looper.getMainLooper());
    private int PROGRESS_TIME = 13000;
    private int CONNECT_TIME = 15000;
    int GPS_REQUEST_CODE = 10;
    private String TAG = "AddPrinterActivity";

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.binding = (ActivityAddPrinterBinding) DataBindingUtil.setContentView(this, R.layout.activity_add_printer);
        this.mPHWifiManager = PrintWifiManager.getInstance(this);
        initView();
        initWifi();
        EventBus.getDefault().register(this);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i == this.GPS_REQUEST_CODE && !gpsIsOpend()) {
            Toast.makeText(this, R.string.location_pemmison_warn_message, 1).show();
        }
        PrintWifiManager.getInstance(this).openWifi();
    }

    private void initWifi() {
        openGPSSettings();
    }

    private boolean gpsIsOpend() {
        boolean isProviderEnabled = ((LocationManager) getSystemService("location")).isProviderEnabled("gps");
        Log.d(this.TAG, "ICCIDCardActivity gpsIsOpend : " + isProviderEnabled);
        return isProviderEnabled;
    }

    private void openGPSSettings() {
        if (Build.VERSION.SDK_INT < 23) {
            return;
        }
        if (!gpsIsOpend()) {
            Dialog dialog = this.gpsDialog;
            if (dialog == null || !dialog.isShowing()) {
                this.gpsDialog = new AlertDialog.Builder(this).setTitle(R.string.prompt).setMessage(R.string.location_permission_request_message).setNegativeButton(R.string.CANCEL, new DialogInterface.OnClickListener() { // from class: com.asdc.fushi.ui.printer.AddPrinterActivity.2
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i) {
                        AddPrinterActivity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.printer.AddPrinterActivity.2.1
                            @Override // java.lang.Runnable
                            public void run() {
                                Toast.makeText(AddPrinterActivity.this, R.string.location_pemmison_warn_message, 1).show();
                            }
                        });
                    }
                }).setPositiveButton(R.string.setting, new DialogInterface.OnClickListener() { // from class: com.asdc.fushi.ui.printer.AddPrinterActivity.1
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i) {
                        Intent intent = new Intent("android.settings.LOCATION_SOURCE_SETTINGS");
                        AddPrinterActivity addPrinterActivity = AddPrinterActivity.this;
                        addPrinterActivity.startActivityForResult(intent, addPrinterActivity.GPS_REQUEST_CODE);
                    }
                }).setCancelable(false).show();
                return;
            }
            return;
        }
        Dialog dialog2 = this.gpsDialog;
        if (dialog2 != null && dialog2.isShowing()) {
            this.gpsDialog.dismiss();
        }
        PrintWifiManager.getInstance(this).openWifi();
    }

    private void initView() {
        this.binding.addPrinterTop.topTitle.setText(R.string.add_printer);
        this.binding.addPrinterTop.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.printer.AddPrinterActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AddPrinterActivity.this.mBackClick(view);
            }
        });
        this.arrayWifiAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, this.wifiListString);
        this.binding.wifiList.setAdapter((ListAdapter) this.arrayWifiAdapter);
        this.binding.wifiList.setOnItemClickListener(new ListOnItemClickListener());
        if (!this.mPHWifiManager.isWifiConnected()) {
            this.binding.currentWifi.setVisibility(8);
        } else {
            WifiInfo connectWifi = this.mPHWifiManager.getConnectWifi();
            this.mWifiInfo = connectWifi;
            if (connectWifi == null) {
                this.binding.currentWifi.setVisibility(8);
            } else {
                this.binding.currentWifi.setVisibility(0);
                this.binding.currentWifiName.setText(this.mWifiInfo.getSSID().substring(1, this.mWifiInfo.getSSID().length() - 1));
            }
        }
        openGPSSettings();
    }

    public void mBackClick(View view) {
        finish();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        this.wifiListString.clear();
        this.arrayWifiAdapter.notifyDataSetChanged();
        scanWifiDevice();
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        if (strArr.length != 0) {
            int length = iArr.length;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (view.getId() != R.id.current_wifi_name) {
            return;
        }
        dialogCurrentConn(this, null, getString(R.string.toast68));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        try {
            EventBus.getDefault().unregister(this);
            PrintWifiManager.getInstance(this).unregisterReceiver();
        } catch (Exception e) {
            e.printStackTrace();
        }
        super.onDestroy();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public class ListOnItemClickListener implements AdapterView.OnItemClickListener {
        private ListOnItemClickListener() {
        }

        @Override // android.widget.AdapterView.OnItemClickListener
        public void onItemClick(AdapterView<?> adapterView, View view, int i, long j) {
            try {
                String str = (String) AddPrinterActivity.this.wifiListString.get(i);
                PHPrinterManager.getInstance(AddPrinterActivity.this).isConnecting = false;
                if (AddPrinterActivity.this.mPHWifiManager.getmScanDeviceInfoHashMap().get(str) != null && AddPrinterActivity.this.mPHWifiManager.getmScanDeviceInfoHashMap().get(str).getCipherType() == 0) {
                    AddPrinterActivity addPrinterActivity = AddPrinterActivity.this;
                    addPrinterActivity.dialogAddScanDeviceNoPWD(i, addPrinterActivity);
                } else {
                    AddPrinterActivity addPrinterActivity2 = AddPrinterActivity.this;
                    addPrinterActivity2.dialogAddScanDevicePWD(i, addPrinterActivity2, null, addPrinterActivity2.getString(R.string.toast69));
                }
            } catch (Exception unused) {
                AddPrinterActivity addPrinterActivity3 = AddPrinterActivity.this;
                ToastUtil.showToast(addPrinterActivity3, addPrinterActivity3.getResources().getString(R.string.toast25));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void dialogAddScanDeviceNoPWD(final int i, Activity activity) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setMessage(getString(R.string.toast70));
        builder.setIcon(R.mipmap.ic_launcher);
        builder.setPositiveButton(getString(R.string.toast37), new DialogInterface.OnClickListener() { // from class: com.asdc.fushi.ui.printer.AddPrinterActivity.3
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i2) {
                if (AddPrinterActivity.this.wifiListString.size() <= i) {
                    Toast.makeText(AddPrinterActivity.this, R.string.toast25, 0).show();
                    return;
                }
                AddPrinterActivity.this.binding.wifiList.setEnabled(false);
                if (PrintWifiManager.getInstance(AddPrinterActivity.this).getSavedPrinter().containsKey(AddPrinterActivity.this.wifiListString.get(i))) {
                    AddPrinterActivity.this.binding.wifiList.setEnabled(true);
                    Toast.makeText(AddPrinterActivity.this, R.string.toast35, 0).show();
                    return;
                }
                dialogInterface.dismiss();
                AddPrinterActivity.this.mConningWifi.clear();
                AddPrinterActivity.this.mConningWifi.put((String) AddPrinterActivity.this.wifiListString.get(i), null);
                PrintWifiManager.getInstance(AddPrinterActivity.this.getApplicationContext()).init();
                if (PrintWifiManager.getInstance(AddPrinterActivity.this.getApplicationContext()).connectPrinterWifi((String) AddPrinterActivity.this.wifiListString.get(i), null) != 0) {
                    Log.d(AddPrinterActivity.this.TAG, "connectPrinterWifi end");
                    AddPrinterActivity.this.binding.wifiList.setEnabled(true);
                    Toast.makeText(AddPrinterActivity.this, R.string.toast25, 0).show();
                } else {
                    AddPrinterActivity.this.connTimer();
                    AddPrinterActivity addPrinterActivity = AddPrinterActivity.this;
                    addPrinterActivity.startAnimation(addPrinterActivity.getString(R.string.toast71));
                }
            }
        });
        builder.setNegativeButton(getString(R.string.CANCEL), new DialogInterface.OnClickListener() { // from class: com.asdc.fushi.ui.printer.AddPrinterActivity.4
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i2) {
                dialogInterface.dismiss();
            }
        });
        builder.create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void dialogAddScanDevicePWD(final int i, Activity activity, String str, String str2) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        final EditText editText = new EditText(this);
        editText.setInputType(144);
        builder.setView(editText);
        builder.setTitle(str);
        builder.setMessage(str2);
        builder.setIcon(R.mipmap.ic_launcher);
        builder.setPositiveButton(R.string.toast37, new DialogInterface.OnClickListener() { // from class: com.asdc.fushi.ui.printer.AddPrinterActivity.5
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i2) {
                AddPrinterActivity.this.binding.wifiList.setEnabled(false);
                if (PrintWifiManager.getInstance(AddPrinterActivity.this).getSavedPrinter().containsKey(AddPrinterActivity.this.wifiListString.get(i))) {
                    AddPrinterActivity.this.binding.wifiList.setEnabled(true);
                    Toast.makeText(AddPrinterActivity.this, R.string.toast35, 0).show();
                    return;
                }
                String obj = editText.getText().toString();
                if (obj.equals("")) {
                    AddPrinterActivity.this.binding.wifiList.setEnabled(true);
                    Toast.makeText(AddPrinterActivity.this, R.string.toast25, 0).show();
                    return;
                }
                dialogInterface.dismiss();
                AddPrinterActivity.this.mConningWifi.clear();
                AddPrinterActivity.this.mConningWifi.put((String) AddPrinterActivity.this.wifiListString.get(i), obj);
                PrintWifiManager.getInstance(AddPrinterActivity.this.getApplicationContext()).init();
                if (PrintWifiManager.getInstance(AddPrinterActivity.this.getApplicationContext()).connectPrinterWifi((String) AddPrinterActivity.this.wifiListString.get(i), obj) != 0) {
                    Log.d(AddPrinterActivity.this.TAG, "connectPrinterWifi end");
                    Toast.makeText(AddPrinterActivity.this, R.string.toast25, 0).show();
                    AddPrinterActivity.this.binding.wifiList.setEnabled(true);
                } else {
                    AddPrinterActivity.this.connTimer();
                    AddPrinterActivity addPrinterActivity = AddPrinterActivity.this;
                    addPrinterActivity.startAnimation(addPrinterActivity.getResources().getString(R.string.toast36));
                }
            }
        });
        builder.setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() { // from class: com.asdc.fushi.ui.printer.AddPrinterActivity.6
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i2) {
                dialogInterface.dismiss();
            }
        });
        builder.create().show();
    }

    private void dialogCurrentConn(Activity activity, String str, String str2) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle(str);
        builder.setMessage(str2);
        builder.setIcon(R.mipmap.ic_launcher);
        builder.setPositiveButton(R.string.toast37, new DialogInterface.OnClickListener() { // from class: com.asdc.fushi.ui.printer.AddPrinterActivity.7
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                HashMap<String, String> savedPrinter = PrintWifiManager.getInstance(AddPrinterActivity.this).getSavedPrinter();
                if (AddPrinterActivity.this.mWifiInfo.getSSID() == null || !savedPrinter.containsKey(AddPrinterActivity.this.mWifiInfo.getSSID())) {
                    AddPrinterActivity.this.dialogPositiveCurrentConnDialogPositive();
                    dialogInterface.dismiss();
                } else {
                    Toast.makeText(AddPrinterActivity.this, R.string.toast35, 0).show();
                }
            }
        });
        builder.setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() { // from class: com.asdc.fushi.ui.printer.AddPrinterActivity.8
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.dismiss();
            }
        });
        builder.create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void dialogPositiveCurrentConnDialogPositive() {
        startAnimation(getResources().getString(R.string.toast38));
        PHPrinterManager.getInstance(getApplicationContext()).stopScan();
        PHPrinterManager.getInstance(getApplicationContext()).scanPrinter(this, PHPrinterManager.EventType.addprint);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startAnimation(String str) {
        this.binding.progressLayout.setVisibility(0);
        this.binding.progressText.setText(str);
        this.binding.progressBar.startAnimation(AnimationUtils.loadAnimation(this, R.anim.rotate_loading));
        Runnable runnable = new Runnable() { // from class: com.asdc.fushi.ui.printer.AddPrinterActivity.9
            @Override // java.lang.Runnable
            public void run() {
                AddPrinterActivity.this.binding.progressBar.clearAnimation();
                AddPrinterActivity.this.binding.progressLayout.setVisibility(8);
                Toast.makeText(AddPrinterActivity.this, R.string.toast27, 1).show();
                Log.d(AddPrinterActivity.this.TAG, "start animation runnable time out");
            }
        };
        this.mConnRunnable = runnable;
        this.mHandler.postDelayed(runnable, this.PROGRESS_TIME);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void cancleAnimation() {
        this.binding.progressBar.clearAnimation();
        this.binding.progressLayout.setVisibility(8);
        this.mHandler.removeCallbacks(this.mConnRunnable);
    }

    private void scanWifiDevice() {
        MyProgressUtil.showProgress(this);
        new Thread(new Runnable() { // from class: com.asdc.fushi.ui.printer.AddPrinterActivity.10
            @Override // java.lang.Runnable
            public void run() {
                if (AddPrinterActivity.this.mPHWifiManager == null) {
                    AddPrinterActivity addPrinterActivity = AddPrinterActivity.this;
                    addPrinterActivity.mPHWifiManager = PrintWifiManager.getInstance(addPrinterActivity.getApplicationContext());
                }
                AddPrinterActivity.this.mPHWifiManager.openWifi();
                AddPrinterActivity addPrinterActivity2 = AddPrinterActivity.this;
                addPrinterActivity2.mWifiDeviceInfoList = addPrinterActivity2.mPHWifiManager.getActiveWifiDevice();
                if (AddPrinterActivity.this.mWifiDeviceInfoList == null || AddPrinterActivity.this.mWifiDeviceInfoList.size() == 0) {
                    MyProgressUtil.hideProgress();
                } else {
                    AddPrinterActivity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.printer.AddPrinterActivity.10.1
                        @Override // java.lang.Runnable
                        public void run() {
                            AddPrinterActivity.this.parseWifiDevice();
                            AddPrinterActivity.this.arrayWifiAdapter.notifyDataSetChanged();
                            MyProgressUtil.hideProgress();
                        }
                    });
                }
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void parseWifiDevice() {
        Log.i(this.TAG, "start parseWifiDevice");
        List<PrintWifiManager.WifiDeviceInfo> list = this.mWifiDeviceInfoList;
        if (list != null) {
            for (PrintWifiManager.WifiDeviceInfo wifiDeviceInfo : list) {
                if (!wifiDeviceInfo.isConnected() && wifiDeviceInfo.getSsid() != null && !wifiDeviceInfo.getSsid().equals("") && !this.wifiListString.contains(wifiDeviceInfo.getSsid())) {
                    this.wifiListString.add(wifiDeviceInfo.getSsid());
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void connTimer() {
        Timer timer = new Timer();
        this.mConnTimer = timer;
        timer.schedule(new TimerTask() { // from class: com.asdc.fushi.ui.printer.AddPrinterActivity.11
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                AddPrinterActivity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.printer.AddPrinterActivity.11.1
                    @Override // java.lang.Runnable
                    public void run() {
                        AddPrinterActivity.this.cancleAnimation();
                        AddPrinterActivity.this.binding.wifiList.setEnabled(true);
                        Toast.makeText(AddPrinterActivity.this, R.string.toast27, 0).show();
                        Log.d(AddPrinterActivity.this.TAG, "connect time out");
                    }
                });
            }
        }, this.CONNECT_TIME);
    }

    /* renamed from: com.asdc.fushi.ui.printer.AddPrinterActivity$14, reason: invalid class name */
    /* loaded from: classes.dex */
    static /* synthetic */ class AnonymousClass14 {
        static final /* synthetic */ int[] $SwitchMap$com$asdc$fushi$contans$PrinterMessage$Type;

        static {
            int[] iArr = new int[PrinterMessage.Type.values().length];
            $SwitchMap$com$asdc$fushi$contans$PrinterMessage$Type = iArr;
            try {
                iArr[PrinterMessage.Type.FIND_PRINT.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$asdc$fushi$contans$PrinterMessage$Type[PrinterMessage.Type.PRINTER_DISCONNECT.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$asdc$fushi$contans$PrinterMessage$Type[PrinterMessage.Type.WIFI_CONNECT.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$com$asdc$fushi$contans$PrinterMessage$Type[PrinterMessage.Type.WIFI_DISCONNECT.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$asdc$fushi$contans$PrinterMessage$Type[PrinterMessage.Type.WIFI_CONN_FAILED.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$com$asdc$fushi$contans$PrinterMessage$Type[PrinterMessage.Type.FIND_ROUTE.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
        }
    }

    public void onEventMainThread(PrinterMessage printerMessage) {
        switch (AnonymousClass14.$SwitchMap$com$asdc$fushi$contans$PrinterMessage$Type[printerMessage.type.ordinal()]) {
            case 1:
                Toast.makeText(this, R.string.CONN_SUCCESS, 0).show();
                PHPrinterManager.getInstance(this).isConnecting = true;
                this.binding.wifiList.setEnabled(true);
                cancleAnimation();
                if (!this.mConningWifi.containsKey(this.mWifiInfo.getSSID())) {
                    this.mPHWifiManager.savePrinter(this.mWifiInfo.getSSID().substring(1, this.mWifiInfo.getSSID().length() - 1), this.mConningWifi.get(this.mWifiInfo.getSSID().substring(1, this.mWifiInfo.getSSID().length() - 1)));
                }
                finish();
                return;
            case 2:
                new Handler().postDelayed(new Runnable() { // from class: com.asdc.fushi.ui.printer.AddPrinterActivity.12
                    @Override // java.lang.Runnable
                    public void run() {
                        if (PHPrinterManager.getInstance(AddPrinterActivity.this).isConnecting) {
                            return;
                        }
                        PHPrinterManager.getInstance(AddPrinterActivity.this).isConnecting = false;
                        AddPrinterActivity.this.binding.wifiList.setEnabled(true);
                        AddPrinterActivity.this.cancleAnimation();
                        Toast.makeText(AddPrinterActivity.this, R.string.toast25, 0).show();
                    }
                }, 3000L);
                return;
            case 3:
                Log.d(this.TAG, "connected");
                Timer timer = this.mConnTimer;
                if (timer != null) {
                    timer.cancel();
                }
                cancleAnimation();
                this.binding.wifiList.setEnabled(true);
                this.mWifiInfo = PrintWifiManager.getInstance(getApplicationContext()).getConnectWifi();
                scanWifiDevice();
                if (this.mWifiInfo.getSupplicantState() == SupplicantState.COMPLETED && this.mWifiInfo.getSSID() != null) {
                    this.binding.currentWifi.setVisibility(0);
                    this.binding.currentWifiName.setText(this.mWifiInfo.getSSID().substring(1, this.mWifiInfo.getSSID().length() - 1));
                }
                PHPrinterManager.getInstance(getApplicationContext()).stopScan();
                PHPrinterManager.getInstance(getApplicationContext()).scanPrinter(this, PHPrinterManager.EventType.addprint);
                startAnimation(getResources().getString(R.string.toast38));
                return;
            case 4:
                PHPrinterManager.getInstance(this).isConnecting = false;
                this.binding.currentWifi.setVisibility(8);
                return;
            case 5:
                PHPrinterManager.getInstance(this).isConnecting = false;
                Toast.makeText(this, R.string.toast25, 0).show();
                cancleAnimation();
                return;
            case 6:
                cancleAnimation();
                String str = printerMessage.ssid;
                String str2 = printerMessage.pid;
                DeviceList deviceList = DeviceList.getInstance(this);
                deviceList.build(new DeviceList.ListCallBack() { // from class: com.asdc.fushi.ui.printer.AddPrinterActivity.13
                    @Override // com.asdc.fushi.ui.printer.DeviceList.ListCallBack
                    public void select(int i) {
                        PHPrinterManager.getInstance(AddPrinterActivity.this).routeSelectItem(i);
                    }
                });
                deviceList.add(str);
                return;
            default:
                return;
        }
    }

    /* loaded from: classes.dex */
    private class RouteDeviceCallback implements DeviceList.ListCallBack {
        @Override // com.asdc.fushi.ui.printer.DeviceList.ListCallBack
        public void select(int i) {
        }

        private RouteDeviceCallback() {
        }
    }
}
