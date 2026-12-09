package com.xinlan.imageeditlibrary.editimage.model;

/* loaded from: classes.dex */
public class RatioItem {
    private int index;
    private Float ratio;
    private String text;

    public RatioItem(String str, Float f) {
        this.text = str;
        this.ratio = f;
    }

    public String getText() {
        return this.text;
    }

    public void setText(String str) {
        this.text = str;
    }

    public Float getRatio() {
        return this.ratio;
    }

    public void setRatio(Float f) {
        this.ratio = f;
    }

    public int getIndex() {
        return this.index;
    }

    public void setIndex(int i) {
        this.index = i;
    }
}
