package com.hiti.utility.mdns;

import android.app.Activity;
import android.content.Context;
import android.net.wifi.WifiManager;
import android.os.AsyncTask;
import android.os.Message;
import android.text.TextUtils;
import androidx.core.content.ContextCompat;
import com.hiti.printerprotocol.MSGHandler;
import com.hiti.printerprotocol.request.HitiPPR_GetAllSetting;
import com.hiti.utility.LogManager;
import com.hiti.utility.mdns.IMdns;
import com.hiti.utility.wifi.WifiSetting;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Timer;
import java.util.TimerTask;

/* loaded from: classes.dex */
public class DeviceScan {
    LogManager LOG;
    private ArrayList<PrinterInfo> mPrinterInfo;
    private Context m_context;
    private ReleasePrinter m_ReleasePrinter = null;
    private DiscoverPrinter m_DiscoverPrinter = null;
    WifiManager wifi = null;
    String TAG = "DeviceScan";
    boolean mbStop = false;
    IMdns.IScan mListener = null;
    HitiPPR_GetAllSetting mGetAllSetting = null;
    TimeOutTask m_TimeOutTask = null;
    Timer m_TimeOutTimer = null;
    int TIME_OUT = 5000;

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public enum Type {
        Scan,
        Stop
    }

    public DeviceScan(Context context) {
        this.mPrinterInfo = null;
        this.LOG = null;
        this.m_context = context;
        this.LOG = new LogManager(0);
        this.mPrinterInfo = new ArrayList<>();
    }

    public void setTimeout(int i) {
        if (i > 0) {
            this.TIME_OUT = i;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean HaveListener() {
        return this.mListener != null;
    }

    public void setListener(IMdns.IScan iScan) {
        this.mListener = iScan;
    }

    public void stop() {
        stopTimerOut();
        this.mbStop = true;
        ReleasePrinter releasePrinter = this.m_ReleasePrinter;
        if (releasePrinter != null) {
            releasePrinter.cancel(true);
        }
        releaseDevice(Type.Stop);
    }

    public void scan() {
        mdns();
    }

    public void selectItem(int i) {
        stop();
        if (wifiCheck()) {
            getDeviceInfo(i);
        }
    }

    private void mdns() {
        if (wifiCheck()) {
            if (!this.mPrinterInfo.isEmpty()) {
                this.mPrinterInfo.clear();
            }
            this.mbStop = false;
            releaseDevice(Type.Scan);
        }
    }

    boolean addItem(PrinterInfo printerInfo) {
        int i;
        Iterator<PrinterInfo> it = this.mPrinterInfo.iterator();
        while (true) {
            if (!it.hasNext()) {
                i = -1;
                break;
            }
            PrinterInfo next = it.next();
            if (next.m_IP.equals(printerInfo.m_IP)) {
                i = this.mPrinterInfo.indexOf(next);
                break;
            }
        }
        if (i != -1) {
            this.mPrinterInfo.set(i, printerInfo);
            return false;
        }
        this.mPrinterInfo.add(printerInfo);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void scanPrinter() {
        this.LOG.e(this.TAG, "scanPrinter");
        DiscoverPrinter discoverPrinter = this.m_DiscoverPrinter;
        if (discoverPrinter == null || discoverPrinter.getStatus() == AsyncTask.Status.FINISHED) {
            DiscoverPrinter discoverPrinter2 = new DiscoverPrinter(this.m_context, this.wifi);
            this.m_DiscoverPrinter = discoverPrinter2;
            discoverPrinter2.setListener(new IMdns.IDiscovery() { // from class: com.hiti.utility.mdns.DeviceScan.1
                @Override // com.hiti.utility.mdns.IMdns.IDiscovery
                public void discoveryDone(boolean z) {
                    if (z) {
                        return;
                    }
                    DeviceScan deviceScan = DeviceScan.this;
                    deviceScan.startTimerOut(deviceScan.TIME_OUT);
                }

                @Override // com.hiti.utility.mdns.IMdns.IDiscovery
                public void updateDeviceDetected(PrinterInfo printerInfo) {
                    DeviceScan.this.stopTimerOut();
                    if (DeviceScan.this.mbStop || printerInfo.str_ssid.isEmpty() || !DeviceScan.this.addItem(printerInfo)) {
                        return;
                    }
                    String str = printerInfo.str_usb_PID;
                    String str2 = printerInfo.str_ssid;
                    DeviceScan.this.LOG.d(DeviceScan.this.TAG, "updateDeviceDetected " + str2 + "] ip: " + printerInfo.m_IP);
                    DeviceScan.this.updatedItem(printerInfo.f9id, str, str2);
                }

                @Override // com.hiti.utility.mdns.IMdns.IDiscovery
                public void apDeviceDetected(PrinterInfo printerInfo) {
                    if (DeviceScan.this.mbStop) {
                        return;
                    }
                    DeviceScan.this.stop();
                    DeviceScan.this.LOG.d(DeviceScan.this.TAG, "apDeviceDetected");
                    DeviceScan.this.addItem(printerInfo);
                    DeviceScan.this.getDeviceInfo(printerInfo.f9id);
                }
            });
            this.m_DiscoverPrinter.execute(new String[0]);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getDeviceInfo(int i) {
        if (i >= this.mPrinterInfo.size()) {
            showProgress(false);
            if (HaveListener()) {
                this.mListener.showError(IMdns.Connect.needReScan, "");
                return;
            }
            return;
        }
        Iterator<PrinterInfo> it = this.mPrinterInfo.iterator();
        while (it.hasNext()) {
            PrinterInfo next = it.next();
            this.LOG.v(this.TAG, "item[" + next.f9id + "] ssid: " + next.str_ssid + " ip:" + next.m_IP);
        }
        String str = this.mPrinterInfo.get(i).m_IP;
        int i2 = this.mPrinterInfo.get(i).m_Port;
        String str2 = this.mPrinterInfo.get(i).str_ssid;
        IMdns.Type type = this.mPrinterInfo.get(i).str_conn.equals("AP") ? IMdns.Type.AP : IMdns.Type.Infra;
        this.LOG.i(this.TAG, "getDeviceInfo[" + i + "] " + str2);
        if (type == IMdns.Type.AP) {
            deviceConnected(str2, str, i2, type);
        } else {
            connectPrinter(str, i2);
        }
    }

    private void releaseDevice(Type type) {
        if (type == Type.Scan) {
            showProgress(true);
        }
        try {
            ReleasePrinter releasePrinter = this.m_ReleasePrinter;
            if (releasePrinter == null || releasePrinter.getStatus() == AsyncTask.Status.FINISHED || this.m_ReleasePrinter.isCancelled()) {
                ReleasePrinter releasePrinter2 = new ReleasePrinter();
                this.m_ReleasePrinter = releasePrinter2;
                releasePrinter2.execute(type);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes.dex */
    public class ReleasePrinter extends AsyncTask<Type, String, Type> {
        @Override // android.os.AsyncTask
        public void onProgressUpdate(String... strArr) {
        }

        ReleasePrinter() {
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Type doInBackground(Type... typeArr) {
            DeviceScan.this.closeJMDNS();
            return typeArr[0];
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Type type) {
            if (!DeviceScan.this.mbStop && type == Type.Scan) {
                DeviceScan.this.scanPrinter();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void closeJMDNS() {
        this.LOG.d(this.TAG, "CloseJMDNS");
        DiscoverPrinter discoverPrinter = this.m_DiscoverPrinter;
        if (discoverPrinter != null) {
            if (!discoverPrinter.isCancelled() && this.m_DiscoverPrinter.getStatus() != AsyncTask.Status.FINISHED) {
                this.m_DiscoverPrinter.cancel(true);
            }
            this.m_DiscoverPrinter.stop(this.m_context);
            this.m_DiscoverPrinter = null;
        }
    }

    void updatedItem(final int i, final String str, final String str2) {
        ((Activity) this.m_context).runOnUiThread(new Runnable() { // from class: com.hiti.utility.mdns.DeviceScan.2
            @Override // java.lang.Runnable
            public void run() {
                if (DeviceScan.this.HaveListener()) {
                    DeviceScan.this.mListener.updatedItem(i, str, str2);
                }
            }
        });
    }

    void deviceConnected(final String str, final String str2, final int i, final IMdns.Type type) {
        this.LOG.i(this.TAG, "deviceConnected SSID: " + str + " IP:" + str2);
        ((Activity) this.m_context).runOnUiThread(new Runnable() { // from class: com.hiti.utility.mdns.DeviceScan.3
            @Override // java.lang.Runnable
            public void run() {
                if (DeviceScan.this.HaveListener()) {
                    DeviceScan.this.mListener.deviceConnected(str, str2, i, type);
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showProgress(final boolean z) {
        if (HaveListener()) {
            ((Activity) this.m_context).runOnUiThread(new Runnable() { // from class: com.hiti.utility.mdns.DeviceScan.4
                @Override // java.lang.Runnable
                public void run() {
                    if (DeviceScan.this.HaveListener()) {
                        DeviceScan.this.mListener.showProgressBar(z);
                    }
                }
            });
        }
    }

    private void connectPrinter(String str, int i) {
        showProgress(true);
        HitiPPR_GetAllSetting hitiPPR_GetAllSetting = this.mGetAllSetting;
        if (hitiPPR_GetAllSetting != null) {
            hitiPPR_GetAllSetting.Stop();
        }
        HitiPPR_GetAllSetting hitiPPR_GetAllSetting2 = new HitiPPR_GetAllSetting(this.m_context, str, i, new SettingHandler());
        this.mGetAllSetting = hitiPPR_GetAllSetting2;
        hitiPPR_GetAllSetting2.start();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes.dex */
    public class SettingHandler extends MSGHandler {
        SettingHandler() {
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            DeviceScan.this.showProgress(false);
            int i = message.what;
            if (i == 312) {
                if (DeviceScan.this.HaveListener()) {
                    DeviceScan.this.mListener.showError(IMdns.Connect.Timeout, message.getData().getString(MSGHandler.MSG));
                    return;
                }
                return;
            }
            if (i != 338) {
                if (i != 339) {
                    return;
                }
                String string = message.getData().getString(MSGHandler.MSG);
                if (DeviceScan.this.HaveListener()) {
                    DeviceScan.this.mListener.showError(IMdns.Connect.Error, string);
                    return;
                }
                return;
            }
            if (DeviceScan.this.mGetAllSetting != null) {
                String GetAttrSecurityKey = DeviceScan.this.mGetAllSetting.GetAttrSecurityKey();
                String GetAttrSSID = DeviceScan.this.mGetAllSetting.GetAttrSSID();
                String ip = DeviceScan.this.mGetAllSetting.getIP();
                int port = DeviceScan.this.mGetAllSetting.getPort();
                DeviceScan.this.mGetAllSetting.Stop();
                DeviceScan.this.LOG.e(DeviceScan.this.TAG, "REQUEST_SETTING_ITEM_ALL password: " + GetAttrSecurityKey);
                if (!TextUtils.isEmpty(GetAttrSecurityKey)) {
                    DeviceScan.this.mListener.getDevicePassword(GetAttrSSID, GetAttrSecurityKey, ip, port);
                } else {
                    DeviceScan.this.deviceConnected(GetAttrSSID, ip, port, IMdns.Type.Infra);
                }
            }
        }
    }

    /* loaded from: classes.dex */
    public class TimeOutTask extends TimerTask {
        public TimeOutTask() {
        }

        @Override // java.util.TimerTask, java.lang.Runnable
        public void run() {
            DeviceScan.this.LOG.d(DeviceScan.this.TAG, "TimeOutTask");
            if (DeviceScan.this.mbStop) {
                return;
            }
            DeviceScan.this.scanTimeout();
            DeviceScan.this.stopTimerOut();
            DeviceScan.this.closeJMDNS();
        }
    }

    void startTimerOut(int i) {
        this.LOG.d(this.TAG, "startTimerOut");
        if (i == 0) {
            i = this.TIME_OUT;
        }
        this.m_TimeOutTimer = new Timer(true);
        TimeOutTask timeOutTask = new TimeOutTask();
        this.m_TimeOutTask = timeOutTask;
        this.m_TimeOutTimer.schedule(timeOutTask, i);
    }

    public void stopTimerOut() {
        showProgress(false);
        this.LOG.d(this.TAG, "StopTimerOut");
        Timer timer = this.m_TimeOutTimer;
        if (timer != null) {
            timer.cancel();
            this.m_TimeOutTimer = null;
        }
        TimeOutTask timeOutTask = this.m_TimeOutTask;
        if (timeOutTask != null) {
            timeOutTask.cancel();
            this.m_TimeOutTask = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void scanTimeout() {
        showProgress(false);
        ((Activity) this.m_context).runOnUiThread(new Runnable() { // from class: com.hiti.utility.mdns.DeviceScan.5
            @Override // java.lang.Runnable
            public void run() {
                if (DeviceScan.this.HaveListener()) {
                    DeviceScan.this.mListener.showError(IMdns.Connect.Timeout, "");
                }
            }
        });
    }

    private void disconnect() {
        showProgress(false);
        if (HaveListener()) {
            this.mListener.showError(IMdns.Connect.NoWifi, "");
        }
    }

    boolean wifiCheck() {
        boolean z = ContextCompat.checkSelfPermission(this.m_context, "android.permission.ACCESS_WIFI_STATE") == 0;
        if (!WifiSetting.IsWifiConnected(this.m_context)) {
            z = false;
        }
        if (this.wifi == null) {
            this.wifi = (WifiManager) this.m_context.getSystemService("wifi");
        }
        boolean z2 = this.wifi != null ? z : false;
        if (!z2) {
            disconnect();
        }
        return z2;
    }
}
