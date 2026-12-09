package com.asdc.fushi.operate;

import android.graphics.PointF;
import android.util.Log;
import java.util.List;

/* loaded from: classes.dex */
public class Lasso {
    private int mPolySize;
    private float[] mPolyX;
    private float[] mPolyY;

    public Lasso(List<PointF> list) {
        int size = list.size();
        this.mPolySize = size;
        this.mPolyX = new float[size];
        this.mPolyY = new float[size];
        for (int i = 0; i < this.mPolySize; i++) {
            this.mPolyX[i] = list.get(i).x;
            this.mPolyY[i] = list.get(i).y;
        }
        Log.d("lasso", "lasso size:" + this.mPolySize);
    }

    public boolean contains(float f, float f2) {
        int i = this.mPolySize - 1;
        boolean z = false;
        for (int i2 = 0; i2 < this.mPolySize; i2++) {
            float[] fArr = this.mPolyY;
            float f3 = fArr[i2];
            if ((f3 < f2 && fArr[i] >= f2) || (fArr[i] < f2 && f3 >= f2)) {
                float[] fArr2 = this.mPolyX;
                float f4 = fArr2[i2];
                if (f4 + (((f2 - f3) / (fArr[i] - f3)) * (fArr2[i] - f4)) < f) {
                    z = !z;
                }
            }
            i = i2;
        }
        return z;
    }
}
