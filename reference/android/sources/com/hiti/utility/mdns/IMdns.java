package com.hiti.utility.mdns;

/* loaded from: classes.dex */
public interface IMdns {

    /* loaded from: classes.dex */
    public enum Connect {
        Timeout,
        NoWifi,
        Error,
        needReScan
    }

    /* loaded from: classes.dex */
    public interface IAdapter {
        int imageViewId();

        int itemListId();

        int textViewId();
    }

    /* loaded from: classes.dex */
    public interface IDiscovery {
        void apDeviceDetected(PrinterInfo printerInfo);

        void discoveryDone(boolean z);

        void updateDeviceDetected(PrinterInfo printerInfo);
    }

    /* loaded from: classes.dex */
    public interface IScan {
        void deviceConnected(String str, String str2, int i, Type type);

        void getDevicePassword(String str, String str2, String str3, int i);

        void showError(Connect connect, String str);

        void showProgressBar(boolean z);

        void updatedItem(int i, String str, String str2);
    }

    /* loaded from: classes.dex */
    public enum Icon {
        p310,
        p520,
        p750,
        printer
    }

    /* loaded from: classes.dex */
    public enum Type {
        AP,
        Infra
    }
}
