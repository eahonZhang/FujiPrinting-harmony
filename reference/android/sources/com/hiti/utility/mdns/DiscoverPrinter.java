package com.hiti.utility.mdns;

import android.content.Context;
import android.net.wifi.WifiManager;
import android.os.AsyncTask;
import androidx.core.content.ContextCompat;
import com.hiti.printerprotocol.WirelessType;
import com.hiti.printerprotocol.printercommand.BasicCommand;
import com.hiti.utility.LogManager;
import com.hiti.utility.mdns.IMdns;
import com.hiti.utility.mdns.PrinterInfo;
import java.io.IOException;
import java.net.InetAddress;
import java.util.ArrayList;
import javax.jmdns.JmDNS;
import javax.jmdns.ServiceEvent;
import javax.jmdns.ServiceInfo;
import javax.jmdns.ServiceListener;
import javax.jmdns.impl.constants.DNSConstants;

/* loaded from: classes.dex */
public class DiscoverPrinter extends AsyncTask<String, String, Object> {
    private static final int GET_PRINTER_INFO_COUNT = 2;
    LogManager LOG;
    private ArrayList<PrinterInfo> m_PrinterInfo;
    private ArrayList<String> m_TypeList;
    private WifiManager wifi;
    private String SERVICE_TYPE_IPP = "_ffipp._tcp.local.";
    private String SERVICE_TYPE_CONF = "_ffconf._tcp.local.";
    private String strProtectDiscoverPrinter = "PROTECT_DISCOVER_PRINTER";
    private ArrayList<ServiceListener> m_ServerListenerList = null;
    private JmDNS m_Jmdns = null;
    private WifiManager.MulticastLock m_Lock = null;
    private boolean mbStop = false;
    private IMdns.IDiscovery callback = null;
    String TAG = "Discover";
    String mPrinterID = null;

    public DiscoverPrinter(Context context, WifiManager wifiManager) {
        this.m_TypeList = null;
        this.m_PrinterInfo = null;
        this.LOG = null;
        this.wifi = wifiManager;
        this.m_PrinterInfo = new ArrayList<>();
        this.m_TypeList = new ArrayList<>();
        this.LOG = new LogManager(0);
        setScanToken(BasicCommand.getPrinterModel(context));
    }

    void setScanToken(String str) {
        setPrinterID(str);
        if (str.equals(WirelessType.TYPE_P462)) {
            this.SERVICE_TYPE_IPP = "_ffipp._tcp.local.";
            this.SERVICE_TYPE_CONF = "_ffconf._tcp.local.";
        } else {
            this.SERVICE_TYPE_IPP = "_htipp._tcp.local.";
            this.SERVICE_TYPE_CONF = "_htconf._tcp.local.";
        }
        this.m_TypeList.add(this.SERVICE_TYPE_IPP);
        this.m_TypeList.add(this.SERVICE_TYPE_CONF);
    }

    public void setListener(IMdns.IDiscovery iDiscovery) {
        this.callback = iDiscovery;
    }

    public void stop(Context context) {
        this.mbStop = true;
        if (this.m_Jmdns != null) {
            if (this.m_ServerListenerList != null) {
                if (this.m_TypeList.size() == this.m_ServerListenerList.size()) {
                    for (int i = 0; i < this.m_TypeList.size(); i++) {
                        this.m_Jmdns.removeServiceListener(this.m_TypeList.get(i), this.m_ServerListenerList.get(i));
                    }
                }
                this.m_ServerListenerList.clear();
            }
            this.m_Jmdns.unregisterAllServices();
            try {
                this.m_Jmdns.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            this.m_Jmdns = null;
            if (this.m_Lock != null) {
                if (ContextCompat.checkSelfPermission(context, "android.permission.CHANGE_WIFI_MULTICAST_STATE") == 0) {
                    this.m_Lock.release();
                }
                this.m_Lock = null;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // android.os.AsyncTask
    public Object doInBackground(String... strArr) {
        if (this.mbStop) {
            return null;
        }
        WifiManager.MulticastLock createMulticastLock = this.wifi.createMulticastLock(this.strProtectDiscoverPrinter);
        this.m_Lock = createMulticastLock;
        createMulticastLock.setReferenceCounted(true);
        this.m_Lock.acquire();
        this.m_ServerListenerList = new ArrayList<>();
        this.m_PrinterInfo.clear();
        try {
            this.m_Jmdns = JmDNS.create(InetAddress.getByName(DNSConstants.MDNS_GROUP));
            for (int i = 0; i < this.m_TypeList.size() && !this.mbStop; i++) {
                JmDNS jmDNS = this.m_Jmdns;
                String str = this.m_TypeList.get(i);
                ServiceListener serviceListener = new ServiceListener() { // from class: com.hiti.utility.mdns.DiscoverPrinter.1
                    @Override // javax.jmdns.ServiceListener
                    public void serviceRemoved(ServiceEvent serviceEvent) {
                    }

                    @Override // javax.jmdns.ServiceListener
                    public void serviceResolved(ServiceEvent serviceEvent) {
                        if (DiscoverPrinter.this.mbStop || DiscoverPrinter.this.isCancelled()) {
                            return;
                        }
                        String[] hostAddresses = serviceEvent.getInfo().getHostAddresses();
                        String type = serviceEvent.getType();
                        ServiceInfo info = serviceEvent.getInfo();
                        PrinterInfo item = PrinterInfo.getItem(DiscoverPrinter.this.m_PrinterInfo, hostAddresses[0]);
                        if (serviceEvent.getName().compareTo("") == 0 || DiscoverPrinter.this.mbStop) {
                            return;
                        }
                        if (DiscoverPrinter.this.SERVICE_TYPE_IPP.equals(type)) {
                            PrinterInfo.setIppInfo(item, info);
                        }
                        if (DiscoverPrinter.this.SERVICE_TYPE_CONF.equals(type)) {
                            PrinterInfo.setConfigInfo(item, info);
                        }
                        if (item.iComplete == 2) {
                            DiscoverPrinter.this.LOG.e(DiscoverPrinter.this.TAG, "serviceResolved mode: " + item.str_conn);
                            if (DiscoverPrinter.this.callback == null || !PrinterInfo.isPIDMatch(item, DiscoverPrinter.this.getPIDSetting())) {
                                return;
                            }
                            if (!PrinterInfo.modeCheck(item, PrinterInfo.Conn.AP)) {
                                DiscoverPrinter.this.callback.updateDeviceDetected(item);
                                return;
                            }
                            DiscoverPrinter.this.cancel(true);
                            DiscoverPrinter.this.mbStop = true;
                            DiscoverPrinter.this.callback.apDeviceDetected(item);
                        }
                    }

                    @Override // javax.jmdns.ServiceListener
                    public void serviceAdded(ServiceEvent serviceEvent) {
                        DiscoverPrinter.this.m_Jmdns.requestServiceInfo(serviceEvent.getType(), serviceEvent.getName(), true);
                    }
                };
                jmDNS.addServiceListener(str, serviceListener);
                this.m_ServerListenerList.add(serviceListener);
            }
            return null;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override // android.os.AsyncTask
    protected void onPostExecute(Object obj) {
        IMdns.IDiscovery iDiscovery = this.callback;
        if (iDiscovery != null) {
            iDiscovery.discoveryDone(this.mbStop);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String getPIDSetting() {
        return this.mPrinterID;
    }

    private void setPrinterID(String str) {
        this.mPrinterID = str;
    }
}
