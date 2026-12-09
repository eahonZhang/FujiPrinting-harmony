package com.asdc.fushi.ui.puzzleprint;

import com.asdc.fushi.ui.album.LocalFile;
import com.asdc.fushi.utils.StringUtil;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class SavePuzzlueStateSingleton {
    public static SavePuzzlueStateSingleton mSavePreviewStateSingleton;
    private int BitmapHeight;
    private int BitmapWidth;
    private String Bitmapurl;
    private ArrayList<LocalFile> imageList;
    private Boolean isreplace = false;
    private int printType;

    public static SavePuzzlueStateSingleton getInstance() {
        if (mSavePreviewStateSingleton == null) {
            mSavePreviewStateSingleton = new SavePuzzlueStateSingleton();
        }
        return mSavePreviewStateSingleton;
    }

    public void release() {
        if (!StringUtil.isEmpty(this.Bitmapurl)) {
            this.Bitmapurl = null;
        }
        if (this.isreplace.booleanValue()) {
            this.isreplace = false;
        }
        if (this.printType != 0) {
            this.printType = 0;
        }
        ArrayList<LocalFile> arrayList = this.imageList;
        if (arrayList != null) {
            arrayList.clear();
            this.imageList = null;
        }
    }

    public static SavePuzzlueStateSingleton getmSavePreviewStateSingleton() {
        return mSavePreviewStateSingleton;
    }

    public static void setmSavePreviewStateSingleton(SavePuzzlueStateSingleton savePuzzlueStateSingleton) {
        mSavePreviewStateSingleton = savePuzzlueStateSingleton;
    }

    public String getBitmapurl() {
        return this.Bitmapurl;
    }

    public void setBitmapurl(String str) {
        this.Bitmapurl = str;
    }

    public Boolean getIsreplace() {
        return this.isreplace;
    }

    public void setIsreplace(Boolean bool) {
        this.isreplace = bool;
    }

    public int getPrintType() {
        return this.printType;
    }

    public void setPrintType(int i) {
        this.printType = i;
    }

    public int getBitmapWidth() {
        return this.BitmapWidth;
    }

    public void setBitmapWidth(int i) {
        this.BitmapWidth = i;
    }

    public int getBitmapHeight() {
        return this.BitmapHeight;
    }

    public void setBitmapHeight(int i) {
        this.BitmapHeight = i;
    }

    public ArrayList<LocalFile> getImageList() {
        return this.imageList;
    }

    public void setImageList(ArrayList<LocalFile> arrayList) {
        this.imageList = arrayList;
    }
}
