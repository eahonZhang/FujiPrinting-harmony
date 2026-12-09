package com.asdc.fushi.ui.setting;

import android.app.AlertDialog;
import android.app.Dialog;
import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.location.LocationManager;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.databinding.DataBindingUtil;
import com.asdc.fushi.MyApplication;
import com.asdc.fushi.R;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.databinding.ActivityRouteSettingsBinding;
import com.asdc.fushi.ui.adapter.DeviceAdapter;
import com.asdc.fushi.utils.CommonDialog;
import com.asdc.fushi.utils.MyProgressUtil;
import com.asdc.fushi.utils.StringUtil;
import com.clj.fastble.data.BleDevice;
import com.clj.fastble.exception.BleException;
import com.hannto.avocado.lib.AvocadoBluetoothScanCallback;
import com.hannto.avocado.lib.AvocadoConfigureCallback;
import com.hannto.avocado.lib.AvocadoManager;
import com.hjq.permissions.permission.PermissionNames;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class RouteSettings2Activity extends BaseActivity {
    private static final int REQUEST_CODE_BLUETOOTH_S = 2001;
    private static final int REQUEST_CODE_LOCATION_Q = 2002;
    private static final int REQUEST_CODE_OPEN_GPS = 1;
    private static final int REQUEST_CODE_PERMISSION_LOCATION = 2;
    private static final int REQUEST_CODE_SETTING = 100;
    ActivityRouteSettingsBinding binding;
    private CommonDialog dialoglist;
    private DeviceAdapter mDeviceAdapter;
    private Toast mToast;
    private AlertDialog permissionAlertDialog;
    private String wifiPWDCatch;
    private String wifiSSIDCatch;
    private String TAG = "RouteSettings2Activity";
    private String printerSSID = "";
    private String printerPWD = "";
    private String routeInfo = "route_info";
    private String currentMessage = "";
    private Handler handler = null;
    private Runnable runnable = null;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.binding = (ActivityRouteSettingsBinding) DataBindingUtil.setContentView(this, R.layout.activity_route_settings);
        this.printerSSID = getIntent().getStringExtra("SSID");
        this.printerPWD = getIntent().getStringExtra("PWD");
        this.wifiSSIDCatch = getWifiName();
        initView();
        initInto();
    }

    private void initInto() {
        this.mDeviceAdapter = new DeviceAdapter(this);
        CommonDialog commonDialog = new CommonDialog(this);
        this.dialoglist = commonDialog;
        commonDialog.setTitle(getString(R.string.bledevice_choose));
        this.dialoglist.setAdapter(this.mDeviceAdapter);
        this.mDeviceAdapter.setOnDeviceClickListener(new DeviceAdapter.OnDeviceClickListener() { // from class: com.asdc.fushi.ui.setting.RouteSettings2Activity.1
            AnonymousClass1() {
            }

            @Override // com.asdc.fushi.ui.adapter.DeviceAdapter.OnDeviceClickListener
            public void onConnect(BleDevice bleDevice) {
                RouteSettings2Activity.this.configNetwork(bleDevice);
            }
        });
        this.dialoglist.setOnDialogCloseListener(new CommonDialog.OnDialogCloseListener() { // from class: com.asdc.fushi.ui.setting.RouteSettings2Activity.2
            AnonymousClass2() {
            }

            @Override // com.asdc.fushi.utils.CommonDialog.OnDialogCloseListener
            public void onDialogClose() {
                AvocadoManager.getInstance().stopConfigure();
            }
        });
    }

    /* renamed from: com.asdc.fushi.ui.setting.RouteSettings2Activity$1 */
    /* loaded from: classes.dex */
    public class AnonymousClass1 implements DeviceAdapter.OnDeviceClickListener {
        AnonymousClass1() {
        }

        @Override // com.asdc.fushi.ui.adapter.DeviceAdapter.OnDeviceClickListener
        public void onConnect(BleDevice bleDevice) {
            RouteSettings2Activity.this.configNetwork(bleDevice);
        }
    }

    /* renamed from: com.asdc.fushi.ui.setting.RouteSettings2Activity$2 */
    /* loaded from: classes.dex */
    public class AnonymousClass2 implements CommonDialog.OnDialogCloseListener {
        AnonymousClass2() {
        }

        @Override // com.asdc.fushi.utils.CommonDialog.OnDialogCloseListener
        public void onDialogClose() {
            AvocadoManager.getInstance().stopConfigure();
        }
    }

    /* renamed from: com.asdc.fushi.ui.setting.RouteSettings2Activity$3 */
    /* loaded from: classes.dex */
    public class AnonymousClass3 implements Runnable {
        AnonymousClass3() {
        }

        @Override // java.lang.Runnable
        public void run() {
            RouteSettings2Activity.this.currentMessage = "";
        }
    }

    private void initView() {
        this.handler = new Handler();
        this.runnable = new Runnable() { // from class: com.asdc.fushi.ui.setting.RouteSettings2Activity.3
            AnonymousClass3() {
            }

            @Override // java.lang.Runnable
            public void run() {
                RouteSettings2Activity.this.currentMessage = "";
            }
        };
        this.binding.routeTop.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.setting.RouteSettings2Activity$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                RouteSettings2Activity.this.mBackClick(view);
            }
        });
        this.binding.save.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.setting.RouteSettings2Activity.4
            AnonymousClass4() {
            }

            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (RouteSettings2Activity.this.isFastClick()) {
                    return;
                }
                if (TextUtils.isEmpty(RouteSettings2Activity.this.binding.wifiSsidEdit.getText().toString())) {
                    RouteSettings2Activity routeSettings2Activity = RouteSettings2Activity.this;
                    Toast.makeText(routeSettings2Activity, routeSettings2Activity.getString(R.string.please_enter), 0).show();
                } else {
                    RouteSettings2Activity routeSettings2Activity2 = RouteSettings2Activity.this;
                    routeSettings2Activity2.saveRouterInfo(routeSettings2Activity2.binding.wifiSsidEdit.getText().toString(), RouteSettings2Activity.this.binding.wifiPwdEdit.getText().toString());
                    RouteSettings2Activity.this.scan();
                }
            }
        });
        this.binding.routeSetting.setEnabled(false);
        this.binding.routeSetting.setChecked(true);
        this.binding.wifiSsidEdit.setText(this.wifiSSIDCatch);
        this.binding.wifiPwdEdit.setText(this.wifiPWDCatch);
        this.binding.inputBoxLayout.setVisibility(0);
    }

    /* renamed from: com.asdc.fushi.ui.setting.RouteSettings2Activity$4 */
    /* loaded from: classes.dex */
    public class AnonymousClass4 implements View.OnClickListener {
        AnonymousClass4() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (RouteSettings2Activity.this.isFastClick()) {
                return;
            }
            if (TextUtils.isEmpty(RouteSettings2Activity.this.binding.wifiSsidEdit.getText().toString())) {
                RouteSettings2Activity routeSettings2Activity = RouteSettings2Activity.this;
                Toast.makeText(routeSettings2Activity, routeSettings2Activity.getString(R.string.please_enter), 0).show();
            } else {
                RouteSettings2Activity routeSettings2Activity2 = RouteSettings2Activity.this;
                routeSettings2Activity2.saveRouterInfo(routeSettings2Activity2.binding.wifiSsidEdit.getText().toString(), RouteSettings2Activity.this.binding.wifiPwdEdit.getText().toString());
                RouteSettings2Activity.this.scan();
            }
        }
    }

    public void configNetworkFailure() {
        AvocadoManager.getInstance().stopConfigure();
    }

    private void getHistoryRouterInfo() {
        SharedPreferences sharedPreferences = getApplicationContext().getSharedPreferences(this.routeInfo, 0);
        this.wifiSSIDCatch = sharedPreferences.getString("SSID", "");
        this.wifiPWDCatch = sharedPreferences.getString("PWD", "");
        if (StringUtil.isEmpty(this.wifiSSIDCatch)) {
            this.wifiSSIDCatch = getWifiName();
        }
    }

    private String getWifiName() {
        String ssid = ((WifiManager) getApplicationContext().getSystemService("wifi")).getConnectionInfo().getSSID();
        return "<unknown ssid>".equals(ssid) ? "" : ssid.replaceAll("\"", "");
    }

    public void saveRouterInfo(String str, String str2) {
        SharedPreferences.Editor edit = getApplicationContext().getSharedPreferences(this.routeInfo, 0).edit();
        edit.putString("SSID", str);
        edit.putString("PWD", str2);
        edit.apply();
    }

    public void mBackClick(View view) {
        finish();
    }

    public void settingFinishedDialog() {
        Dialog dialog = new Dialog(this, R.style.custom_alertDialog);
        View inflate = LayoutInflater.from(this).inflate(R.layout.activity_dialog_edit_layout, (ViewGroup) null);
        TextView textView = (TextView) inflate.findViewById(R.id.dialog_title);
        Button button = (Button) inflate.findViewById(R.id.dialog_comfirm);
        Button button2 = (Button) inflate.findViewById(R.id.dialog_cancle);
        Button button3 = (Button) inflate.findViewById(R.id.dialog_print_comfirm);
        button2.setVisibility(8);
        button.setVisibility(8);
        button3.setVisibility(0);
        dialog.setContentView(inflate);
        textView.setText(R.string.router_setting_completed);
        textView.setGravity(GravityCompat.START);
        button3.setText(R.string.understand_the_message);
        if (!isFinishing() && !isDestroyed()) {
            dialog.show();
        }
        button3.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.setting.RouteSettings2Activity.5
            final /* synthetic */ Dialog val$dialog;

            AnonymousClass5(Dialog dialog2) {
                r2 = dialog2;
            }

            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                r2.dismiss();
                RouteSettings2Activity.this.closeToast();
                AvocadoManager.getInstance().destroyBluetooth();
                RouteSettings2Activity.this.finish();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.setting.RouteSettings2Activity.6
            final /* synthetic */ Dialog val$dialog;

            AnonymousClass6(Dialog dialog2) {
                r2 = dialog2;
            }

            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                r2.dismiss();
            }
        });
    }

    /* renamed from: com.asdc.fushi.ui.setting.RouteSettings2Activity$5 */
    /* loaded from: classes.dex */
    public class AnonymousClass5 implements View.OnClickListener {
        final /* synthetic */ Dialog val$dialog;

        AnonymousClass5(Dialog dialog2) {
            r2 = dialog2;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            r2.dismiss();
            RouteSettings2Activity.this.closeToast();
            AvocadoManager.getInstance().destroyBluetooth();
            RouteSettings2Activity.this.finish();
        }
    }

    /* renamed from: com.asdc.fushi.ui.setting.RouteSettings2Activity$6 */
    /* loaded from: classes.dex */
    public class AnonymousClass6 implements View.OnClickListener {
        final /* synthetic */ Dialog val$dialog;

        AnonymousClass6(Dialog dialog2) {
            r2 = dialog2;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            r2.dismiss();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
    }

    public void scan() {
        checkPermissions();
    }

    private void checkPermissions() {
        if (!BluetoothAdapter.getDefaultAdapter().isEnabled()) {
            Toast.makeText(this, getString(R.string.please_open_blue), 1).show();
            return;
        }
        if (Build.VERSION.SDK_INT >= 31) {
            requestBluetoothPermissionsForSPlus();
            return;
        }
        if (Build.VERSION.SDK_INT >= 29) {
            ArrayList arrayList = new ArrayList();
            String str = Build.VERSION.SDK_INT >= 29 ? PermissionNames.ACCESS_FINE_LOCATION : PermissionNames.ACCESS_COARSE_LOCATION;
            if (ContextCompat.checkSelfPermission(this, str) != 0) {
                arrayList.add(str);
            }
            if (!arrayList.isEmpty()) {
                ActivityCompat.requestPermissions(this, (String[]) arrayList.toArray(new String[arrayList.size()]), 2);
            } else {
                scanBluetoothDevice();
            }
        }
    }

    private void requestBluetoothPermissionsForSPlus() {
        String[] strArr = {"android.permission.BLUETOOTH_SCAN", "android.permission.BLUETOOTH_CONNECT"};
        boolean z = ContextCompat.checkSelfPermission(this, "android.permission.BLUETOOTH_SCAN") == 0;
        boolean z2 = ContextCompat.checkSelfPermission(this, "android.permission.BLUETOOTH_CONNECT") == 0;
        if (z && z2) {
            runOnUiThread(new RouteSettings2Activity$$ExternalSyntheticLambda0(this));
        } else {
            ActivityCompat.requestPermissions(this, strArr, 2001);
        }
    }

    public void showSettingDialog(Context context) {
        AlertDialog alertDialog = this.permissionAlertDialog;
        if (alertDialog != null && alertDialog.isShowing()) {
            this.permissionAlertDialog.cancel();
        }
        AlertDialog create = new AlertDialog.Builder(context).setCancelable(false).setTitle(R.string.permission_title_permission_failed).setMessage(R.string.permission_message_permission_failed).setPositiveButton(R.string.permission_setting, new DialogInterface.OnClickListener() { // from class: com.asdc.fushi.ui.setting.RouteSettings2Activity.8
            AnonymousClass8() {
            }

            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                Intent intent = new Intent("android.settings.APPLICATION_DETAILS_SETTINGS");
                intent.setData(Uri.parse("package:" + RouteSettings2Activity.this.getPackageName()));
                RouteSettings2Activity.this.startActivityForResult(intent, 100);
            }
        }).setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() { // from class: com.asdc.fushi.ui.setting.RouteSettings2Activity.7
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
            }

            AnonymousClass7() {
            }
        }).create();
        this.permissionAlertDialog = create;
        create.show();
    }

    /* renamed from: com.asdc.fushi.ui.setting.RouteSettings2Activity$8 */
    /* loaded from: classes.dex */
    public class AnonymousClass8 implements DialogInterface.OnClickListener {
        AnonymousClass8() {
        }

        @Override // android.content.DialogInterface.OnClickListener
        public void onClick(DialogInterface dialogInterface, int i) {
            Intent intent = new Intent("android.settings.APPLICATION_DETAILS_SETTINGS");
            intent.setData(Uri.parse("package:" + RouteSettings2Activity.this.getPackageName()));
            RouteSettings2Activity.this.startActivityForResult(intent, 100);
        }
    }

    /* renamed from: com.asdc.fushi.ui.setting.RouteSettings2Activity$7 */
    /* loaded from: classes.dex */
    public class AnonymousClass7 implements DialogInterface.OnClickListener {
        @Override // android.content.DialogInterface.OnClickListener
        public void onClick(DialogInterface dialogInterface, int i) {
        }

        AnonymousClass7() {
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        if (i == 2) {
            if (iArr.length > 0 && iArr.length == strArr.length) {
                scanBluetoothDevice();
                return;
            } else {
                showSettingDialog(this);
                return;
            }
        }
        if (i == 100) {
            Log.d(this.TAG, "The user comes back from the settings page.");
        } else {
            if (i != 2001) {
                return;
            }
            handleBluetoothPermissionResult(iArr);
        }
    }

    private void handleBluetoothPermissionResult(int[] iArr) {
        boolean z;
        boolean z2;
        int length = iArr.length;
        int i = 0;
        while (true) {
            z = true;
            if (i >= length) {
                z2 = true;
                break;
            } else {
                if (iArr[i] != 0) {
                    z2 = false;
                    break;
                }
                i++;
            }
        }
        if (z2) {
            runOnUiThread(new RouteSettings2Activity$$ExternalSyntheticLambda0(this));
            return;
        }
        if (ActivityCompat.shouldShowRequestPermissionRationale(this, "android.permission.BLUETOOTH_SCAN") && ActivityCompat.shouldShowRequestPermissionRationale(this, "android.permission.BLUETOOTH_CONNECT")) {
            z = false;
        }
        if (z) {
            showSettingDialog(this);
        } else {
            Toast.makeText(this, getResources().getString(R.string.gpsNotifyMsg), 0).show();
        }
    }

    private void onPermissionGranted(String str) {
        str.hashCode();
        char c = 65535;
        switch (str.hashCode()) {
            case -1888586689:
                if (str.equals(PermissionNames.ACCESS_FINE_LOCATION)) {
                    c = 0;
                    break;
                }
                break;
            case -798669607:
                if (str.equals("android.permission.BLUETOOTH_CONNECT")) {
                    c = 1;
                    break;
                }
                break;
            case 1166454870:
                if (str.equals("android.permission.BLUETOOTH_ADVERTISE")) {
                    c = 2;
                    break;
                }
                break;
            case 2062356686:
                if (str.equals("android.permission.BLUETOOTH_SCAN")) {
                    c = 3;
                    break;
                }
                break;
        }
        switch (c) {
            case 0:
                if (Build.VERSION.SDK_INT >= 23 && !checkGPSIsOpen()) {
                    MyProgressUtil.hideProgress();
                    new AlertDialog.Builder(this).setMessage(R.string.gpsNotifyMsg).setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() { // from class: com.asdc.fushi.ui.setting.RouteSettings2Activity.10
                        AnonymousClass10() {
                        }

                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialogInterface, int i) {
                            AvocadoManager.getInstance().destroyBluetooth();
                            RouteSettings2Activity.this.finish();
                        }
                    }).setPositiveButton(R.string.setting, new DialogInterface.OnClickListener() { // from class: com.asdc.fushi.ui.setting.RouteSettings2Activity.9
                        AnonymousClass9() {
                        }

                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialogInterface, int i) {
                            RouteSettings2Activity.this.startActivityForResult(new Intent("android.settings.LOCATION_SOURCE_SETTINGS"), 1);
                        }
                    }).setCancelable(false).show();
                    return;
                } else {
                    scanBluetoothDevice();
                    return;
                }
            case 1:
                Log.i(this.TAG, "与已配对的蓝牙设备通信 开启");
                return;
            case 2:
                Log.i(this.TAG, "蓝牙开放检测 开启");
                return;
            case 3:
                Log.i(this.TAG, "查找蓝牙设备 开启");
                return;
            default:
                return;
        }
    }

    /* renamed from: com.asdc.fushi.ui.setting.RouteSettings2Activity$10 */
    /* loaded from: classes.dex */
    class AnonymousClass10 implements DialogInterface.OnClickListener {
        AnonymousClass10() {
        }

        @Override // android.content.DialogInterface.OnClickListener
        public void onClick(DialogInterface dialogInterface, int i) {
            AvocadoManager.getInstance().destroyBluetooth();
            RouteSettings2Activity.this.finish();
        }
    }

    /* renamed from: com.asdc.fushi.ui.setting.RouteSettings2Activity$9 */
    /* loaded from: classes.dex */
    class AnonymousClass9 implements DialogInterface.OnClickListener {
        AnonymousClass9() {
        }

        @Override // android.content.DialogInterface.OnClickListener
        public void onClick(DialogInterface dialogInterface, int i) {
            RouteSettings2Activity.this.startActivityForResult(new Intent("android.settings.LOCATION_SOURCE_SETTINGS"), 1);
        }
    }

    private boolean checkGPSIsOpen() {
        LocationManager locationManager = (LocationManager) getSystemService("location");
        if (locationManager == null) {
            return false;
        }
        return locationManager.isProviderEnabled("gps");
    }

    public void scanBluetoothDevice() {
        MyProgressUtil.showProgress(this);
        AvocadoManager.getInstance().initBluetooth(MyApplication.getInstance());
        AvocadoManager.getInstance().startScanBluetooth(new AvocadoBluetoothScanCallback() { // from class: com.asdc.fushi.ui.setting.RouteSettings2Activity.11
            AnonymousClass11() {
            }

            @Override // com.hannto.avocado.lib.AvocadoBluetoothScanCallback
            public void onScanStarted(boolean z) {
                Log.e(RouteSettings2Activity.this.TAG, "开始扫描设备__-" + z);
            }

            @Override // com.hannto.avocado.lib.AvocadoBluetoothScanCallback
            public void onScanning(BleDevice bleDevice) {
                RouteSettings2Activity.this.mDeviceAdapter.addDevice(bleDevice);
                RouteSettings2Activity.this.mDeviceAdapter.notifyDataSetChanged();
                RouteSettings2Activity.this.dialoglist.show();
                MyProgressUtil.hideProgress();
            }

            @Override // com.hannto.avocado.lib.AvocadoBluetoothScanCallback
            public void onScanFinished(List<BleDevice> list) {
                Log.e(RouteSettings2Activity.this.TAG, "扫描设备结束");
                MyProgressUtil.hideProgress();
                if (RouteSettings2Activity.this.mDeviceAdapter.getCount() != 0) {
                    RouteSettings2Activity.this.mDeviceAdapter.notifyDataSetChanged();
                    if ((!(!RouteSettings2Activity.this.dialoglist.isShowing()) || !(!RouteSettings2Activity.this.isFinishing())) || RouteSettings2Activity.this.isDestroyed()) {
                        return;
                    }
                    RouteSettings2Activity.this.dialoglist.show();
                    return;
                }
                AvocadoManager.getInstance().destroyBluetooth();
                RouteSettings2Activity routeSettings2Activity = RouteSettings2Activity.this;
                Toast.makeText(routeSettings2Activity, routeSettings2Activity.getString(R.string.bledevice_scan_nodevice), 0).show();
            }
        });
    }

    /* renamed from: com.asdc.fushi.ui.setting.RouteSettings2Activity$11 */
    /* loaded from: classes.dex */
    public class AnonymousClass11 implements AvocadoBluetoothScanCallback {
        AnonymousClass11() {
        }

        @Override // com.hannto.avocado.lib.AvocadoBluetoothScanCallback
        public void onScanStarted(boolean z) {
            Log.e(RouteSettings2Activity.this.TAG, "开始扫描设备__-" + z);
        }

        @Override // com.hannto.avocado.lib.AvocadoBluetoothScanCallback
        public void onScanning(BleDevice bleDevice) {
            RouteSettings2Activity.this.mDeviceAdapter.addDevice(bleDevice);
            RouteSettings2Activity.this.mDeviceAdapter.notifyDataSetChanged();
            RouteSettings2Activity.this.dialoglist.show();
            MyProgressUtil.hideProgress();
        }

        @Override // com.hannto.avocado.lib.AvocadoBluetoothScanCallback
        public void onScanFinished(List<BleDevice> list) {
            Log.e(RouteSettings2Activity.this.TAG, "扫描设备结束");
            MyProgressUtil.hideProgress();
            if (RouteSettings2Activity.this.mDeviceAdapter.getCount() != 0) {
                RouteSettings2Activity.this.mDeviceAdapter.notifyDataSetChanged();
                if ((!(!RouteSettings2Activity.this.dialoglist.isShowing()) || !(!RouteSettings2Activity.this.isFinishing())) || RouteSettings2Activity.this.isDestroyed()) {
                    return;
                }
                RouteSettings2Activity.this.dialoglist.show();
                return;
            }
            AvocadoManager.getInstance().destroyBluetooth();
            RouteSettings2Activity routeSettings2Activity = RouteSettings2Activity.this;
            Toast.makeText(routeSettings2Activity, routeSettings2Activity.getString(R.string.bledevice_scan_nodevice), 0).show();
        }
    }

    public void configNetwork(BleDevice bleDevice) {
        showToast(getString(R.string.printer_confignetwork_start));
        AvocadoManager.getInstance().configureNetwork(bleDevice, this.binding.wifiSsidEdit.getText().toString(), this.binding.wifiPwdEdit.getText().toString(), new AvocadoConfigureCallback() { // from class: com.asdc.fushi.ui.setting.RouteSettings2Activity.12
            AnonymousClass12() {
            }

            @Override // com.hannto.avocado.lib.AvocadoConfigureCallback
            public void onStartFailed(String str) {
                Log.e(RouteSettings2Activity.this.TAG, "开始失败 " + str);
                RouteSettings2Activity routeSettings2Activity = RouteSettings2Activity.this;
                routeSettings2Activity.showToast(routeSettings2Activity.getString(R.string.printer_confignetwork_failure));
            }

            @Override // com.hannto.avocado.lib.AvocadoConfigureCallback
            public void onStartConnect() {
                Log.e(RouteSettings2Activity.this.TAG, "开始连接蓝牙");
                RouteSettings2Activity routeSettings2Activity = RouteSettings2Activity.this;
                routeSettings2Activity.showToast(routeSettings2Activity.getString(R.string.printer_confignetwork_connectbluetooth_start));
            }

            @Override // com.hannto.avocado.lib.AvocadoConfigureCallback
            public void onConnected(boolean z, BleDevice bleDevice2, BleException bleException) {
                Log.e(RouteSettings2Activity.this.TAG, "连接蓝牙结束 " + z);
                if (z) {
                    RouteSettings2Activity routeSettings2Activity = RouteSettings2Activity.this;
                    routeSettings2Activity.showToast(routeSettings2Activity.getString(R.string.printer_confignetwork_connectbluetooth_success));
                } else {
                    RouteSettings2Activity routeSettings2Activity2 = RouteSettings2Activity.this;
                    routeSettings2Activity2.showToast(routeSettings2Activity2.getString(R.string.printer_confignetwork_connectbluetooth_failure));
                    AvocadoManager.getInstance().stopConfigure();
                }
            }

            @Override // com.hannto.avocado.lib.AvocadoConfigureCallback
            public void onAuthenticated(boolean z) {
                Log.e(RouteSettings2Activity.this.TAG, "认证 " + z);
                if (z) {
                    RouteSettings2Activity routeSettings2Activity = RouteSettings2Activity.this;
                    routeSettings2Activity.showToast(routeSettings2Activity.getString(R.string.printer_confignetwork_authenticate_success));
                } else {
                    RouteSettings2Activity routeSettings2Activity2 = RouteSettings2Activity.this;
                    routeSettings2Activity2.showToast(routeSettings2Activity2.getString(R.string.printer_confignetwork_authenticate_failure));
                    AvocadoManager.getInstance().stopConfigure();
                }
            }

            @Override // com.hannto.avocado.lib.AvocadoConfigureCallback
            public void onSendInfo(boolean z) {
                Log.e(RouteSettings2Activity.this.TAG, "发送数据 " + z);
                if (z) {
                    RouteSettings2Activity routeSettings2Activity = RouteSettings2Activity.this;
                    routeSettings2Activity.showToast(routeSettings2Activity.getString(R.string.printer_confignetwork_sendinfo_success));
                } else {
                    RouteSettings2Activity routeSettings2Activity2 = RouteSettings2Activity.this;
                    routeSettings2Activity2.showToast(routeSettings2Activity2.getString(R.string.printer_confignetwork_sendinfo_failure));
                    AvocadoManager.getInstance().stopConfigure();
                }
            }

            @Override // com.hannto.avocado.lib.AvocadoConfigureCallback
            public void onDeviceConnectWlan(boolean z, byte[] bArr) {
                Log.e(RouteSettings2Activity.this.TAG, "配网结果 " + z + " " + ((int) bArr[0]));
                byte b = bArr[0];
                if (b == 1) {
                    RouteSettings2Activity routeSettings2Activity = RouteSettings2Activity.this;
                    routeSettings2Activity.showToast(routeSettings2Activity.getString(R.string.printer_confignetwork_connnectwlan));
                    Log.e(RouteSettings2Activity.this.TAG, "设备正在连接网络");
                    return;
                }
                if (b == 2) {
                    Log.e(RouteSettings2Activity.this.TAG, "设备连接网络成功");
                    RouteSettings2Activity routeSettings2Activity2 = RouteSettings2Activity.this;
                    routeSettings2Activity2.showToast(routeSettings2Activity2.getString(R.string.printer_confignetwork_success));
                    RouteSettings2Activity.this.configNetworkFailure();
                    if (!RouteSettings2Activity.this.isFinishing() && !RouteSettings2Activity.this.isDestroyed()) {
                        RouteSettings2Activity.this.dialoglist.dismiss();
                    }
                    RouteSettings2Activity.this.settingFinishedDialog();
                    return;
                }
                if (b == 4) {
                    Log.e(RouteSettings2Activity.this.TAG, "设备连接网络失败");
                    RouteSettings2Activity routeSettings2Activity3 = RouteSettings2Activity.this;
                    routeSettings2Activity3.showToast(routeSettings2Activity3.getString(R.string.printer_confignetwork_connnectwlan_failure));
                    RouteSettings2Activity.this.configNetworkFailure();
                    return;
                }
                Log.e(RouteSettings2Activity.this.TAG, "设备连接网络失败");
                RouteSettings2Activity routeSettings2Activity4 = RouteSettings2Activity.this;
                routeSettings2Activity4.showToast(routeSettings2Activity4.getString(R.string.printer_confignetwork_connnectwlan_failure));
                RouteSettings2Activity.this.configNetworkFailure();
            }
        });
    }

    /* renamed from: com.asdc.fushi.ui.setting.RouteSettings2Activity$12 */
    /* loaded from: classes.dex */
    public class AnonymousClass12 implements AvocadoConfigureCallback {
        AnonymousClass12() {
        }

        @Override // com.hannto.avocado.lib.AvocadoConfigureCallback
        public void onStartFailed(String str) {
            Log.e(RouteSettings2Activity.this.TAG, "开始失败 " + str);
            RouteSettings2Activity routeSettings2Activity = RouteSettings2Activity.this;
            routeSettings2Activity.showToast(routeSettings2Activity.getString(R.string.printer_confignetwork_failure));
        }

        @Override // com.hannto.avocado.lib.AvocadoConfigureCallback
        public void onStartConnect() {
            Log.e(RouteSettings2Activity.this.TAG, "开始连接蓝牙");
            RouteSettings2Activity routeSettings2Activity = RouteSettings2Activity.this;
            routeSettings2Activity.showToast(routeSettings2Activity.getString(R.string.printer_confignetwork_connectbluetooth_start));
        }

        @Override // com.hannto.avocado.lib.AvocadoConfigureCallback
        public void onConnected(boolean z, BleDevice bleDevice2, BleException bleException) {
            Log.e(RouteSettings2Activity.this.TAG, "连接蓝牙结束 " + z);
            if (z) {
                RouteSettings2Activity routeSettings2Activity = RouteSettings2Activity.this;
                routeSettings2Activity.showToast(routeSettings2Activity.getString(R.string.printer_confignetwork_connectbluetooth_success));
            } else {
                RouteSettings2Activity routeSettings2Activity2 = RouteSettings2Activity.this;
                routeSettings2Activity2.showToast(routeSettings2Activity2.getString(R.string.printer_confignetwork_connectbluetooth_failure));
                AvocadoManager.getInstance().stopConfigure();
            }
        }

        @Override // com.hannto.avocado.lib.AvocadoConfigureCallback
        public void onAuthenticated(boolean z) {
            Log.e(RouteSettings2Activity.this.TAG, "认证 " + z);
            if (z) {
                RouteSettings2Activity routeSettings2Activity = RouteSettings2Activity.this;
                routeSettings2Activity.showToast(routeSettings2Activity.getString(R.string.printer_confignetwork_authenticate_success));
            } else {
                RouteSettings2Activity routeSettings2Activity2 = RouteSettings2Activity.this;
                routeSettings2Activity2.showToast(routeSettings2Activity2.getString(R.string.printer_confignetwork_authenticate_failure));
                AvocadoManager.getInstance().stopConfigure();
            }
        }

        @Override // com.hannto.avocado.lib.AvocadoConfigureCallback
        public void onSendInfo(boolean z) {
            Log.e(RouteSettings2Activity.this.TAG, "发送数据 " + z);
            if (z) {
                RouteSettings2Activity routeSettings2Activity = RouteSettings2Activity.this;
                routeSettings2Activity.showToast(routeSettings2Activity.getString(R.string.printer_confignetwork_sendinfo_success));
            } else {
                RouteSettings2Activity routeSettings2Activity2 = RouteSettings2Activity.this;
                routeSettings2Activity2.showToast(routeSettings2Activity2.getString(R.string.printer_confignetwork_sendinfo_failure));
                AvocadoManager.getInstance().stopConfigure();
            }
        }

        @Override // com.hannto.avocado.lib.AvocadoConfigureCallback
        public void onDeviceConnectWlan(boolean z, byte[] bArr) {
            Log.e(RouteSettings2Activity.this.TAG, "配网结果 " + z + " " + ((int) bArr[0]));
            byte b = bArr[0];
            if (b == 1) {
                RouteSettings2Activity routeSettings2Activity = RouteSettings2Activity.this;
                routeSettings2Activity.showToast(routeSettings2Activity.getString(R.string.printer_confignetwork_connnectwlan));
                Log.e(RouteSettings2Activity.this.TAG, "设备正在连接网络");
                return;
            }
            if (b == 2) {
                Log.e(RouteSettings2Activity.this.TAG, "设备连接网络成功");
                RouteSettings2Activity routeSettings2Activity2 = RouteSettings2Activity.this;
                routeSettings2Activity2.showToast(routeSettings2Activity2.getString(R.string.printer_confignetwork_success));
                RouteSettings2Activity.this.configNetworkFailure();
                if (!RouteSettings2Activity.this.isFinishing() && !RouteSettings2Activity.this.isDestroyed()) {
                    RouteSettings2Activity.this.dialoglist.dismiss();
                }
                RouteSettings2Activity.this.settingFinishedDialog();
                return;
            }
            if (b == 4) {
                Log.e(RouteSettings2Activity.this.TAG, "设备连接网络失败");
                RouteSettings2Activity routeSettings2Activity3 = RouteSettings2Activity.this;
                routeSettings2Activity3.showToast(routeSettings2Activity3.getString(R.string.printer_confignetwork_connnectwlan_failure));
                RouteSettings2Activity.this.configNetworkFailure();
                return;
            }
            Log.e(RouteSettings2Activity.this.TAG, "设备连接网络失败");
            RouteSettings2Activity routeSettings2Activity4 = RouteSettings2Activity.this;
            routeSettings2Activity4.showToast(routeSettings2Activity4.getString(R.string.printer_confignetwork_connnectwlan_failure));
            RouteSettings2Activity.this.configNetworkFailure();
        }
    }

    public void showToast(String str) {
        if (this.currentMessage.equals(str)) {
            return;
        }
        Toast toast = this.mToast;
        if (toast != null) {
            toast.cancel();
            this.mToast = null;
            this.handler.removeCallbacks(this.runnable);
        }
        if (this.mToast == null) {
            this.currentMessage = str;
            Toast makeText = Toast.makeText(this, str, 1);
            this.mToast = makeText;
            makeText.setGravity(80, 0, -50);
            this.mToast.show();
            this.handler.postDelayed(this.runnable, 3000L);
        }
    }

    public void closeToast() {
        Toast toast = this.mToast;
        if (toast != null) {
            toast.cancel();
        }
    }
}
