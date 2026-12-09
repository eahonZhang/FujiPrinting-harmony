package com.asdc.fushi.bean.puzzleBean;

import java.util.List;

/* loaded from: classes.dex */
public class Type {
    private List<ImageItem> pic;

    public List<ImageItem> getPic() {
        return this.pic;
    }

    public void setPic(List<ImageItem> list) {
        this.pic = list;
    }

    public String toString() {
        return "Type{pic=" + this.pic + '}';
    }
}
