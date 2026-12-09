package com.asdc.fushi.wifi;

import android.content.Context;
import com.hiti.utility.mdns.DeviceScan;
import com.hiti.utility.mdns.IMdns;

/* loaded from: classes.dex */
public class WifiUtil {
    DeviceScan mDeviceScan;

    /* loaded from: classes.dex */
    public interface CallBack {
        void connected(String str, int i, String str2);

        void message(String str);

        void showProgress(boolean z);

        void updatedItem(String str, String str2);
    }

    public WifiUtil(Context context) {
        this.mDeviceScan = null;
        DeviceScan deviceScan = new DeviceScan(context);
        this.mDeviceScan = deviceScan;
        deviceScan.setTimeout(4000);
    }

    public void scan() {
        this.mDeviceScan.scan();
    }

    public void stop() {
        this.mDeviceScan.stop();
    }

    public void selectItem(int i) {
        this.mDeviceScan.selectItem(i);
    }

    public void setListener(final CallBack callBack) {
        this.mDeviceScan.setListener(new IMdns.IScan() { // from class: com.asdc.fushi.wifi.WifiUtil.1
            @Override // com.hiti.utility.mdns.IMdns.IScan
            public void showProgressBar(boolean z) {
                CallBack callBack2 = callBack;
                if (callBack2 != null) {
                    callBack2.showProgress(z);
                }
            }

            @Override // com.hiti.utility.mdns.IMdns.IScan
            public void updatedItem(int i, String str, String str2) {
                CallBack callBack2 = callBack;
                if (callBack2 != null) {
                    callBack2.updatedItem(str, str2);
                }
            }

            @Override // com.hiti.utility.mdns.IMdns.IScan
            public void deviceConnected(String str, String str2, int i, IMdns.Type type) {
                CallBack callBack2 = callBack;
                if (callBack2 != null) {
                    callBack2.connected(str2, i, str);
                }
            }

            @Override // com.hiti.utility.mdns.IMdns.IScan
            public void showError(IMdns.Connect connect, String str) {
                CallBack callBack2 = callBack;
                if (callBack2 != null) {
                    callBack2.message("showError: " + connect.name());
                }
            }

            @Override // com.hiti.utility.mdns.IMdns.IScan
            public void getDevicePassword(String str, String str2, String str3, int i) {
                CallBack callBack2 = callBack;
                if (callBack2 != null) {
                    callBack2.message("you should make a password-check dialog \n password: " + str2);
                }
                CallBack callBack3 = callBack;
                if (callBack3 != null) {
                    callBack3.connected(str3, i, str);
                }
            }
        });
    }
}
