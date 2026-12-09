package org.opencv.features2d;

import org.opencv.core.MatOfFloat;
import org.opencv.core.MatOfInt;

/* loaded from: classes2.dex */
public class BRISK extends Feature2D {
    private static native long create_0(int i, int i2, float f);

    private static native long create_1();

    private static native long create_2(long j, long j2, float f, float f2, long j3);

    private static native long create_3(long j, long j2);

    private static native void delete(long j);

    protected BRISK(long j) {
        super(j);
    }

    public static BRISK create(int i, int i2, float f) {
        return new BRISK(create_0(i, i2, f));
    }

    public static BRISK create() {
        return new BRISK(create_1());
    }

    public static BRISK create(MatOfFloat matOfFloat, MatOfInt matOfInt, float f, float f2, MatOfInt matOfInt2) {
        return new BRISK(create_2(matOfFloat.nativeObj, matOfInt.nativeObj, f, f2, matOfInt2.nativeObj));
    }

    public static BRISK create(MatOfFloat matOfFloat, MatOfInt matOfInt) {
        return new BRISK(create_3(matOfFloat.nativeObj, matOfInt.nativeObj));
    }

    @Override // org.opencv.features2d.Feature2D, org.opencv.core.Algorithm
    protected void finalize() throws Throwable {
        delete(this.nativeObj);
    }
}
