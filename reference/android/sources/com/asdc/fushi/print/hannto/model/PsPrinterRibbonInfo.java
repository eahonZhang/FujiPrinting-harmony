package com.asdc.fushi.print.hannto.model;

/* loaded from: classes.dex */
public class PsPrinterRibbonInfo {
    private int cardType;
    private int ribbonCnt;
    private String ribbonPn;
    private int ribbonType;
    private String uid;
    private String uuid;

    public int getRibbonType() {
        return this.ribbonType;
    }

    public void setRibbonType(int i) {
        this.ribbonType = i;
    }

    public int getCardType() {
        return this.cardType;
    }

    public void setCardType(int i) {
        this.cardType = i;
    }

    public int getRibbonCnt() {
        return this.ribbonCnt;
    }

    public void setRibbonCnt(int i) {
        this.ribbonCnt = i;
    }

    public String getUid() {
        return this.uid;
    }

    public void setUid(String str) {
        this.uid = str;
    }

    public String getUuid() {
        return this.uuid;
    }

    public void setUuid(String str) {
        this.uuid = str;
    }

    public String getRibbonPn() {
        return this.ribbonPn;
    }

    public void setRibbonPn(String str) {
        this.ribbonPn = str;
    }
}
