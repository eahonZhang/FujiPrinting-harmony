package com.hiti.bitmapmanager;

import android.content.Context;
import android.graphics.Bitmap;
import com.hiti.utility.resource.ResourceSearcher;

/* loaded from: classes.dex */
public class BitmapMonitorResult {
    public static final int ERROR_FILE_FORMAT = 96;
    public static final int ERROR_OUT_OF_MEMORY = 99;
    public static final int ERROR_PHOTO_RATIO = 94;
    public static final int ERROR_SD_CARD_MAYBE_FULL = 93;
    public static final int ERROR_SD_CARD_NOT_EXIST = 95;
    public static final int ERROR_SIZE_IS_ZERO = 98;
    public static final int ERROR_SOURCE_NOT_FOUND = 97;
    public static final int ERROR_UNKNOWN = 100;
    public static final int SUCCESS = 0;
    public static final int WARNING = -1;
    private double m_dScale = 0.0d;
    private int m_iSampleSize = 0;
    private Bitmap m_Bmp = null;
    private int m_iResult = -1;

    public void SetBitmap(Bitmap bitmap) {
        this.m_Bmp = bitmap;
    }

    public void SetResult(int i) {
        Bitmap bitmap;
        this.m_iResult = i;
        if (i == 0 || (bitmap = this.m_Bmp) == null) {
            return;
        }
        bitmap.recycle();
        this.m_Bmp = null;
    }

    public Bitmap GetBitmap() {
        if (this.m_iResult == 0) {
            return this.m_Bmp;
        }
        return null;
    }

    public int GetResult() {
        return this.m_iResult;
    }

    public String GetError(Context context) {
        return GetError(context, this.m_iResult);
    }

    public static String GetError(Context context, int i) {
        if (i != -1 && i != 0) {
            if (i == 99) {
                return context.getString(ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "CREATE_BITMAP_OUT_OF_MEMORY"));
            }
            if (i == 98) {
                return context.getString(ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "CREATE_BITMAP_SIZE_IS_ZERO"));
            }
            if (i == 97) {
                return context.getString(ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "CREATE_BITMAP_SOURCE_NOT_FOUND"));
            }
            if (i == 96) {
                return context.getString(ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "CREATE_BITMAP_FILE_FORMAT"));
            }
            if (i == 95) {
                return context.getString(ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "CREATE_BITMAP_SD_CARD_NOT_EXIST"));
            }
            if (i == 94) {
                return context.getString(ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "CREATE_BITMAP_ERROR_PHOTO_RATIO"));
            }
            if (i == 93) {
                return context.getString(ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "CREATE_BITMAP_SD_CARD_MAYBE_FULL"));
            }
            if (i == 100) {
                return context.getString(ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "CREATE_BITMAP_ERROR_UNKNOWN"));
            }
        }
        return "";
    }

    public boolean IsSuccess() {
        return this.m_iResult == 0;
    }

    public void SetPixelWarning(double d, int i) {
        if (d > 1.0d) {
            SetScale(d);
            SetSampleSize(i);
        }
    }

    public void SetScale(double d) {
        this.m_dScale = d;
    }

    public void SetSampleSize(int i) {
        this.m_iSampleSize = i;
    }

    public double GetScale() {
        return this.m_dScale;
    }

    public int GetSampleSize() {
        return this.m_iSampleSize;
    }
}
