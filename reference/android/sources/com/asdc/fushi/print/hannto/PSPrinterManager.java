package com.asdc.fushi.print.hannto;

import android.app.Activity;
import android.content.Context;
import android.net.nsd.NsdServiceInfo;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import com.asdc.fushi.contans.PrinterMessage;
import com.asdc.fushi.print.hannto.model.PsPrinterInfo;
import com.asdc.fushi.print.hannto.model.PsPrinterJobInfo;
import com.asdc.fushi.print.hannto.model.PsPrinterPaperSize;
import com.asdc.fushi.print.hannto.model.PsPrinterRespone;
import com.asdc.fushi.print.hannto.model.PsPrinterRespone2;
import com.asdc.fushi.print.hannto.model.PsPrinterRibbonInfo;
import com.asdc.fushi.print.hannto.model.PsPrinterSleepTime;
import com.asdc.fushi.print.hannto.model.PsPrinterStatus;
import com.asdc.fushi.utils.StringUtil;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.hannto.avocado.lib.AvocadoManager;
import com.hannto.avocado.lib.ConnectWlanDeviceCallback;
import com.hannto.avocado.lib.RequestListener;
import com.hannto.avocado.lib.SendFileListener;
import com.hannto.avocado.lib.WlanDiscoverCallback;
import com.hannto.laser.HanntoError;
import de.greenrobot.event.EventBus;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class PSPrinterManager {
    private static final String TAG = "printermanager2";
    public static final int WIFI_MODE_AP = 0;
    public static final int WIFI_MODE_INFRA = 1;
    public static String fwName = "avocado_20240723_1.0.13_0042.rbn";
    public static String fwNamePro = "chia_20250928_1.0.15_0017.rbn";
    public static String fwNameRoll = "avocado_1.0.8_0045.rbn";
    private static int fwVersionNew = 42;
    private static int fwVersionNewPro = 17;
    public static String fwVersionRoll = "1.0.13_0042";
    public static boolean isNeedRollback = false;
    private static PSPrinterManager mPSPrinterManager;
    private String fwVersion;
    private NsdServiceInfo mService;
    private List<NsdServiceInfo> serviceInfoList;
    private List<String> serviceNameList;
    private boolean isInit = false;
    private boolean isGettingConnect = false;
    public boolean isConnecting = false;
    private boolean isGettingPrinterSetting = false;
    public boolean isDiscovering = false;
    private String paperSize = "";
    private Handler mHandler = new Handler(Looper.getMainLooper());
    private Runnable mRunnable = new Runnable() { // from class: com.asdc.fushi.print.hannto.PSPrinterManager.1
        @Override // java.lang.Runnable
        public void run() {
            try {
                Log.d(PSPrinterManager.TAG, "serviceInfoList size=" + PSPrinterManager.this.serviceInfoList.size());
                if (!PSPrinterManager.this.serviceInfoList.isEmpty()) {
                    if (PSPrinterManager.this.serviceInfoList.size() != 1) {
                        if (PSPrinterManager.this.serviceInfoList.size() > 0) {
                            EventBus.getDefault().postSticky(new PrinterMessage(PrinterMessage.Type.FIND_PRINTER_MORE, null, null, null));
                        }
                    } else {
                        EventBus.getDefault().postSticky(new PrinterMessage(PrinterMessage.Type.FIND_PRINTER_ONLY, null, null, null));
                        PSPrinterManager pSPrinterManager = PSPrinterManager.this;
                        pSPrinterManager.mService = (NsdServiceInfo) pSPrinterManager.serviceInfoList.get(0);
                        PSPrinterManager.this.connectWlanDevice();
                    }
                } else {
                    EventBus.getDefault().postSticky(new PrinterMessage(PrinterMessage.Type.FIND_PRINTER_NO, null, null, null));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    };

    /* loaded from: classes.dex */
    public interface BaseRequestListener {
        void onResponse(boolean z, String str);
    }

    /* loaded from: classes.dex */
    public interface DeviceInfoRequestListener {
        void onResponse(boolean z, PsPrinterInfo psPrinterInfo, String str);
    }

    /* loaded from: classes.dex */
    public interface DeviceStatusRequestListener {
        void onResponse(boolean z, PsPrinterStatus psPrinterStatus, String str);
    }

    /* loaded from: classes.dex */
    public interface JobInfoRequestListener {
        void onResponse(boolean z, PsPrinterJobInfo[] psPrinterJobInfoArr);
    }

    /* loaded from: classes.dex */
    public interface PaperSizeRequestListener {
        void onResponse(boolean z, PsPrinterPaperSize psPrinterPaperSize);
    }

    /* loaded from: classes.dex */
    public interface RibbonInfoRequestListener {
        void onResponse(boolean z, PsPrinterRibbonInfo psPrinterRibbonInfo);
    }

    /* loaded from: classes.dex */
    public interface SleepTimeRequestListener {
        void onResponse(boolean z, PsPrinterSleepTime psPrinterSleepTime);
    }

    public static PSPrinterManager getInstance() {
        if (mPSPrinterManager == null) {
            mPSPrinterManager = new PSPrinterManager();
        }
        return mPSPrinterManager;
    }

    private PSPrinterManager() {
    }

    public boolean isInit() {
        return this.isInit;
    }

    public List<NsdServiceInfo> getServiceInfoList() {
        return this.serviceInfoList;
    }

    public void setServiceInfoList(List<NsdServiceInfo> list) {
        this.serviceInfoList = list;
    }

    public NsdServiceInfo getNsdService() {
        return this.mService;
    }

    public void setNsdService(NsdServiceInfo nsdServiceInfo) {
        this.mService = nsdServiceInfo;
    }

    public void setFwVersion(String str) {
        this.fwVersion = str;
    }

    public void setPaperSize(String str) {
        this.paperSize = str;
    }

    public boolean isPaperSizeOK() {
        String str = this.paperSize;
        if (str != null) {
            return "3x3".equals(str) || "4x6".equals(this.paperSize);
        }
        return false;
    }

    public boolean isPaperSizeOK(String str) {
        String str2 = this.paperSize;
        return str2 != null && str2.equals(str);
    }

    public boolean isPaperSizeHalf() {
        return "3x3".equals(this.paperSize);
    }

    public void init(Activity activity) {
        this.serviceInfoList = new ArrayList();
        this.serviceNameList = new ArrayList();
        AvocadoManager.getInstance().initWlanDiscover(activity);
        Log.d(TAG, "initWlanDiscover");
        this.isInit = true;
    }

    public void discoverWlanDevice(Activity activity) {
        Log.d(TAG, "---connection-time----discoverWlanDevice ");
        List<NsdServiceInfo> list = this.serviceInfoList;
        if (list != null && list.size() > 0) {
            Log.d(TAG, "startWlanDiscover discoverWlanDevice serviceInfoList.size()=" + this.serviceInfoList.size());
            this.mHandler.post(this.mRunnable);
            return;
        }
        Log.d(TAG, "---connection-time----discoverWlanDevice isDiscovering=" + this.isDiscovering);
        if (this.isDiscovering) {
            Log.d(TAG, "---connection-time----discoverWlanDevice stopWlanDiscover isDiscovering=" + this.isDiscovering);
            try {
                AvocadoManager.getInstance().stopWlanDiscover();
            } catch (Exception e) {
                Log.d(TAG, "---connection-time----discoverWlanDevice stopWlanDiscover Exception=" + e.getMessage());
            }
            this.isDiscovering = false;
        }
        this.isDiscovering = true;
        List<NsdServiceInfo> list2 = this.serviceInfoList;
        if (list2 == null) {
            this.serviceInfoList = new ArrayList();
        } else {
            list2.clear();
        }
        List<String> list3 = this.serviceNameList;
        if (list3 == null) {
            this.serviceNameList = new ArrayList();
        } else {
            list3.clear();
        }
        Log.d(TAG, "startWlanDiscover");
        if (!this.isInit) {
            AvocadoManager.getInstance().initWlanDiscover(activity);
        }
        try {
            AvocadoManager.getInstance().startWlanDiscover(activity, new WlanDiscoverCallback() { // from class: com.asdc.fushi.print.hannto.PSPrinterManager.2
                @Override // com.hannto.avocado.lib.WlanDiscoverCallback
                public void onDiscoveryStarted() {
                    Log.d(PSPrinterManager.TAG, "startWlanDiscover Service discovery started");
                    PSPrinterManager.this.isDiscovering = true;
                }

                @Override // com.hannto.avocado.lib.WlanDiscoverCallback
                public void onServiceFound(NsdServiceInfo nsdServiceInfo) {
                    Log.d(PSPrinterManager.TAG, "Service Found");
                    Log.d(PSPrinterManager.TAG, "startWlanDiscover Service discovery success " + nsdServiceInfo);
                }

                @Override // com.hannto.avocado.lib.WlanDiscoverCallback
                public void onServiceLost(NsdServiceInfo nsdServiceInfo) {
                    Log.d(PSPrinterManager.TAG, "startWlanDiscover service lost: " + nsdServiceInfo);
                    if (PSPrinterManager.this.serviceNameList.contains(nsdServiceInfo.getServiceName())) {
                        for (NsdServiceInfo nsdServiceInfo2 : PSPrinterManager.this.serviceInfoList) {
                            if (nsdServiceInfo2.getServiceName().equals(nsdServiceInfo.getServiceName())) {
                                PSPrinterManager.this.serviceInfoList.remove(nsdServiceInfo2);
                            }
                        }
                        PSPrinterManager.this.serviceNameList.remove(nsdServiceInfo.getServiceName());
                    }
                    Log.d(PSPrinterManager.TAG, "Service Lost");
                }

                @Override // com.hannto.avocado.lib.WlanDiscoverCallback
                public void onDiscoveryStopped(String str) {
                    Log.d(PSPrinterManager.TAG, "startWlanDiscover Discovery stopped: " + str);
                }

                @Override // com.hannto.avocado.lib.WlanDiscoverCallback
                public void onStartDiscoveryFailed(String str, int i) {
                    Log.d(PSPrinterManager.TAG, "startWlanDiscover Discovery failed: Error code:" + i);
                    Log.d(PSPrinterManager.TAG, "Start Service discovery Failied");
                }

                @Override // com.hannto.avocado.lib.WlanDiscoverCallback
                public void onStopDiscoveryFailed(String str, int i) {
                    Log.d(PSPrinterManager.TAG, "startWlanDiscover Discovery failed: Error code:" + i);
                }

                @Override // com.hannto.avocado.lib.WlanDiscoverCallback
                public void onResolveFailed(NsdServiceInfo nsdServiceInfo, int i) {
                    Log.d(PSPrinterManager.TAG, "startWlanDiscover Resolve failed: " + i);
                }

                @Override // com.hannto.avocado.lib.WlanDiscoverCallback
                public void onServiceResolved(NsdServiceInfo nsdServiceInfo) {
                    Log.d(PSPrinterManager.TAG, "startWlanDiscover Resolve Succeeded. " + nsdServiceInfo);
                    Log.d(PSPrinterManager.TAG, "startWlanDiscover Resolve Succeeded. " + nsdServiceInfo.getServiceName());
                    if (!PSPrinterManager.this.serviceNameList.contains(nsdServiceInfo.getServiceName())) {
                        PSPrinterManager.this.serviceInfoList.add(nsdServiceInfo);
                        PSPrinterManager.this.serviceNameList.add(nsdServiceInfo.getServiceName());
                    }
                    if (PSPrinterManager.this.serviceInfoList.size() == 1) {
                        PSPrinterManager.this.mHandler.removeCallbacks(PSPrinterManager.this.mRunnable);
                        PSPrinterManager.this.mHandler.postDelayed(PSPrinterManager.this.mRunnable, 3000L);
                    } else if (PSPrinterManager.this.serviceInfoList.size() >= 2) {
                        PSPrinterManager.this.mHandler.removeCallbacks(PSPrinterManager.this.mRunnable);
                        EventBus.getDefault().postSticky(new PrinterMessage(PrinterMessage.Type.FIND_PRINTER_MORE, null, null, null));
                    }
                }
            });
        } catch (Exception e2) {
            Log.d(TAG, "---connection-time----discoverWlanDevice startWlanDiscover Exception=" + e2.getMessage());
        }
        this.mHandler.postDelayed(this.mRunnable, 3000L);
    }

    public void stopDiscoverBeforDestory() {
        Log.d(TAG, "stopDiscover");
        AvocadoManager.getInstance().stopWlanDiscover();
        this.isDiscovering = false;
    }

    public void connectWlanDevice() {
        Log.d(TAG, "connectWlanDevice");
        if (this.isGettingConnect) {
            Log.d(TAG, "connectWlanDevice isGettingConnect=" + this.isGettingConnect);
        } else {
            this.isGettingConnect = true;
            new Thread(new Runnable() { // from class: com.asdc.fushi.print.hannto.PSPrinterManager.3
                @Override // java.lang.Runnable
                public void run() {
                    AvocadoManager.getInstance().connectWlanDevice(PSPrinterManager.this.mService, new ConnectWlanDeviceCallback() { // from class: com.asdc.fushi.print.hannto.PSPrinterManager.3.1
                        @Override // com.hannto.avocado.lib.ConnectWlanDeviceCallback
                        public void onConnect(boolean z) {
                            Log.d(PSPrinterManager.TAG, "connectWlanDevice onConnect = " + z);
                            if (z) {
                                Log.d(PSPrinterManager.TAG, "连接设备服务成功");
                                return;
                            }
                            Log.d(PSPrinterManager.TAG, "连接设备服务失败");
                            PSPrinterManager.this.isConnecting = false;
                            PSPrinterManager.this.isGettingConnect = false;
                            EventBus.getDefault().postSticky(new PrinterMessage(PrinterMessage.Type.PRINTER_DISCONNECT, PSPrinterManager.this.mService.getServiceName(), null, null));
                        }

                        @Override // com.hannto.avocado.lib.ConnectWlanDeviceCallback
                        public void onChannelActive(boolean z) {
                            Log.d(PSPrinterManager.TAG, "connectWlanDevice onChannelActive = " + z);
                            PSPrinterManager.this.isGettingConnect = false;
                            if (z) {
                                Log.d(PSPrinterManager.TAG, "连接成功");
                                PSPrinterManager.this.isConnecting = true;
                                EventBus.getDefault().postSticky(new PrinterMessage(PrinterMessage.Type.PRINTER_CONNECT, PSPrinterManager.this.mService.getServiceName(), null, null));
                            } else {
                                Log.d(PSPrinterManager.TAG, "连接失败");
                                PSPrinterManager.this.isConnecting = false;
                                EventBus.getDefault().postSticky(new PrinterMessage(PrinterMessage.Type.PRINTER_DISCONNECT, PSPrinterManager.this.mService.getServiceName(), null, null));
                            }
                        }
                    });
                }
            }).start();
        }
    }

    public void disconnectWlan() {
        try {
            AvocadoManager.getInstance().disconnectWlanDevice();
        } catch (Exception e) {
            Log.d(TAG, "disconnectWlan " + e.getMessage());
        }
    }

    public void printJob(SendFileListener sendFileListener, String str, int i) {
        AvocadoManager.getInstance().createJob(str, i, "4x6", sendFileListener);
    }

    public void printJobForHalf(SendFileListener sendFileListener, String str, int i) {
        AvocadoManager.getInstance().createJob(str, i, "3x3", sendFileListener);
    }

    public void updateFw(SendFileListener sendFileListener, String str, int i) {
        AvocadoManager.getInstance().updateFw(str, sendFileListener);
    }

    public void getDeviceInfo(final DeviceInfoRequestListener deviceInfoRequestListener) {
        AvocadoManager.getInstance().getDeviceInfo(new RequestListener() { // from class: com.asdc.fushi.print.hannto.PSPrinterManager.4
            @Override // com.hannto.avocado.lib.RequestListener
            public void onResponse(boolean z, JSONObject jSONObject, HanntoError hanntoError) {
                Log.d(PSPrinterManager.TAG, "getDeviceInfo = " + jSONObject + ", isSuccess =" + z);
                if (z) {
                    try {
                        if (jSONObject.has("result")) {
                            PsPrinterRespone psPrinterRespone = (PsPrinterRespone) new Gson().fromJson(jSONObject.toString(), new TypeToken<PsPrinterRespone<PsPrinterInfo>>() { // from class: com.asdc.fushi.print.hannto.PSPrinterManager.4.1
                            }.getType());
                            if (psPrinterRespone.getResult() == null || ((PsPrinterInfo[]) psPrinterRespone.getResult()).length <= 0) {
                                return;
                            }
                            PsPrinterInfo psPrinterInfo = ((PsPrinterInfo[]) psPrinterRespone.getResult())[0];
                            PSPrinterManager.this.isGettingPrinterSetting = true;
                            deviceInfoRequestListener.onResponse(z, psPrinterInfo, null);
                            return;
                        }
                        return;
                    } catch (Exception e) {
                        Log.d(PSPrinterManager.TAG, "getDeviceInfo Exception: " + e.getMessage());
                        return;
                    }
                }
                Log.d(PSPrinterManager.TAG, "getDeviceInfo failed= " + hanntoError.getMessage());
                deviceInfoRequestListener.onResponse(z, null, hanntoError.getMessage());
            }
        });
    }

    public void getDeviceStatus(final DeviceStatusRequestListener deviceStatusRequestListener) {
        AvocadoManager.getInstance().getDeviceStatus(new RequestListener() { // from class: com.asdc.fushi.print.hannto.PSPrinterManager.5
            @Override // com.hannto.avocado.lib.RequestListener
            public void onResponse(boolean z, JSONObject jSONObject, HanntoError hanntoError) {
                Log.d(PSPrinterManager.TAG, "getDeviceStatus = " + jSONObject + ", isSuccess =" + z);
                if (z) {
                    try {
                        if (jSONObject.has("result")) {
                            PsPrinterRespone2 psPrinterRespone2 = (PsPrinterRespone2) new Gson().fromJson(jSONObject.toString(), new TypeToken<PsPrinterRespone2<PsPrinterStatus>>() { // from class: com.asdc.fushi.print.hannto.PSPrinterManager.5.1
                            }.getType());
                            if (psPrinterRespone2.getResult() != null) {
                                deviceStatusRequestListener.onResponse(z, (PsPrinterStatus) psPrinterRespone2.getResult(), null);
                                return;
                            }
                            return;
                        }
                        return;
                    } catch (Exception unused) {
                        Log.d(PSPrinterManager.TAG, "getDeviceStatus Exception");
                        return;
                    }
                }
                Log.d(PSPrinterManager.TAG, "getDeviceStatus = " + hanntoError.getMessage());
                deviceStatusRequestListener.onResponse(z, null, hanntoError.getMessage());
            }
        });
    }

    public void getJobInfo(ArrayList<Integer> arrayList, final JobInfoRequestListener jobInfoRequestListener) {
        AvocadoManager.getInstance().getJobInfos(arrayList, new RequestListener() { // from class: com.asdc.fushi.print.hannto.PSPrinterManager.6
            @Override // com.hannto.avocado.lib.RequestListener
            public void onResponse(boolean z, JSONObject jSONObject, HanntoError hanntoError) {
                Log.d(PSPrinterManager.TAG, "getJobInfo = " + jSONObject + ", isSuccess =" + z);
                if (z) {
                    try {
                        if (jSONObject.has("result")) {
                            PsPrinterRespone psPrinterRespone = (PsPrinterRespone) new Gson().fromJson(jSONObject.toString(), new TypeToken<PsPrinterRespone<PsPrinterJobInfo>>() { // from class: com.asdc.fushi.print.hannto.PSPrinterManager.6.1
                            }.getType());
                            if (psPrinterRespone.getResult() == null || ((PsPrinterJobInfo[]) psPrinterRespone.getResult()).length <= 0) {
                                return;
                            }
                            jobInfoRequestListener.onResponse(z, (PsPrinterJobInfo[]) psPrinterRespone.getResult());
                            return;
                        }
                        return;
                    } catch (Exception unused) {
                        Log.d(PSPrinterManager.TAG, "getJobInfo Exception");
                        return;
                    }
                }
                Log.d(PSPrinterManager.TAG, "getJobInfo = " + hanntoError.getMessage());
                jobInfoRequestListener.onResponse(z, null);
            }
        });
    }

    public void cancelJob(int i, final BaseRequestListener baseRequestListener) {
        AvocadoManager.getInstance().cancelJob(i, new RequestListener() { // from class: com.asdc.fushi.print.hannto.PSPrinterManager.7
            @Override // com.hannto.avocado.lib.RequestListener
            public void onResponse(boolean z, JSONObject jSONObject, HanntoError hanntoError) {
                Log.d(PSPrinterManager.TAG, "cancelJob = " + jSONObject + ", isSuccess =" + z);
                if (z) {
                    try {
                        if (jSONObject.has("result")) {
                            PsPrinterRespone psPrinterRespone = (PsPrinterRespone) new Gson().fromJson(jSONObject.toString(), new TypeToken<PsPrinterRespone<String>>() { // from class: com.asdc.fushi.print.hannto.PSPrinterManager.7.1
                            }.getType());
                            if (psPrinterRespone.getResult() == null || ((String[]) psPrinterRespone.getResult()).length <= 0) {
                                return;
                            }
                            baseRequestListener.onResponse(z, ((String[]) psPrinterRespone.getResult())[0]);
                            return;
                        }
                        return;
                    } catch (Exception unused) {
                        Log.d(PSPrinterManager.TAG, "cancelJob Exception");
                        return;
                    }
                }
                Log.d(PSPrinterManager.TAG, "cancelJob Exception = " + hanntoError.getMessage());
                baseRequestListener.onResponse(z, null);
            }
        });
    }

    public void resume(final BaseRequestListener baseRequestListener) {
        AvocadoManager.getInstance().resume(new RequestListener() { // from class: com.asdc.fushi.print.hannto.PSPrinterManager.8
            @Override // com.hannto.avocado.lib.RequestListener
            public void onResponse(boolean z, JSONObject jSONObject, HanntoError hanntoError) {
                Log.d(PSPrinterManager.TAG, "resume = " + jSONObject + ", isSuccess =" + z);
                if (z) {
                    try {
                        if (jSONObject.has("result")) {
                            PsPrinterRespone psPrinterRespone = (PsPrinterRespone) new Gson().fromJson(jSONObject.toString(), new TypeToken<PsPrinterRespone<String>>() { // from class: com.asdc.fushi.print.hannto.PSPrinterManager.8.1
                            }.getType());
                            if (psPrinterRespone.getResult() == null || ((String[]) psPrinterRespone.getResult()).length <= 0) {
                                return;
                            }
                            baseRequestListener.onResponse(z, ((String[]) psPrinterRespone.getResult())[0]);
                            return;
                        }
                        return;
                    } catch (Exception e) {
                        Log.d(PSPrinterManager.TAG, "resume Exception = " + e.getMessage());
                        return;
                    }
                }
                Log.d(PSPrinterManager.TAG, "resume = " + hanntoError.getMessage());
                baseRequestListener.onResponse(z, null);
            }
        });
    }

    public void cleanEng(final BaseRequestListener baseRequestListener) {
        AvocadoManager.getInstance().cleanEng(new RequestListener() { // from class: com.asdc.fushi.print.hannto.PSPrinterManager.9
            @Override // com.hannto.avocado.lib.RequestListener
            public void onResponse(boolean z, JSONObject jSONObject, HanntoError hanntoError) {
                Log.d(PSPrinterManager.TAG, "cleanEng = " + jSONObject + ", isSuccess =" + z);
                if (z) {
                    if (jSONObject.has("result")) {
                        PsPrinterRespone psPrinterRespone = (PsPrinterRespone) new Gson().fromJson(jSONObject.toString(), new TypeToken<PsPrinterRespone<String>>() { // from class: com.asdc.fushi.print.hannto.PSPrinterManager.9.1
                        }.getType());
                        if (psPrinterRespone.getResult() == null || ((String[]) psPrinterRespone.getResult()).length <= 0) {
                            return;
                        }
                        baseRequestListener.onResponse(z, ((String[]) psPrinterRespone.getResult())[0]);
                        return;
                    }
                    return;
                }
                Log.d(PSPrinterManager.TAG, "cleanEng = " + hanntoError.getMessage());
                baseRequestListener.onResponse(z, null);
            }
        });
    }

    public void setApPwd(String str, final BaseRequestListener baseRequestListener) {
        AvocadoManager.getInstance().setApPwd(str, new RequestListener() { // from class: com.asdc.fushi.print.hannto.PSPrinterManager.10
            @Override // com.hannto.avocado.lib.RequestListener
            public void onResponse(boolean z, JSONObject jSONObject, HanntoError hanntoError) {
                Log.d(PSPrinterManager.TAG, "setApPwd = " + jSONObject + ", isSuccess =" + z);
                if (z) {
                    if (jSONObject.has("result")) {
                        PsPrinterRespone psPrinterRespone = (PsPrinterRespone) new Gson().fromJson(jSONObject.toString(), new TypeToken<PsPrinterRespone<String>>() { // from class: com.asdc.fushi.print.hannto.PSPrinterManager.10.1
                        }.getType());
                        if (psPrinterRespone.getResult() == null || ((String[]) psPrinterRespone.getResult()).length <= 0) {
                            return;
                        }
                        baseRequestListener.onResponse(z, ((String[]) psPrinterRespone.getResult())[0]);
                        return;
                    }
                    return;
                }
                Log.d(PSPrinterManager.TAG, "setApPwd = " + hanntoError.getMessage());
                baseRequestListener.onResponse(z, null);
            }
        });
    }

    public void getApPwd(final BaseRequestListener baseRequestListener) {
        AvocadoManager.getInstance().getApPwd(new RequestListener() { // from class: com.asdc.fushi.print.hannto.PSPrinterManager.11
            @Override // com.hannto.avocado.lib.RequestListener
            public void onResponse(boolean z, JSONObject jSONObject, HanntoError hanntoError) {
                Log.d(PSPrinterManager.TAG, "getApPwd = " + jSONObject + ", isSuccess =" + z);
                if (z) {
                    if (jSONObject.has("result")) {
                        PsPrinterRespone psPrinterRespone = (PsPrinterRespone) new Gson().fromJson(jSONObject.toString(), new TypeToken<PsPrinterRespone<String>>() { // from class: com.asdc.fushi.print.hannto.PSPrinterManager.11.1
                        }.getType());
                        if (psPrinterRespone.getResult() == null || ((String[]) psPrinterRespone.getResult()).length <= 0) {
                            return;
                        }
                        baseRequestListener.onResponse(z, ((String[]) psPrinterRespone.getResult())[0]);
                        return;
                    }
                    return;
                }
                Log.d(PSPrinterManager.TAG, "getApPwd = " + hanntoError.getMessage());
                baseRequestListener.onResponse(z, null);
            }
        });
    }

    public void setSleepTime(int i, final BaseRequestListener baseRequestListener) {
        AvocadoManager.getInstance().setSleepTime(i, new RequestListener() { // from class: com.asdc.fushi.print.hannto.PSPrinterManager.12
            @Override // com.hannto.avocado.lib.RequestListener
            public void onResponse(boolean z, JSONObject jSONObject, HanntoError hanntoError) {
                Log.d(PSPrinterManager.TAG, "setSleepTime = " + jSONObject + ", isSuccess =" + z);
                if (z) {
                    if (jSONObject.has("result")) {
                        PsPrinterRespone psPrinterRespone = (PsPrinterRespone) new Gson().fromJson(jSONObject.toString(), new TypeToken<PsPrinterRespone<String>>() { // from class: com.asdc.fushi.print.hannto.PSPrinterManager.12.1
                        }.getType());
                        if (psPrinterRespone.getResult() == null || ((String[]) psPrinterRespone.getResult()).length <= 0) {
                            return;
                        }
                        baseRequestListener.onResponse(z, ((String[]) psPrinterRespone.getResult())[0]);
                        return;
                    }
                    return;
                }
                Log.d(PSPrinterManager.TAG, "setSleepTime = " + hanntoError.getMessage());
                baseRequestListener.onResponse(z, null);
            }
        });
    }

    public void getSleepTime(final SleepTimeRequestListener sleepTimeRequestListener) {
        AvocadoManager.getInstance().getSleepTime(new RequestListener() { // from class: com.asdc.fushi.print.hannto.PSPrinterManager.13
            @Override // com.hannto.avocado.lib.RequestListener
            public void onResponse(boolean z, JSONObject jSONObject, HanntoError hanntoError) {
                Log.d(PSPrinterManager.TAG, "getSleepTime = " + jSONObject + ", isSuccess =" + z);
                if (z) {
                    if (jSONObject.has("result")) {
                        PsPrinterRespone psPrinterRespone = (PsPrinterRespone) new Gson().fromJson(jSONObject.toString(), new TypeToken<PsPrinterRespone<PsPrinterSleepTime>>() { // from class: com.asdc.fushi.print.hannto.PSPrinterManager.13.1
                        }.getType());
                        if (psPrinterRespone.getResult() == null || ((PsPrinterSleepTime[]) psPrinterRespone.getResult()).length <= 0) {
                            return;
                        }
                        sleepTimeRequestListener.onResponse(z, ((PsPrinterSleepTime[]) psPrinterRespone.getResult())[0]);
                        return;
                    }
                    return;
                }
                Log.d(PSPrinterManager.TAG, "getSleepTime = " + hanntoError.getMessage());
                sleepTimeRequestListener.onResponse(z, null);
            }
        });
    }

    public void getMeidaSize(final PaperSizeRequestListener paperSizeRequestListener) {
        AvocadoManager.getInstance().getMeidaSize(new RequestListener() { // from class: com.asdc.fushi.print.hannto.PSPrinterManager.14
            @Override // com.hannto.avocado.lib.RequestListener
            public void onResponse(boolean z, JSONObject jSONObject, HanntoError hanntoError) {
                Log.d(PSPrinterManager.TAG, "getMeidaSize = " + jSONObject + ", isSuccess =" + z);
                if (z) {
                    if (jSONObject.has("result")) {
                        PsPrinterRespone psPrinterRespone = (PsPrinterRespone) new Gson().fromJson(jSONObject.toString(), new TypeToken<PsPrinterRespone<PsPrinterPaperSize>>() { // from class: com.asdc.fushi.print.hannto.PSPrinterManager.14.1
                        }.getType());
                        if (psPrinterRespone.getResult() == null || ((PsPrinterPaperSize[]) psPrinterRespone.getResult()).length <= 0) {
                            return;
                        }
                        paperSizeRequestListener.onResponse(z, ((PsPrinterPaperSize[]) psPrinterRespone.getResult())[0]);
                        return;
                    }
                    return;
                }
                Log.d(PSPrinterManager.TAG, "getMeidaSize = " + hanntoError.getMessage());
                paperSizeRequestListener.onResponse(z, null);
            }
        });
    }

    public void getRibbonInfo(final RibbonInfoRequestListener ribbonInfoRequestListener) {
        AvocadoManager.getInstance().getRibbonInfo(new RequestListener() { // from class: com.asdc.fushi.print.hannto.PSPrinterManager.15
            @Override // com.hannto.avocado.lib.RequestListener
            public void onResponse(boolean z, JSONObject jSONObject, HanntoError hanntoError) {
                JSONArray optJSONArray;
                Log.d(PSPrinterManager.TAG, "getRibbonInfo = " + jSONObject + ", isSuccess =" + z);
                if (z) {
                    if (jSONObject.has("result")) {
                        try {
                            JSONArray optJSONArray2 = jSONObject.optJSONArray("result");
                            if (optJSONArray2 != null && optJSONArray2.length() > 0) {
                                JSONObject jSONObject2 = optJSONArray2.getJSONObject(0);
                                if (jSONObject2.has("ribbon_info") && (optJSONArray = jSONObject2.optJSONArray("ribbon_info")) != null && optJSONArray.length() == 6) {
                                    PsPrinterRibbonInfo psPrinterRibbonInfo = new PsPrinterRibbonInfo();
                                    psPrinterRibbonInfo.setRibbonType(optJSONArray.optInt(0, -1));
                                    psPrinterRibbonInfo.setCardType(optJSONArray.optInt(1, -1));
                                    psPrinterRibbonInfo.setRibbonCnt(optJSONArray.optInt(2, -1));
                                    psPrinterRibbonInfo.setUid(optJSONArray.optString(3, ""));
                                    psPrinterRibbonInfo.setUuid(optJSONArray.optString(4, ""));
                                    psPrinterRibbonInfo.setRibbonPn(optJSONArray.optString(5, ""));
                                    ribbonInfoRequestListener.onResponse(z, psPrinterRibbonInfo);
                                    return;
                                }
                            }
                        } catch (Exception unused) {
                            Log.d(PSPrinterManager.TAG, "getRibbonInfo = " + hanntoError.getMessage());
                        }
                    }
                    ribbonInfoRequestListener.onResponse(z, null);
                    return;
                }
                Log.d(PSPrinterManager.TAG, "getRibbonInfo = " + hanntoError.getMessage());
                ribbonInfoRequestListener.onResponse(z, null);
            }
        });
    }

    public boolean isNeedUpdateFw(int i) {
        if (StringUtil.isEmpty(this.fwVersion)) {
            return false;
        }
        try {
            if (Pattern.matches("(?:\\d+\\.){2}\\d+_\\d{4}", this.fwVersion)) {
                String str = this.fwVersion;
                int parseInt = Integer.parseInt(str.substring(str.lastIndexOf("_") + 1));
                if (i == 2) {
                    if (parseInt < fwVersionNew) {
                        return true;
                    }
                } else if (parseInt < fwVersionNewPro) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public void updateFw(String str, SendFileListener sendFileListener) {
        AvocadoManager.getInstance().updateFw(str, sendFileListener);
    }

    public static void fileCopy(Context context, String str) {
        Log.d(TAG, "fileCopy start");
        String str2 = context.getCacheDir() + "/fw2/";
        File file = new File(str2);
        if (!file.exists()) {
            file.mkdirs();
        }
        try {
            InputStream open = context.getApplicationContext().getResources().getAssets().open(str);
            FileOutputStream fileOutputStream = new FileOutputStream(new File(str2 + str));
            byte[] bArr = new byte[4096];
            while (true) {
                int read = open.read(bArr);
                if (-1 == read) {
                    break;
                } else {
                    fileOutputStream.write(bArr, 0, read);
                }
            }
            open.close();
            fileOutputStream.close();
        } catch (IOException unused) {
            Log.e(TAG, "Error: Failed to copy files");
        }
        Log.d(TAG, "fileCopy finished");
    }

    public String getFwFilePath(Context context, String str) {
        return context.getCacheDir() + "/fw2/" + str;
    }
}
