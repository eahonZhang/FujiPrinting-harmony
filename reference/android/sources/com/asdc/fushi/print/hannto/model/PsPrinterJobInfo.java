package com.asdc.fushi.print.hannto.model;

/* loaded from: classes.dex */
public class PsPrinterJobInfo {
    private int copies;
    private int job_id;
    private String job_state;
    private int print_time;
    private int prt_copies;
    private int transfer_time;

    public int getJob_id() {
        return this.job_id;
    }

    public void setJob_id(int i) {
        this.job_id = i;
    }

    public String getJob_state() {
        return this.job_state;
    }

    public void setJob_state(String str) {
        this.job_state = str;
    }

    public int getCopies() {
        return this.copies;
    }

    public void setCopies(int i) {
        this.copies = i;
    }

    public int getPrt_copies() {
        return this.prt_copies;
    }

    public void setPrt_copies(int i) {
        this.prt_copies = i;
    }

    public int getTransfer_time() {
        return this.transfer_time;
    }

    public void setTransfer_time(int i) {
        this.transfer_time = i;
    }

    public int getPrint_time() {
        return this.print_time;
    }

    public void setPrint_time(int i) {
        this.print_time = i;
    }
}
