package com.asdc.fushi.bean;

/* loaded from: classes.dex */
public class CropBean {
    private String mName;
    private Integer mPath;
    private Integer mPath2;
    private Float mRatio;

    public CropBean(Integer num, Integer num2, Float f, String str) {
        this.mPath = num;
        this.mPath2 = num2;
        this.mRatio = f;
        this.mName = str;
    }

    public String getmName() {
        return this.mName;
    }

    public void setmName(String str) {
        this.mName = str;
    }

    public Integer getmPath() {
        return this.mPath;
    }

    public void setmPath(Integer num) {
        this.mPath = num;
    }

    public Integer getmPath2() {
        return this.mPath2;
    }

    public void setmPath2(Integer num) {
        this.mPath2 = num;
    }

    public Float getmRatio() {
        return this.mRatio;
    }

    public void setmRatio(Float f) {
        this.mRatio = f;
    }

    public String toString() {
        return "CropBean{mPath=" + this.mPath + ", mRatio=" + this.mRatio + '}';
    }
}
