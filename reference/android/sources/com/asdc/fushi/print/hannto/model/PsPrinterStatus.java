package com.asdc.fushi.print.hannto.model;

/* loaded from: classes.dex */
public class PsPrinterStatus {
    private int battery;
    private String category;
    private int error;
    private String sub_category;
    private int time_left;

    public String getCategory() {
        return this.category;
    }

    public void setCategory(String str) {
        this.category = str;
    }

    public String getSub_category() {
        return this.sub_category;
    }

    public void setSub_category(String str) {
        this.sub_category = str;
    }

    public int getError() {
        return this.error;
    }

    public void setError(int i) {
        this.error = i;
    }

    public int getBattery() {
        return this.battery;
    }

    public void setBattery(int i) {
        this.battery = i;
    }
}
