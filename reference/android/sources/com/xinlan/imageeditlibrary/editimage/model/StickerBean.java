package com.xinlan.imageeditlibrary.editimage.model;

import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class StickerBean {
    private String coverPath;
    private List<String> pathList = new ArrayList();

    public String getCoverPath() {
        return this.coverPath;
    }

    public void setCoverPath(String str) {
        this.coverPath = str;
    }

    public List<String> getPathList() {
        return this.pathList;
    }

    public void setPathList(List<String> list) {
        this.pathList = list;
    }
}
