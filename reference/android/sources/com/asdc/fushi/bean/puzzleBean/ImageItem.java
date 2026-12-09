package com.asdc.fushi.bean.puzzleBean;

import java.util.List;

/* loaded from: classes.dex */
public class ImageItem {
    private List<Coordinates> coordinates;

    public List<Coordinates> getCoordinates() {
        return this.coordinates;
    }

    public void setCoordinates(List<Coordinates> list) {
        this.coordinates = list;
    }

    public String toString() {
        return "ImageItem{coordinates=" + this.coordinates + '}';
    }
}
