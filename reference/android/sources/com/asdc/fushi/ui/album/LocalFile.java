package com.asdc.fushi.ui.album;

import java.io.Serializable;

/* loaded from: classes.dex */
public class LocalFile implements Serializable, Cloneable {
    private int action = 0;
    private String date;
    private long dateTime;
    private int height;
    private int orientation;
    private String originalData;
    private int width;

    public String getOriginalData() {
        return this.originalData;
    }

    public void setOriginalData(String str) {
        this.originalData = str;
    }

    public int getOrientation() {
        return this.orientation;
    }

    public void setOrientation(int i) {
        this.orientation = i;
    }

    public String getDate() {
        return this.date;
    }

    public void setDate(String str) {
        this.date = str;
    }

    public long getDateTime() {
        return this.dateTime;
    }

    public void setDateTime(long j) {
        this.dateTime = j;
    }

    public int getWidth() {
        return this.width;
    }

    public void setWidth(int i) {
        this.width = i;
    }

    public int getHeight() {
        return this.height;
    }

    public void setHeight(int i) {
        this.height = i;
    }

    public int getAction() {
        return this.action;
    }

    public void setAction(int i) {
        this.action = i;
    }

    public String toString() {
        return "LocalFile{original='" + this.originalData + "', orientation=" + this.orientation + ", date='" + this.date + "', width='" + this.width + "', height='" + this.height + "'}";
    }

    public Object clone() {
        try {
            return (LocalFile) super.clone();
        } catch (CloneNotSupportedException e) {
            e.printStackTrace();
            return null;
        }
    }
}
