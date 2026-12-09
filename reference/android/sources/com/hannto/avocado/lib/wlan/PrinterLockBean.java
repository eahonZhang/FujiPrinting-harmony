package com.hannto.avocado.lib.wlan;

import com.google.gson.annotations.SerializedName;

/* loaded from: classes.dex */
public class PrinterLockBean {

    @SerializedName("print-function-enable")
    private int printFunctionEnable;

    public int getPrintFunctionEnable() {
        return this.printFunctionEnable;
    }

    public void setPrintFunctionEnable(int i) {
        this.printFunctionEnable = i;
    }
}
