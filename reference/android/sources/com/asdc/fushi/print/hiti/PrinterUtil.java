package com.asdc.fushi.print.hiti;

/* loaded from: classes.dex */
public class PrinterUtil {
    private static PrinterUtil mPrinterUtil;
    private boolean isConnecting = false;

    public static PrinterUtil getInstance() {
        if (mPrinterUtil == null) {
            mPrinterUtil = new PrinterUtil();
        }
        return mPrinterUtil;
    }

    public boolean isConnecting() {
        return this.isConnecting;
    }

    public void setConnecting(boolean z) {
        this.isConnecting = z;
    }
}
