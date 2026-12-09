package com.asdc.fushi.contans;

/* loaded from: classes.dex */
public class PrinterMessage {
    public String message;
    public String pid;
    public String ssid;
    public Type type;

    /* loaded from: classes.dex */
    public enum Type {
        START_LISTENER,
        PRINTER_CONNECT,
        PRINTER_DISCONNECT,
        WIFI_CONNECT,
        WIFI_CONN_FAILED,
        WIFI_DISCONNECT,
        FIND_PRINT,
        FIND_ROUTE,
        FIND_PRINTER_NO,
        FIND_PRINTER_MORE,
        FIND_PRINTER_ONLY
    }

    public PrinterMessage(Type type, String str, String str2, String str3) {
        this.type = type;
        this.message = str;
        this.ssid = str2;
        this.pid = str3;
    }
}
