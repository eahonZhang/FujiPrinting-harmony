package com.hiti.utility.mdns;

import android.net.nsd.NsdServiceInfo;
import android.util.Log;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import javax.jmdns.ServiceInfo;
import org.apache.http.protocol.HTTP;

/* loaded from: classes.dex */
public class PrinterInfo {
    String m_IP;
    String m_strPrinterName;
    String str_conn;
    String str_mac;
    String str_pdl;
    String str_prsz;
    String str_rcrd;
    String str_srvmod;
    String str_ssid;
    String str_ssidmod;
    String str_usb_MDL;
    String str_usb_MFG;
    String str_usb_PID;

    /* renamed from: id, reason: collision with root package name */
    int f9id = 0;
    int m_Port = 0;
    int iComplete = 0;

    /* loaded from: classes.dex */
    public enum Conn {
        AP,
        INFRA
    }

    public static PrinterInfo getItem(ArrayList<PrinterInfo> arrayList, String str) {
        for (int i = 0; i < arrayList.size(); i++) {
            if (arrayList.get(i).m_IP.equals(str)) {
                return arrayList.get(i);
            }
        }
        PrinterInfo printerInfo = new PrinterInfo();
        printerInfo.m_IP = str;
        printerInfo.iComplete = 0;
        arrayList.add(printerInfo);
        printerInfo.f9id = arrayList.size() - 1;
        return printerInfo;
    }

    public static void setIppInfo(PrinterInfo printerInfo, NsdServiceInfo nsdServiceInfo) {
        try {
            Log.d("setIppInfo", "attributes: " + nsdServiceInfo.getAttributes());
            printerInfo.m_Port = nsdServiceInfo.getPort();
            printerInfo.m_strPrinterName = nsdServiceInfo.getServiceName();
            String attribute = getAttribute(nsdServiceInfo, "usb_PID");
            printerInfo.str_usb_PID = attribute;
            if (!attribute.isEmpty()) {
                printerInfo.str_usb_PID = Integer.toHexString(Integer.parseInt(printerInfo.str_usb_PID));
            }
            printerInfo.str_usb_MFG = getAttribute(nsdServiceInfo, "usb_MFG");
            printerInfo.str_usb_MDL = getAttribute(nsdServiceInfo, "usb_MDL");
            printerInfo.iComplete++;
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
    }

    public static void setIppInfo(PrinterInfo printerInfo, ServiceInfo serviceInfo) {
        printerInfo.m_Port = serviceInfo.getPort();
        printerInfo.m_strPrinterName = serviceInfo.getName();
        String propertyString = serviceInfo.getPropertyString("usb_PID");
        printerInfo.str_usb_PID = propertyString;
        if (propertyString != null) {
            printerInfo.str_usb_PID = Integer.toHexString(Integer.parseInt(propertyString));
        }
        printerInfo.str_usb_MFG = serviceInfo.getPropertyString("usb_MFG");
        printerInfo.str_usb_MDL = serviceInfo.getPropertyString("usb_MDL");
        printerInfo.str_pdl = serviceInfo.getPropertyString("pdl");
        printerInfo.str_prsz = serviceInfo.getPropertyString("prsz");
        printerInfo.iComplete++;
    }

    public static void setConfigInfo(PrinterInfo printerInfo, NsdServiceInfo nsdServiceInfo) {
        try {
            printerInfo.m_strPrinterName = nsdServiceInfo.getServiceName();
            printerInfo.str_ssid = getAttribute(nsdServiceInfo, "ssid");
            printerInfo.str_conn = getAttribute(nsdServiceInfo, "conn");
            printerInfo.str_mac = getAttribute(nsdServiceInfo, "mac");
            printerInfo.iComplete++;
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
    }

    public static void setConfigInfo(PrinterInfo printerInfo, ServiceInfo serviceInfo) {
        printerInfo.m_strPrinterName = serviceInfo.getName();
        printerInfo.str_mac = serviceInfo.getPropertyString("mac");
        printerInfo.str_conn = serviceInfo.getPropertyString("conn");
        printerInfo.str_ssid = serviceInfo.getPropertyString("ssid");
        printerInfo.str_rcrd = serviceInfo.getPropertyString("rcrd");
        printerInfo.str_srvmod = serviceInfo.getPropertyString("srvmod");
        printerInfo.str_ssidmod = serviceInfo.getPropertyString("ssidmod");
        printerInfo.iComplete++;
    }

    static String getAttribute(NsdServiceInfo nsdServiceInfo, String str) throws UnsupportedEncodingException {
        return nsdServiceInfo.getAttributes().get(str) != null ? new String(nsdServiceInfo.getAttributes().get(str), HTTP.ASCII) : "";
    }

    public static boolean isPIDMatch(PrinterInfo printerInfo, String str) {
        return str.contains(printerInfo.str_usb_PID);
    }

    public static boolean modeCheck(PrinterInfo printerInfo, Conn conn) {
        return printerInfo.str_conn.equals(conn == Conn.AP ? "AP" : "INFRA");
    }
}
