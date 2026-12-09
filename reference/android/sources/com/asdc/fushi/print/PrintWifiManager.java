package com.asdc.fushi.print;

import android.content.BroadcastReceiver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.Cursor;
import android.database.DatabaseErrorHandler;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.ScanResult;
import android.net.wifi.SupplicantState;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.util.Log;
import com.asdc.fushi.contans.PrinterMessage;
import com.asdc.fushi.print.hiti.PHPrinterManager;
import de.greenrobot.event.EventBus;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import javax.jmdns.impl.constants.DNSConstants;

/* loaded from: classes.dex */
public class PrintWifiManager {
    public static final int CIPHER_TYPE_EAP = 3;
    public static final int CIPHER_TYPE_INVALID = 4;
    public static final int CIPHER_TYPE_NOPWD = 0;
    public static final int CIPHER_TYPE_PSK = 2;
    public static final int CIPHER_TYPE_WEP = 1;
    public static final int CONN_RETURN_FAILED = 2;
    public static final int CONN_RETURN_NO_DEVICE = 1;
    public static final int CONN_RETURN_PARERR = 3;
    public static final int CONN_RETURN_REPEAT = 4;
    public static final int CONN_RETURN_SUCCESS = 0;
    private static String TAG = "printerWifiManage";
    private static final int TIMER_CONNECT_DELAY = 2000;
    private static final int TIMER_DISCONNECT_DELAY = 2000;
    public static final int WIFI_STATE_CLOSED = 3;
    public static final int WIFI_STATE_CONNECTED = 0;
    public static final int WIFI_STATE_DISCONNECTED = 1;
    public static final int WIFI_STATE_OPENED = 2;
    private static DatabaseHelper databaseHelper = null;
    private static boolean hasRigisterBroadcast = false;
    static PrintWifiManager mPHWifiManager;
    private Timer connectTimer;
    private Timer disconnectTimer;
    private Timer mConnTimer;
    private Context mContext;
    private NetworkConnectChangedReceiver mNetworkConnectChangedReceiver;
    private HashMap<String, WifiDeviceInfo> mScanDeviceInfoHashMap;
    private HashMap<String, WifiConfiguration> mWifiConfigurationHashMap;
    private WifiManager.WifiLock mWifiLock;
    private WifiManager mWifiManager;
    private String currentConnSSID = null;
    private boolean isConnected = false;
    private boolean isOpened = false;
    private boolean isHasScanWifiSucess = false;

    /* loaded from: classes.dex */
    interface IwifiStateChangedCallback {
        void wifiStateChanged(int i);
    }

    public List<WifiDeviceInfo> getConfiguratedPrinter() {
        return null;
    }

    public static PrintWifiManager getInstance(Context context) {
        PrintWifiManager printWifiManager = mPHWifiManager;
        if (printWifiManager != null) {
            return printWifiManager;
        }
        PrintWifiManager printWifiManager2 = new PrintWifiManager(context);
        mPHWifiManager = printWifiManager2;
        return printWifiManager2;
    }

    /* loaded from: classes.dex */
    public class WifiDeviceInfo {
        private String bssid;
        private int cipherType;
        private boolean isConnected;
        private String ssid;

        public WifiDeviceInfo() {
        }

        public WifiDeviceInfo(boolean z, int i, String str, String str2) {
            this.isConnected = z;
            this.cipherType = i;
            this.ssid = str;
            this.bssid = str2;
        }

        public boolean isConnected() {
            return this.isConnected;
        }

        public int getCipherType() {
            return this.cipherType;
        }

        public String getSsid() {
            return this.ssid;
        }

        public String getBssid() {
            return this.bssid;
        }
    }

    private PrintWifiManager(Context context) {
        Context applicationContext = context.getApplicationContext();
        this.mContext = applicationContext;
        this.mWifiManager = (WifiManager) applicationContext.getSystemService("wifi");
        this.mScanDeviceInfoHashMap = new HashMap<>();
        this.mWifiConfigurationHashMap = new HashMap<>();
        databaseHelper = new DatabaseHelper(this.mContext);
    }

    public void init() {
        registerNetworkConnectChangeReceiver();
    }

    public void openWifi() {
        if (hasOpened() || !this.mWifiManager.setWifiEnabled(true)) {
            return;
        }
        try {
            Thread.sleep(1000L);
        } catch (InterruptedException e) {
            e.printStackTrace();
        } catch (Exception e2) {
            e2.printStackTrace();
        }
    }

    public void closeWifi() {
        if (hasOpened()) {
            this.mWifiManager.setWifiEnabled(false);
        }
    }

    public boolean hasOpened() {
        return this.mWifiManager.getWifiState() == 3;
    }

    public WifiInfo getConnectWifi() {
        return this.mWifiManager.getConnectionInfo();
    }

    public boolean isWifiConnected() {
        return ((ConnectivityManager) this.mContext.getSystemService("connectivity")).getNetworkInfo(1).isConnected();
    }

    private boolean startWifiScan() {
        boolean startScan = this.mWifiManager.startScan();
        if (startScan) {
            this.isHasScanWifiSucess = true;
        }
        return startScan;
    }

    public List<WifiDeviceInfo> getActiveWifiDevice() {
        if (this.mWifiManager.getWifiState() != 3) {
            return null;
        }
        if (!this.isHasScanWifiSucess && !startWifiScan()) {
            return null;
        }
        List<ScanResult> scanResults = this.mWifiManager.getScanResults();
        this.mScanDeviceInfoHashMap.clear();
        ArrayList arrayList = new ArrayList();
        WifiInfo connectionInfo = this.mWifiManager.getConnectionInfo();
        Log.d(TAG, "scanResults.size " + scanResults.size());
        for (ScanResult scanResult : scanResults) {
            WifiDeviceInfo wifiDeviceInfo = new WifiDeviceInfo();
            wifiDeviceInfo.bssid = scanResult.BSSID;
            wifiDeviceInfo.ssid = scanResult.SSID;
            wifiDeviceInfo.cipherType = getSecurity(scanResult);
            if (connectionInfo.getSupplicantState() != SupplicantState.COMPLETED || connectionInfo.getSSID() == null) {
                wifiDeviceInfo.isConnected = false;
            } else {
                wifiDeviceInfo.isConnected = connectionInfo.getSSID().equals("\"" + wifiDeviceInfo.ssid + "\"");
            }
            arrayList.add(wifiDeviceInfo);
            this.mScanDeviceInfoHashMap.put(scanResult.SSID, wifiDeviceInfo);
        }
        return arrayList;
    }

    public HashMap<String, WifiDeviceInfo> getmScanDeviceInfoHashMap() {
        return this.mScanDeviceInfoHashMap;
    }

    private int getSecurity(ScanResult scanResult) {
        if (scanResult.capabilities.contains("WEP")) {
            return 1;
        }
        if (scanResult.capabilities.contains("PSK")) {
            return 2;
        }
        return scanResult.capabilities.contains("EAP") ? 3 : 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public WifiConfiguration createWifiInfo(String str, String str2, int i) {
        WifiConfiguration wifiConfiguration = new WifiConfiguration();
        wifiConfiguration.allowedAuthAlgorithms.clear();
        wifiConfiguration.allowedGroupCiphers.clear();
        wifiConfiguration.allowedKeyManagement.clear();
        wifiConfiguration.allowedPairwiseCiphers.clear();
        wifiConfiguration.allowedProtocols.clear();
        wifiConfiguration.SSID = "\"" + str + "\"";
        if (i == 0) {
            wifiConfiguration.hiddenSSID = true;
            wifiConfiguration.allowedKeyManagement.set(0);
        } else if (i == 1) {
            wifiConfiguration.hiddenSSID = true;
            wifiConfiguration.wepKeys[0] = "\"" + str2 + "\"";
            wifiConfiguration.allowedAuthAlgorithms.set(0);
            wifiConfiguration.allowedAuthAlgorithms.set(1);
            wifiConfiguration.allowedGroupCiphers.set(3);
            wifiConfiguration.allowedGroupCiphers.set(2);
            wifiConfiguration.allowedGroupCiphers.set(0);
            wifiConfiguration.allowedGroupCiphers.set(1);
            wifiConfiguration.allowedKeyManagement.set(0);
            wifiConfiguration.wepTxKeyIndex = 0;
        } else {
            if (i != 2) {
                return null;
            }
            wifiConfiguration.SSID = "\"" + str + "\"";
            wifiConfiguration.preSharedKey = "\"" + str2 + "\"";
            wifiConfiguration.hiddenSSID = true;
            wifiConfiguration.status = 2;
        }
        return wifiConfiguration;
    }

    public List<WifiDeviceInfo> getConfiguratedWifi() {
        List<WifiConfiguration> configuredNetworks = this.mWifiManager.getConfiguredNetworks();
        ArrayList arrayList = new ArrayList();
        this.mWifiConfigurationHashMap.clear();
        for (WifiConfiguration wifiConfiguration : configuredNetworks) {
            arrayList.add(new WifiDeviceInfo(false, 0, wifiConfiguration.SSID, wifiConfiguration.BSSID));
            this.mWifiConfigurationHashMap.put(wifiConfiguration.SSID, wifiConfiguration);
        }
        return arrayList;
    }

    public int connectPrinterWifi(String str, String str2) {
        Log.e(TAG, "connectPrinterWifi start...");
        if (str == null || str.equals("")) {
            return 3;
        }
        if (this.mWifiManager.getWifiState() != 3) {
            return 2;
        }
        if (this.mWifiManager.getConnectionInfo() != null) {
            String str3 = "\"" + str + "\"";
            if (isWifiConnected() && str3.equals(this.mWifiManager.getConnectionInfo().getSSID())) {
                return 4;
            }
            WifiManager wifiManager = this.mWifiManager;
            wifiManager.disableNetwork(wifiManager.getConnectionInfo().getNetworkId());
            this.mWifiManager.disconnect();
        }
        try {
            Thread.sleep(1000L);
        } catch (Exception unused) {
        }
        getConfiguratedWifi();
        if (this.mScanDeviceInfoHashMap.get(str) != null && this.mScanDeviceInfoHashMap.get(str).getCipherType() == 0) {
            if (this.mWifiConfigurationHashMap.containsKey("\"" + str + "\"") && (str2 == null || str2.equals("") || str2.equals("null"))) {
                WifiManager wifiManager2 = this.mWifiManager;
                HashMap<String, WifiConfiguration> hashMap = this.mWifiConfigurationHashMap;
                StringBuilder sb = new StringBuilder("\"");
                sb.append(str);
                sb.append("\"");
                return wifiManager2.enableNetwork(hashMap.get(sb.toString()).networkId, true) ? 0 : 2;
            }
        }
        if (this.mWifiConfigurationHashMap.containsKey("\"" + str + "\"")) {
            this.mWifiManager.removeNetwork(this.mWifiConfigurationHashMap.get("\"" + str + "\"").networkId);
            Log.i(TAG, "removeNetwork SSID " + str);
        }
        Log.i(TAG, "connectConfigNetwork SSID " + str);
        if (connectConfigNetwork(str, str2)) {
            return 0;
        }
        if (!this.mWifiConfigurationHashMap.containsKey("\"" + str + "\"")) {
            return 2;
        }
        getConfiguratedWifi();
        WifiConfiguration wifiConfiguration = this.mWifiConfigurationHashMap.get("\"" + str + "\"");
        return (wifiConfiguration != null && this.mWifiManager.enableNetwork(wifiConfiguration.networkId, true)) ? 0 : 2;
    }

    private boolean connectConfigNetwork(String str, String str2) {
        int i;
        if (this.mScanDeviceInfoHashMap.get(str) != null) {
            i = this.mScanDeviceInfoHashMap.get(str).getCipherType();
        } else {
            i = (str2 == null || str2.equals("") || str2.equals("null")) ? 0 : 1;
        }
        WifiConfiguration createWifiInfo = createWifiInfo(str, str2, i);
        if (createWifiInfo == null) {
            Log.e(TAG, "wificonfiguration is null, method createWifiInfo err");
            return false;
        }
        int addNetwork = this.mWifiManager.addNetwork(createWifiInfo);
        if (addNetwork == -1) {
            List<WifiConfiguration> configuredNetworks = this.mWifiManager.getConfiguredNetworks();
            String str3 = "\"" + str + "\"";
            if (configuredNetworks != null) {
                for (WifiConfiguration wifiConfiguration : configuredNetworks) {
                    if (str3.equals(wifiConfiguration.SSID)) {
                        addNetwork = wifiConfiguration.networkId;
                    }
                }
            }
        }
        if (addNetwork == -1) {
            return false;
        }
        getConfiguratedWifi();
        boolean enableNetwork = this.mWifiManager.enableNetwork(addNetwork, true);
        Log.d(TAG, "start connect ,isSuccess is " + enableNetwork);
        if (!enableNetwork) {
            return false;
        }
        this.currentConnSSID = str;
        return true;
    }

    private void connectTimerConfigNetwork(final String str, final String str2) {
        Timer timer = new Timer();
        this.mConnTimer = timer;
        timer.schedule(new TimerTask() { // from class: com.asdc.fushi.print.PrintWifiManager.1
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                int i;
                PrintWifiManager.this.mWifiManager.removeNetwork(((WifiConfiguration) PrintWifiManager.this.mWifiConfigurationHashMap.get("\"" + str + "\"")).networkId);
                if (PrintWifiManager.this.mScanDeviceInfoHashMap.get(str) != null) {
                    i = ((WifiDeviceInfo) PrintWifiManager.this.mScanDeviceInfoHashMap.get(str)).getCipherType();
                } else {
                    String str3 = str2;
                    i = (str3 == null || str3.equals("") || str2.equals("null")) ? 0 : 1;
                }
                int addNetwork = PrintWifiManager.this.mWifiManager.addNetwork(PrintWifiManager.this.createWifiInfo(str, str2, i));
                PrintWifiManager.this.getConfiguratedWifi();
                boolean enableNetwork = PrintWifiManager.this.mWifiManager.enableNetwork(addNetwork, true);
                Log.d(PrintWifiManager.TAG, "start connect ,isSuccess is " + enableNetwork);
                PrintWifiManager.this.currentConnSSID = str;
            }
        }, DNSConstants.CLOSE_TIMEOUT);
    }

    private void cancleConnTimer() {
        Timer timer = this.mConnTimer;
        if (timer != null) {
            timer.cancel();
        }
    }

    private void creatWifiLock() {
        this.mWifiLock = this.mWifiManager.createWifiLock("WIFI_LOCK");
    }

    private void acquireWifiLock() {
        WifiManager.WifiLock wifiLock = this.mWifiLock;
        if (wifiLock == null || !wifiLock.isHeld()) {
            return;
        }
        this.mWifiLock.acquire();
    }

    public void disconnectWifi() {
        WifiManager wifiManager = this.mWifiManager;
        wifiManager.removeNetwork(wifiManager.getConnectionInfo().getNetworkId());
        this.mWifiManager.disconnect();
    }

    private void registerNetworkConnectChangeReceiver() {
        if (hasRigisterBroadcast) {
            return;
        }
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.net.wifi.STATE_CHANGE");
        intentFilter.addAction("android.net.wifi.WIFI_STATE_CHANGED");
        NetworkConnectChangedReceiver networkConnectChangedReceiver = new NetworkConnectChangedReceiver();
        this.mNetworkConnectChangedReceiver = networkConnectChangedReceiver;
        this.mContext.registerReceiver(networkConnectChangedReceiver, intentFilter);
        hasRigisterBroadcast = true;
    }

    public void unregisterReceiver() {
        if (hasRigisterBroadcast) {
            NetworkConnectChangedReceiver networkConnectChangedReceiver = this.mNetworkConnectChangedReceiver;
            if (networkConnectChangedReceiver != null) {
                this.mContext.unregisterReceiver(networkConnectChangedReceiver);
            }
            hasRigisterBroadcast = false;
        }
    }

    /* loaded from: classes.dex */
    public class NetworkConnectChangedReceiver extends BroadcastReceiver {
        public NetworkConnectChangedReceiver() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            try {
                if (intent.getAction() == null) {
                    return;
                }
                if (intent.getAction().equals("android.net.wifi.STATE_CHANGE")) {
                    NetworkInfo networkInfo = (NetworkInfo) intent.getParcelableExtra("networkInfo");
                    Log.d(PrintWifiManager.TAG, "WifiManager NETWORK_STATE_CHANGED_ACTION");
                    if (networkInfo.getType() != 1) {
                        return;
                    }
                    if (NetworkInfo.State.DISCONNECTED.equals(networkInfo.getState())) {
                        Log.d(PrintWifiManager.TAG, "======================has get network state changed===================DISCONNECTED");
                        PrintWifiManager printWifiManager = PrintWifiManager.this;
                        printWifiManager.cancelTimer(printWifiManager.disconnectTimer);
                        PrintWifiManager.this.startDisconnectTimer();
                        return;
                    }
                    if (networkInfo.getState().equals(NetworkInfo.State.CONNECTED)) {
                        Log.d(PrintWifiManager.TAG, "======================has get network state changed===================CONNECTED");
                        if (!PrintWifiManager.this.mWifiManager.getConnectionInfo().getSupplicantState().name().equals("COMPLETED")) {
                            Log.d(PrintWifiManager.TAG, "wifiInfo.getSupplicantState().name() = COMPLETED");
                            return;
                        }
                        PrintWifiManager printWifiManager2 = PrintWifiManager.this;
                        printWifiManager2.cancelTimer(printWifiManager2.connectTimer);
                        PrintWifiManager.this.startConnectTimer();
                        return;
                    }
                    return;
                }
                if (intent.getAction().equals("android.net.wifi.WIFI_STATE_CHANGED")) {
                    Log.d(PrintWifiManager.TAG, "WifiManager WIFI_STATE_CHANGED_ACTION");
                    int intExtra = intent.getIntExtra("wifi_state", 1);
                    if (intExtra == 1) {
                        if (PrintWifiManager.this.isOpened) {
                            PrintWifiManager.this.isOpened = false;
                            Log.d(PrintWifiManager.TAG, "net state changed: ：closed");
                            return;
                        }
                        return;
                    }
                    if (intExtra != 3 || PrintWifiManager.this.isOpened) {
                        return;
                    }
                    PrintWifiManager.this.isOpened = true;
                    Log.d(PrintWifiManager.TAG, "net state changed: ：opened");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startDisconnectTimer() {
        this.disconnectTimer = new Timer();
        this.disconnectTimer.schedule(new TimerTask() { // from class: com.asdc.fushi.print.PrintWifiManager.2
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                Log.d(PrintWifiManager.TAG, "wifi disconnected");
                PHPrinterManager.getInstance(PrintWifiManager.this.mContext).isConnecting = false;
                EventBus.getDefault().postSticky(new PrinterMessage(PrinterMessage.Type.WIFI_DISCONNECT, "", null, null));
            }
        }, 2000L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void cancelTimer(Timer timer) {
        if (timer != null) {
            timer.cancel();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startConnectTimer() {
        this.connectTimer = new Timer();
        this.connectTimer.schedule(new TimerTask() { // from class: com.asdc.fushi.print.PrintWifiManager.3
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                WifiInfo connectionInfo = PrintWifiManager.this.mWifiManager.getConnectionInfo();
                Log.d(PrintWifiManager.TAG, " connected to " + connectionInfo.getSSID() + ",send message by eventbus");
                EventBus.getDefault().postSticky(new PrinterMessage(PrinterMessage.Type.WIFI_CONNECT, "", null, null));
            }
        }, 2000L);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes.dex */
    public class DatabaseHelper extends SQLiteOpenHelper {
        private static final String CREATE_PRINTER_DB = "create table if not exists printer_manager_db(ssid varchar primary key,pwd text)";
        private static final String name = "printer_manager_db";
        private static final int version = 2;

        @Override // android.database.sqlite.SQLiteOpenHelper
        public void onUpgrade(SQLiteDatabase sQLiteDatabase, int i, int i2) {
        }

        public DatabaseHelper(Context context) {
            super(context, name, (SQLiteDatabase.CursorFactory) null, 2);
        }

        public DatabaseHelper(Context context, String str, SQLiteDatabase.CursorFactory cursorFactory, int i, DatabaseErrorHandler databaseErrorHandler) {
            super(context, str, cursorFactory, i, databaseErrorHandler);
        }

        @Override // android.database.sqlite.SQLiteOpenHelper
        public void onCreate(SQLiteDatabase sQLiteDatabase) {
            sQLiteDatabase.execSQL(CREATE_PRINTER_DB);
        }
    }

    public synchronized HashMap<String, String> getSavedPrinter() {
        HashMap<String, String> hashMap;
        SQLiteDatabase readableDatabase = databaseHelper.getReadableDatabase();
        hashMap = new HashMap<>();
        Cursor query = readableDatabase.query("printer_manager_db", null, null, null, null, null, null);
        int count = query.getCount();
        Log.d(TAG, count + "....................................................");
        if (query.moveToFirst()) {
            for (int i = 0; i < query.getCount(); i++) {
                int columnIndex = query.getColumnIndex("ssid");
                if (columnIndex >= 0) {
                    String string = query.getString(columnIndex);
                    int columnIndex2 = query.getColumnIndex("pwd");
                    if (columnIndex2 >= 0) {
                        String string2 = query.getString(columnIndex2);
                        Log.d(TAG, "cursor ,SSID: " + string + "index of " + i);
                        hashMap.put(string, string2);
                        query.moveToNext();
                    }
                }
            }
        }
        query.close();
        readableDatabase.close();
        return hashMap;
    }

    public synchronized boolean searchPrinter(String str, String str2) {
        boolean z;
        SQLiteDatabase writableDatabase = databaseHelper.getWritableDatabase();
        Cursor rawQuery = writableDatabase.rawQuery("select * from printer_manager_db where ssid = ? and pwd = ?", new String[]{str, str2});
        int count = rawQuery.getCount();
        rawQuery.close();
        z = count > 0;
        writableDatabase.close();
        return z;
    }

    public synchronized void savePrinter(String str, String str2) {
        SQLiteDatabase writableDatabase = databaseHelper.getWritableDatabase();
        Cursor rawQuery = writableDatabase.rawQuery("select * from printer_manager_db where ssid = ?", new String[]{str});
        int count = rawQuery.getCount();
        rawQuery.close();
        if (count > 0) {
            update(str, str2);
        } else {
            ContentValues contentValues = new ContentValues();
            contentValues.put("ssid", str);
            contentValues.put("pwd", str2);
            writableDatabase.insert("printer_manager_db", null, contentValues);
        }
        writableDatabase.close();
    }

    public synchronized void cleanPrinter() {
        SQLiteDatabase writableDatabase = databaseHelper.getWritableDatabase();
        writableDatabase.delete("printer_manager_db", null, null);
        writableDatabase.close();
    }

    public static synchronized void deletePrinter(String str) {
        synchronized (PrintWifiManager.class) {
            SQLiteDatabase writableDatabase = databaseHelper.getWritableDatabase();
            writableDatabase.delete("printer_manager_db", "ssid=?", new String[]{str});
            writableDatabase.close();
        }
    }

    public synchronized void update(String str, String str2) {
        SQLiteDatabase writableDatabase = databaseHelper.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("ssid", str);
        contentValues.put("pwd", str2);
        writableDatabase.update("printer_manager_db", contentValues, "ssid=?", new String[]{str});
        writableDatabase.close();
    }
}
