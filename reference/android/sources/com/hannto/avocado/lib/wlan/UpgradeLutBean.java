package com.hannto.avocado.lib.wlan;

/* loaded from: classes.dex */
public class UpgradeLutBean {
    private int file_size;
    private int job_type;

    public int getFile_size() {
        return this.file_size;
    }

    public int getJob_type() {
        return this.job_type;
    }

    public void setFile_size(int i) {
        this.file_size = i;
    }

    public void setJob_type(int i) {
        this.job_type = i;
    }

    public String toString() {
        return "UpgradeLutBean{job_type=" + this.job_type + ", file_size=" + this.file_size + '}';
    }
}
