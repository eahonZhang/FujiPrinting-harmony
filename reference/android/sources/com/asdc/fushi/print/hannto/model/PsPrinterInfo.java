package com.asdc.fushi.print.hannto.model;

/* loaded from: classes.dex */
public class PsPrinterInfo {
    private String did;
    private String fw_ver;
    private String hw_ver;
    private String mac;
    private String paper_size;
    private String sku;
    private String sn_all;
    private String sn_alps;
    private String sn_pcba;

    public String getFw_ver() {
        return this.fw_ver;
    }

    public void setFw_ver(String str) {
        this.fw_ver = str;
    }

    public String getHw_ver() {
        return this.hw_ver;
    }

    public void setHw_ver(String str) {
        this.hw_ver = str;
    }

    public String getSn_pcba() {
        return this.sn_pcba;
    }

    public void setSn_pcba(String str) {
        this.sn_pcba = str;
    }

    public String getSn_all() {
        return this.sn_all;
    }

    public void setSn_all(String str) {
        this.sn_all = str;
    }

    public String getSn_alps() {
        return this.sn_alps;
    }

    public void setSn_alps(String str) {
        this.sn_alps = str;
    }

    public String getSku() {
        return this.sku;
    }

    public void setSku(String str) {
        this.sku = str;
    }

    public String getMac() {
        return this.mac;
    }

    public void setMac(String str) {
        this.mac = str;
    }

    public String getDid() {
        return this.did;
    }

    public void setDid(String str) {
        this.did = str;
    }

    public String getPaper_size() {
        return this.paper_size;
    }

    public void setPaper_size(String str) {
        this.paper_size = str;
    }
}
