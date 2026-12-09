package com.asdc.fushi.bean.puzzleBean;

import java.util.List;

/* loaded from: classes.dex */
public class Puzzle {
    private List<Type> style;

    public List<Type> getStyle() {
        return this.style;
    }

    public void setStyle(List<Type> list) {
        this.style = list;
    }

    public String toString() {
        return "Puzzle{style=" + this.style + '}';
    }
}
