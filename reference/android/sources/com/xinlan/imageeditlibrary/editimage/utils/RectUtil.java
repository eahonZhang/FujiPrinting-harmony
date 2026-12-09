package com.xinlan.imageeditlibrary.editimage.utils;

import android.graphics.Rect;
import android.graphics.RectF;
import android.util.Log;

/* loaded from: classes.dex */
public class RectUtil {
    public static void scaleRect(RectF rectF, float f) {
        float width = rectF.width();
        float height = rectF.height();
        Log.i("jia_item", width + "height=" + height);
        float f2 = f * width;
        float f3 = f * height;
        Log.i("jia_item", f2 + "newheight=" + f3);
        float f4 = (f2 - width) / 2.0f;
        float f5 = (f3 - height) / 2.0f;
        rectF.left = rectF.left - f4;
        rectF.top = rectF.top - f5;
        rectF.right += f4;
        rectF.bottom += f5;
    }

    public static Float scaleWidth(RectF rectF, float f) {
        float width = rectF.width();
        rectF.height();
        return Float.valueOf(f * width);
    }

    public static Float scaleHeight(RectF rectF, float f) {
        rectF.width();
        return Float.valueOf(f * rectF.height());
    }

    public static void rotateRect(RectF rectF, float f, float f2, float f3) {
        float centerX = rectF.centerX();
        float centerY = rectF.centerY();
        double d = f3;
        float sin = (float) Math.sin(Math.toRadians(d));
        float cos = (float) Math.cos(Math.toRadians(d));
        float f4 = centerX - f;
        float f5 = centerY - f2;
        rectF.offset(((f + (f4 * cos)) - (f5 * sin)) - centerX, ((f2 + (f5 * cos)) + (f4 * sin)) - centerY);
    }

    public static void rectAddV(RectF rectF, RectF rectF2, int i) {
        if (rectF == null || rectF2 == null) {
            return;
        }
        float f = rectF.left;
        float f2 = rectF.top;
        float f3 = rectF.right;
        float f4 = rectF.bottom;
        if (rectF.width() <= rectF2.width()) {
            f3 = rectF2.width() + f;
        }
        rectF.set(f, f2, f3, f4 + i + rectF2.height());
    }

    public static void rectAddV(Rect rect, Rect rect2, int i) {
        if (rect == null || rect2 == null) {
            return;
        }
        int i2 = rect.left;
        int i3 = rect.top;
        int i4 = rect.right;
        int i5 = rect.bottom;
        if (rect.width() <= rect2.width()) {
            i4 = rect2.width() + i2;
        }
        rect.set(i2, i3, i4, i5 + i + Math.max(rect2.height(), 60));
    }
}
