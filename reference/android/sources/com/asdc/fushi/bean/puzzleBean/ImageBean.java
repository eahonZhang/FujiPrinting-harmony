package com.asdc.fushi.bean.puzzleBean;

import android.graphics.Bitmap;
import java.io.Serializable;

/* loaded from: classes.dex */
public class ImageBean implements Serializable {
    private static final long serialVersionUID = 5700379542385619938L;
    private Bitmap bitmap;
    public String displayName;
    public String parentName;
    public String path;
    public long size;
    private long pictureId = -1;
    public boolean isChecked = false;

    public Bitmap getBitmap() {
        return this.bitmap;
    }

    public void setBitmap(Bitmap bitmap) {
        this.bitmap = bitmap;
    }

    public String getPath() {
        return this.path;
    }

    public void setPath(String str) {
        this.path = str;
    }

    public String toString() {
        return "ImageBean{pictureId=" + this.pictureId + ", parentName='" + this.parentName + "', size=" + this.size + ", displayName='" + this.displayName + "', path='" + this.path + "', isChecked=" + this.isChecked + ", bitmap=" + this.bitmap + '}';
    }
}
