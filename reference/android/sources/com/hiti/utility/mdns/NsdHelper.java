package com.hiti.utility.mdns;

import android.content.Context;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;
import com.hiti.utility.LogManager;
import com.hiti.utility.mdns.IMdns;
import com.hiti.utility.mdns.PrinterInfo;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class NsdHelper {
    private static final int GET_PRINTER_INFO_COUNT = 2;
    private static final String SERVICE_TYPE_CONF = "_htconf._tcp";
    private static final String SERVICE_TYPE_IPP = "_htipp._tcp";
    private CallBack callback;
    NsdManager.DiscoveryListener mConfDiscoveryListener;
    NsdManager.DiscoveryListener mIppDiscoveryListener;
    NsdManager mNsdManager;
    private ArrayList<PrinterInfo> mPrinterInfo;
    private IMdns.IScan listner = null;
    private String mPrintPID = null;
    boolean stop = false;
    String TAG = "ScanPrinter";
    LogManager LOG = new LogManager(1);

    public NsdHelper(Context context) {
        this.mPrinterInfo = null;
        this.callback = null;
        this.mPrinterInfo = new ArrayList<>();
        this.callback = new CallBack();
        this.mNsdManager = (NsdManager) context.getSystemService("servicediscovery");
        initializeDiscoveryListener();
    }

    public void setListener(IMdns.IScan iScan, String str) {
        this.listner = iScan;
        this.mPrintPID = str;
    }

    boolean HaveListener() {
        return this.listner != null;
    }

    String getPIDSetting() {
        return this.mPrintPID;
    }

    public void scan() {
        this.LOG.e(this.TAG, "scan");
        if (!this.mPrinterInfo.isEmpty()) {
            this.mPrinterInfo.clear();
        }
        this.mNsdManager.discoverServices(SERVICE_TYPE_IPP, 1, this.mIppDiscoveryListener);
    }

    boolean isStop() {
        return this.stop;
    }

    public void stop() {
        this.LOG.e(this.TAG, "stop");
        this.stop = true;
        this.mNsdManager.stopServiceDiscovery(this.mIppDiscoveryListener);
        this.mNsdManager.stopServiceDiscovery(this.mConfDiscoveryListener);
    }

    private void initializeDiscoveryListener() {
        this.LOG.e(this.TAG, "initialize Discovery Listener");
        this.mIppDiscoveryListener = new ScanListener();
        this.mConfDiscoveryListener = new ScanListener();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes.dex */
    public class ScanListener implements NsdManager.DiscoveryListener {
        ScanListener() {
        }

        @Override // android.net.nsd.NsdManager.DiscoveryListener
        public void onDiscoveryStarted(String str) {
            NsdHelper.this.LOG.e(NsdHelper.this.TAG, "onDiscoveryStarted " + str);
        }

        @Override // android.net.nsd.NsdManager.DiscoveryListener
        public void onServiceFound(NsdServiceInfo nsdServiceInfo) {
            if (NsdHelper.this.isStop()) {
                return;
            }
            NsdHelper.this.LOG.e(NsdHelper.this.TAG, "onServiceFound, serviceType: " + nsdServiceInfo.getServiceType());
            NsdHelper.this.LOG.e(NsdHelper.this.TAG, "service name: " + nsdServiceInfo.getServiceName());
            if (nsdServiceInfo.getServiceType().contains(NsdHelper.SERVICE_TYPE_IPP) || nsdServiceInfo.getServiceType().contains(NsdHelper.SERVICE_TYPE_CONF)) {
                NsdHelper.this.mNsdManager.resolveService(nsdServiceInfo, new ParseListener());
                return;
            }
            NsdHelper.this.LOG.e(NsdHelper.this.TAG, "unknown serviceType: " + nsdServiceInfo.getServiceType());
        }

        @Override // android.net.nsd.NsdManager.DiscoveryListener
        public void onServiceLost(NsdServiceInfo nsdServiceInfo) {
            NsdHelper.this.LOG.e(NsdHelper.this.TAG, "service lost " + nsdServiceInfo);
        }

        @Override // android.net.nsd.NsdManager.DiscoveryListener
        public void onDiscoveryStopped(String str) {
            NsdHelper.this.LOG.e(NsdHelper.this.TAG, "service stopped: " + str);
        }

        @Override // android.net.nsd.NsdManager.DiscoveryListener
        public void onStartDiscoveryFailed(String str, int i) {
            NsdHelper.this.LOG.e(NsdHelper.this.TAG, "DiscoveryFailed code: " + i + " type:" + str);
        }

        @Override // android.net.nsd.NsdManager.DiscoveryListener
        public void onStopDiscoveryFailed(String str, int i) {
            NsdHelper.this.LOG.e(NsdHelper.this.TAG, "DiscoveryFailed code: " + i);
        }
    }

    /* loaded from: classes.dex */
    class ParseListener implements NsdManager.ResolveListener {
        ParseListener() {
        }

        @Override // android.net.nsd.NsdManager.ResolveListener
        public void onResolveFailed(NsdServiceInfo nsdServiceInfo, int i) {
            NsdHelper.this.LOG.e(NsdHelper.this.TAG, "resolve failed code: " + i);
        }

        @Override // android.net.nsd.NsdManager.ResolveListener
        public void onServiceResolved(NsdServiceInfo nsdServiceInfo) {
            if (NsdHelper.this.isStop()) {
                return;
            }
            NsdHelper.this.LOG.e(NsdHelper.this.TAG, "service resolved " + nsdServiceInfo);
            NsdHelper.this.LOG.e(NsdHelper.this.TAG, "service resolved " + nsdServiceInfo.getAttributes());
            String serviceType = nsdServiceInfo.getServiceType();
            PrinterInfo item = PrinterInfo.getItem(NsdHelper.this.mPrinterInfo, nsdServiceInfo.getHost().getHostAddress());
            if (serviceType.contains(NsdHelper.SERVICE_TYPE_IPP)) {
                PrinterInfo.setIppInfo(item, nsdServiceInfo);
                NsdHelper.this.mNsdManager.discoverServices(NsdHelper.SERVICE_TYPE_CONF, 1, NsdHelper.this.mConfDiscoveryListener);
            } else if (serviceType.contains(NsdHelper.SERVICE_TYPE_CONF)) {
                PrinterInfo.setConfigInfo(item, nsdServiceInfo);
            }
            if (item.iComplete == 2 && NsdHelper.this.callback != null && PrinterInfo.isPIDMatch(item, NsdHelper.this.getPIDSetting())) {
                if (PrinterInfo.modeCheck(item, PrinterInfo.Conn.AP)) {
                    NsdHelper.this.callback.apDeviceDetected(item);
                } else {
                    NsdHelper.this.callback.updateDeviceDetected(item);
                }
            }
        }
    }

    /* loaded from: classes.dex */
    class CallBack implements IMdns.IDiscovery {
        @Override // com.hiti.utility.mdns.IMdns.IDiscovery
        public void discoveryDone(boolean z) {
        }

        CallBack() {
        }

        @Override // com.hiti.utility.mdns.IMdns.IDiscovery
        public void updateDeviceDetected(PrinterInfo printerInfo) {
            NsdHelper.this.mPrinterInfo.add(printerInfo);
            int size = NsdHelper.this.mPrinterInfo.size() - 1;
            if (NsdHelper.this.HaveListener()) {
                NsdHelper.this.listner.updatedItem(size, printerInfo.str_usb_PID, printerInfo.str_ssid);
            }
        }

        @Override // com.hiti.utility.mdns.IMdns.IDiscovery
        public void apDeviceDetected(PrinterInfo printerInfo) {
            NsdHelper.this.mPrinterInfo.add(printerInfo);
            NsdHelper.this.clickItem(r2.mPrinterInfo.size() - 1);
        }
    }

    public void clickItem(int i) {
        this.LOG.e(this.TAG, "click item id: " + i);
        stop();
        String str = this.mPrinterInfo.get(i).m_IP;
        int i2 = this.mPrinterInfo.get(i).m_Port;
        String str2 = this.mPrinterInfo.get(i).str_ssid;
        String str3 = this.mPrinterInfo.get(i).str_conn;
        if (HaveListener()) {
            this.listner.showProgressBar(false);
        }
        if (HaveListener()) {
            this.listner.deviceConnected(str2, str, i2, str3.equals("AP") ? IMdns.Type.AP : IMdns.Type.Infra);
        }
    }
}
