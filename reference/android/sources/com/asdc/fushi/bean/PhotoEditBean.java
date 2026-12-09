package com.asdc.fushi.bean;

/* loaded from: classes.dex */
public class PhotoEditBean {
    private String mName;
    private int resourceId;

    public int getResourceId() {
        return this.resourceId;
    }

    public void setResourceId(int i) {
        this.resourceId = i;
    }

    public String getmName() {
        return this.mName;
    }

    public void setmName(String str) {
        this.mName = str;
    }

    public String toString() {
        return "PhotoEditBean{mName='" + this.mName + "'}";
    }
}
