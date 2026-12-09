package com.asdc.fushi.utils;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.util.Log;
import java.lang.reflect.Array;

/* loaded from: classes.dex */
public class CalcPositionUtil {
    public static int[][] calcPosition(int i, int i2, int i3, int i4, int i5) {
        int i6 = (i + i5) / (i3 + i5);
        int i7 = (i2 + i5) / (i4 + i5);
        int i8 = i / 2;
        int i9 = i2 / 2;
        int[] iArr = new int[i6];
        if (i6 % 2 == 0) {
            int i10 = i6 / 2;
            for (int i11 = 0; i11 < i6; i11++) {
                if (i11 < i10) {
                    iArr[i11] = ((i8 - (i5 / 2)) - ((i10 - i11) * i3)) - (((i10 - 1) - i11) * i5);
                } else {
                    int i12 = i11 - i10;
                    iArr[i11] = (i5 / 2) + i8 + (i3 * i12) + (i12 * i5);
                }
            }
        } else {
            int i13 = i6 / 2;
            for (int i14 = 0; i14 < i6; i14++) {
                if (i14 == i13) {
                    iArr[i14] = i8 - (i3 / 2);
                } else if (i14 < i13) {
                    int i15 = i13 - i14;
                    iArr[i14] = ((i8 - (i3 / 2)) - (i3 * i15)) - (i15 * i5);
                } else {
                    int i16 = i14 - i13;
                    iArr[i14] = (i3 / 2) + i8 + ((i16 - 1) * i3) + (i16 * i5);
                }
            }
        }
        int[] iArr2 = new int[i7];
        if (i7 % 2 == 0) {
            int i17 = i7 / 2;
            for (int i18 = 0; i18 < i7; i18++) {
                if (i18 < i17) {
                    iArr2[i18] = ((i9 - (i5 / 2)) - ((i17 - i18) * i4)) - (((i17 - 1) - i18) * i5);
                } else {
                    int i19 = i18 - i17;
                    iArr2[i18] = (((i5 / 2) + i9) + (i4 * i19)) - (i19 * i5);
                }
            }
        } else {
            int i20 = i7 / 2;
            for (int i21 = 0; i21 < i7; i21++) {
                if (i21 == i20) {
                    iArr2[i21] = i9 - (i4 / 2);
                } else if (i21 < i20) {
                    int i22 = i20 - i21;
                    iArr2[i21] = ((i9 - (i4 / 2)) - (i4 * i22)) - (i22 * i5);
                } else {
                    int i23 = i21 - i20;
                    iArr2[i21] = (i4 / 2) + i9 + ((i23 - 1) * i4) + (i23 * i5);
                }
            }
        }
        int[][] iArr3 = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, i6 * i7, 2);
        for (int i24 = 0; i24 < i6; i24++) {
            for (int i25 = 0; i25 < i7; i25++) {
                int[] iArr4 = iArr3[(i25 * i6) + i24];
                iArr4[0] = iArr[i24];
                iArr4[1] = iArr2[i25];
            }
        }
        return iArr3;
    }

    public static Bitmap mcalcBitmap(int[][] iArr, Bitmap bitmap) {
        Bitmap createBitmap = Bitmap.createBitmap(800, 800, Bitmap.Config.RGB_565);
        Canvas canvas = new Canvas(createBitmap);
        canvas.drawColor(-1);
        Log.i("jia", iArr.toString());
        for (int[] iArr2 : iArr) {
            canvas.drawBitmap(bitmap, iArr2[0], iArr2[1], (Paint) null);
        }
        return createBitmap;
    }

    public static Bitmap convertScalc(Bitmap bitmap) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int i = height / width;
        if (i == 1.5d) {
            return bitmap;
        }
        int i2 = width / height;
        if (i2 == 1.5d) {
            return bitmap;
        }
        if (height > width) {
            double d = i;
            if (d > 1.5d) {
                int i3 = ((int) (width * 1.5d)) + 2;
                return combineTwoBitmap(i3, height, (i3 - i3) / 2, 0, bitmap);
            }
            if (d < 1.5d) {
                int i4 = ((int) (height * 1.5d)) + 2;
                return combineTwoBitmap(width, i4, 0, (i4 - height) / 2, bitmap);
            }
        } else {
            double d2 = i2;
            if (d2 > 1.5d) {
                int i5 = ((int) (height * 1.5d)) + 2;
                return combineTwoBitmap(width, i5, 0, (i5 - height) / 2, bitmap);
            }
            if (d2 < 1.5d) {
                int i6 = ((int) (width * 1.5d)) + 2;
                return combineTwoBitmap(i6, height, (i6 - i6) / 2, 0, bitmap);
            }
        }
        return null;
    }

    public static Bitmap convertScalcL(Bitmap bitmap) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        if (height / width == 1.5d || width / height == 1.5d) {
            return bitmap;
        }
        if (height == width) {
            int i = (int) (height * 1.5d);
            return combineTwoBitmap(i, height, (i - width) / 2, 0, bitmap);
        }
        if (height > width) {
            double d = height / width;
            if (d > 1.5d) {
                int i2 = (int) (height / 1.5d);
                return combineTwoBitmap(i2, height, (i2 - width) / 2, 0, bitmap);
            }
            if (d >= 1.5d) {
                return bitmap;
            }
            int i3 = (int) (width * 1.5d);
            return combineTwoBitmap(width, i3, 0, (i3 - height) / 2, bitmap);
        }
        double d2 = width / height;
        if (d2 > 1.5d) {
            int i4 = (int) (width / 1.5d);
            return combineTwoBitmap(width, i4, 0, (i4 - height) / 2, bitmap);
        }
        if (d2 >= 1.5d) {
            return bitmap;
        }
        int i5 = (int) (height * 1.5d);
        return combineTwoBitmap(i5, height, (i5 - width) / 2, 0, bitmap);
    }

    public static Bitmap convertScalcL2(Bitmap bitmap, int i, int i2, int i3) {
        return combineTwoBitmap(i, i2, ((i - bitmap.getWidth()) / 2) + i3, (i2 - bitmap.getHeight()) / 2, bitmap);
    }

    /* JADX WARN: Code restructure failed: missing block: B:14:0x001e, code lost:
    
        if (r0 > r1) goto L6;
     */
    /* JADX WARN: Code restructure failed: missing block: B:4:0x0014, code lost:
    
        if (r0 > r1) goto L6;
     */
    /* JADX WARN: Code restructure failed: missing block: B:5:0x0016, code lost:
    
        r0 = r1;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public static Bitmap convertScalcL3(Bitmap bitmap) {
        float f;
        float f2;
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        if (width > height) {
            f = 1800.0f / width;
            f2 = 1200.0f / height;
        } else {
            f = 1800.0f / height;
            f2 = 1200.0f / width;
        }
        Matrix matrix = new Matrix();
        matrix.postScale(f, f);
        Bitmap createBitmap = Bitmap.createBitmap(bitmap, 0, 0, width, height, matrix, true);
        if (createBitmap.getWidth() > createBitmap.getHeight()) {
            return combineTwoBitmap(1818, 1212, (1818 - createBitmap.getWidth()) / 2, (1212 - createBitmap.getHeight()) / 2, createBitmap);
        }
        return combineTwoBitmap(1212, 1818, (1212 - createBitmap.getWidth()) / 2, (1818 - createBitmap.getHeight()) / 2, createBitmap);
    }

    /* JADX WARN: Code restructure failed: missing block: B:15:0x0021, code lost:
    
        if (r0 > r1) goto L10;
     */
    /* JADX WARN: Code restructure failed: missing block: B:4:0x0014, code lost:
    
        if (r0 > r1) goto L10;
     */
    /* JADX WARN: Code restructure failed: missing block: B:5:0x0017, code lost:
    
        r0 = r1;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public static Bitmap convertScalcLBigForHalf(Bitmap bitmap) {
        float f;
        float f2;
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        if (width > height) {
            f = 900.0f / width;
            f2 = 900.0f / height;
        } else {
            f = 900.0f / height;
            f2 = 900.0f / width;
        }
        Matrix matrix = new Matrix();
        matrix.postScale(f, f);
        Bitmap createBitmap = Bitmap.createBitmap(bitmap, 0, 0, width, height, matrix, true);
        return (((float) createBitmap.getWidth()) == 900.0f && ((float) createBitmap.getHeight()) == 900.0f) ? createBitmap : combineTwoBitmap(900, 900, (900 - createBitmap.getWidth()) / 2, (900 - createBitmap.getHeight()) / 2, createBitmap);
    }

    /* JADX WARN: Code restructure failed: missing block: B:15:0x0020, code lost:
    
        if (r0 > r1) goto L6;
     */
    /* JADX WARN: Code restructure failed: missing block: B:4:0x0014, code lost:
    
        if (r0 > r1) goto L6;
     */
    /* JADX WARN: Code restructure failed: missing block: B:5:0x0016, code lost:
    
        r0 = r1;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public static Bitmap convertScalcLForHalf(Bitmap bitmap) {
        float f;
        float f2;
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        if (width > height) {
            f = 900.0f / width;
            f2 = 900.0f / height;
        } else {
            f = 900.0f / height;
            f2 = 900.0f / width;
        }
        Matrix matrix = new Matrix();
        matrix.postScale(f, f);
        Bitmap createBitmap = Bitmap.createBitmap(bitmap, 0, 0, width, height, matrix, true);
        return (((float) createBitmap.getWidth()) == 900.0f && ((float) createBitmap.getHeight()) == 900.0f) ? createBitmap : combineTwoBitmap(900, 900, (900 - createBitmap.getWidth()) / 2, (900 - createBitmap.getHeight()) / 2, createBitmap);
    }

    public static Bitmap convertScalcJ(Bitmap bitmap, float f) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        float f2 = height;
        float f3 = width;
        float f4 = f2 / f3;
        if (f4 == f) {
            return bitmap;
        }
        if (f4 < f) {
            int i = (int) (f3 * f);
            return combineTwoBitmap(width, i, 0, (i - height) / 2, bitmap);
        }
        int i2 = (int) (f2 / f);
        return combineTwoBitmap(i2, height, (i2 - width) / 2, 0, bitmap);
    }

    private static Bitmap combineTwoBitmap(int i, int i2, int i3, int i4, Bitmap bitmap) {
        Bitmap createBitmap = Bitmap.createBitmap(i, i2, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        canvas.drawColor(-1);
        canvas.drawBitmap(bitmap, i3, i4, (Paint) null);
        return createBitmap;
    }

    public static Bitmap convertBeforePrint(Bitmap bitmap) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        double d = height;
        double d2 = width;
        double d3 = d2 * 1.5d;
        if (d == d3) {
            return bitmap;
        }
        double d4 = d * 1.5d;
        if (d2 == d4) {
            return bitmap;
        }
        if (height == width) {
            return convertScalcL2(bitmap, (int) (d / 1.5d), height, 0);
        }
        if (height > width) {
            double d5 = height / width;
            if (d5 > 1.5d) {
                return convertScalcL2(bitmap, width, (int) d3, 0);
            }
            return d5 < 1.5d ? convertScalcL2(bitmap, (int) (d / 1.5d), height, 0) : bitmap;
        }
        double d6 = width / height;
        if (d6 > 1.5d) {
            return convertScalcL2(bitmap, (int) d4, height, 0);
        }
        return d6 < 1.5d ? convertScalcL2(bitmap, width, (int) (d2 / 1.5d), 0) : bitmap;
    }
}
