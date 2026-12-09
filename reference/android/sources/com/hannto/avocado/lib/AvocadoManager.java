package com.hannto.avocado.lib;

import android.app.Activity;
import android.app.Application;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import com.clj.fastble.BleManager;
import com.clj.fastble.data.BleDevice;
import com.clj.fastble.scan.BleScanRuleConfig;
import com.hannto.avocado.lib.wlan.ApPwdBean;
import com.hannto.avocado.lib.wlan.F;
import com.hannto.avocado.lib.wlan.SleepTimeBean;
import com.hannto.avocado.lib.wlan.Z;
import com.orhanobut.logger.Logger;
import java.util.ArrayList;
import javax.jmdns.impl.constants.DNSConstants;

/* loaded from: classes.dex */
public class AvocadoManager {
    public static final String AVOCADO_PRODUCT_ID_STRING = "3003";
    public static final String PRODUCT_ID_STRING = "B00A";
    private static final byte[] a = {10, -80};
    private static final byte[] b = {3, 48};
    private static final byte[] c = {0, -4};
    private static AvocadoManager d = new AvocadoManager();
    private WifiManager.MulticastLock e;
    private NsdManager f;
    private NsdManager.DiscoveryListener h;
    private boolean g = false;
    private Handler i = new Handler(Looper.getMainLooper());
    private int j = 0;
    private int k = 0;

    private void a(Activity activity) {
        if (this.e == null) {
            synchronized (this) {
                if (this.e == null) {
                    WifiManager wifiManager = (WifiManager) activity.getApplicationContext().getSystemService("wifi");
                    if (wifiManager == null) {
                        Object[] objArr = new Object[1];
                        objArr[0] = "Can't get WIFI Service";
                        Logger.e("Avocado", objArr);
                        return;
                    } else {
                        WifiManager.MulticastLock createMulticastLock = wifiManager.createMulticastLock(getClass().getName());
                        this.e = createMulticastLock;
                        createMulticastLock.setReferenceCounted(true);
                    }
                }
            }
        }
        this.e.acquire();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void a(NsdServiceInfo nsdServiceInfo, WlanDiscoverCallback wlanDiscoverCallback) {
        this.f.resolveService(nsdServiceInfo, new e(this, wlanDiscoverCallback));
    }

    private void a(AvocadoBluetoothScanCallback avocadoBluetoothScanCallback) {
        BleManager.getInstance().scan(new a(this, avocadoBluetoothScanCallback));
    }

    private void a(WlanDiscoverCallback wlanDiscoverCallback) {
        this.h = new d(this, wlanDiscoverCallback);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void a(String str, int i, SendFileListener sendFileListener) {
        Z.a(str, i, new i(this, sendFileListener));
    }

    private void a(boolean z, String str, int i, String str2, SendFileListener sendFileListener) {
        Z.a(str, i, str2, z, new h(this, sendFileListener, str));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean a(byte[] bArr, byte[] bArr2) {
        if (bArr == null || bArr2 == null || bArr.length != bArr2.length) {
            return false;
        }
        for (int i = 0; i < bArr.length; i++) {
            if (bArr[i] != bArr2[i]) {
                return false;
            }
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ int d(AvocadoManager avocadoManager) {
        int i = avocadoManager.j;
        avocadoManager.j = i + 1;
        return i;
    }

    private void d() {
        WifiManager.MulticastLock multicastLock = this.e;
        if (multicastLock == null) {
            Logger.e("Avocado", "Multicast lock doesn't exist");
        } else {
            multicastLock.release();
        }
    }

    private void e() {
        BleManager.getInstance().initScanRule(new BleScanRuleConfig.Builder().setServiceUuids(null).setDeviceName(true, null).setDeviceMac(null).setAutoConnect(false).setScanTimeOut(10000L).build());
    }

    public static AvocadoManager getInstance() {
        return d;
    }

    public void cancelJob(int i, RequestListener requestListener) {
        Z.a(i, requestListener);
    }

    public void cleanEng(RequestListener requestListener) {
        Z.a(requestListener);
    }

    public void configureNetwork(BleDevice bleDevice, String str, String str2, AvocadoConfigureCallback avocadoConfigureCallback) {
        Logger.e("configureNetwork key  " + str2 + "   ssid  " + str, new Object[0]);
        if (TextUtils.isEmpty(str) || str2 == null || str.getBytes().length > 32 || (str2.length() != 0 && (str2.getBytes().length < 8 || str2.getBytes().length >= 64))) {
            avocadoConfigureCallback.onStartFailed("Wifi名称长度不能超过32位字节，密码长度不得小于8位字节，不得超过63位字节");
        } else {
            BleManager.getInstance().connect(bleDevice, new c(this, avocadoConfigureCallback, str, str2));
        }
    }

    public void connectWlanDevice(NsdServiceInfo nsdServiceInfo, ConnectWlanDeviceCallback connectWlanDeviceCallback) {
        F.c().a(nsdServiceInfo.getHost().getHostName(), nsdServiceInfo.getPort(), new f(this, connectWlanDeviceCallback, new String(nsdServiceInfo.getAttributes().get("mac"))));
    }

    public void createJob(String str, int i, String str2, SendFileListener sendFileListener) {
        a(false, str, i, str2, sendFileListener);
    }

    public void destroyBluetooth() {
        BleManager.getInstance().destroy();
    }

    public void disconnectWlanDevice() {
        F.c().a();
    }

    public void getApPwd(RequestListener requestListener) {
        Z.b(requestListener);
    }

    public void getDeviceInfo(RequestListener requestListener) {
        Z.g(requestListener);
    }

    public void getDeviceStatus(RequestListener requestListener) {
        Z.c(requestListener);
    }

    public void getJobInfo(int i, RequestListener requestListener) {
        Z.b(i, requestListener);
    }

    public void getJobInfos(ArrayList<Integer> arrayList, RequestListener requestListener) {
        Z.a(arrayList, requestListener);
    }

    public void getMeidaSize(RequestListener requestListener) {
        Z.d(requestListener);
    }

    public void getRibbonInfo(RequestListener requestListener) {
        Z.e(requestListener);
    }

    public void getSleepTime(RequestListener requestListener) {
        Z.f(requestListener);
    }

    public int getVersionCode() {
        return 7;
    }

    public void initBluetooth(Application application) {
        BleManager.getInstance().init(application);
        BleManager.getInstance().enableLog(true).setReConnectCount(1, DNSConstants.CLOSE_TIMEOUT).setConnectOverTime(20000L).setOperateTimeout(5000);
    }

    public void initWlanDiscover(Activity activity) {
        this.f = (NsdManager) activity.getSystemService("servicediscovery");
    }

    public void resume(RequestListener requestListener) {
        Z.h(requestListener);
    }

    public void setApPwd(String str, RequestListener requestListener) {
        ApPwdBean apPwdBean = new ApPwdBean();
        apPwdBean.setAp_pwd(str);
        Z.a("ap_pwd", apPwdBean, requestListener);
    }

    public void setSleepTime(int i, RequestListener requestListener) {
        SleepTimeBean sleepTimeBean = new SleepTimeBean();
        sleepTimeBean.setOff_interval(i);
        Z.a("off_interval", sleepTimeBean, requestListener);
    }

    public void startScanBluetooth(AvocadoBluetoothScanCallback avocadoBluetoothScanCallback) {
        e();
        a(avocadoBluetoothScanCallback);
    }

    public void startWlanDiscover(Activity activity, WlanDiscoverCallback wlanDiscoverCallback) {
        a(activity);
        a(wlanDiscoverCallback);
        this.f.discoverServices("_hniot._tcp", 1, this.h);
    }

    public void stopConfigure() {
        BleManager.getInstance().disconnectAllDevice();
    }

    public void stopScanBluetooth() {
        BleManager.getInstance().cancelScan();
    }

    public void stopWlanDiscover() {
        d();
        this.f.stopServiceDiscovery(this.h);
    }

    public void updateFw(String str, SendFileListener sendFileListener) {
        a(true, str, 1, "4x6", sendFileListener);
    }
}
