package com.asdc.fushi.ui.template;

import android.graphics.Bitmap;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class BitmapSingleton {
    public static BitmapSingleton mBitmapSingleton;
    private List<Bitmap> mBitmapList = new ArrayList();

    public static BitmapSingleton getInstance() {
        if (mBitmapSingleton == null) {
            mBitmapSingleton = new BitmapSingleton();
        }
        return mBitmapSingleton;
    }

    public void setBitmapList(List<Bitmap> list) {
        this.mBitmapList = list;
    }

    public void setBitmapList(int i) {
        if (this.mBitmapList == null) {
            this.mBitmapList = new ArrayList();
        }
        for (int i2 = 0; i2 < i; i2++) {
            this.mBitmapList.add(null);
        }
    }

    public void setSpecifiedItemNull(int i) {
        this.mBitmapList.set(i, null);
    }

    public void setBitmapList(int i, Bitmap bitmap) {
        this.mBitmapList.set(i, bitmap.copy(Bitmap.Config.ARGB_8888, false));
    }

    public List<Bitmap> getBitmapList() {
        return this.mBitmapList;
    }

    public Bitmap getBitmap(int i) {
        return this.mBitmapList.get(i);
    }

    public boolean isExistNull() {
        List<Bitmap> list = this.mBitmapList;
        if (list != null && list.size() > 0) {
            for (int i = 0; i < this.mBitmapList.size(); i++) {
                if (this.mBitmapList.get(i) == null) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isSpecifiedItemNull(int i) {
        return this.mBitmapList.size() <= i || this.mBitmapList.get(i) == null;
    }

    public void release() {
        List<Bitmap> list = this.mBitmapList;
        if (list != null) {
            list.clear();
            this.mBitmapList = null;
            System.gc();
        }
    }
}
