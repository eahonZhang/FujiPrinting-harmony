package org.opencv.ml;

import org.opencv.core.Mat;

/* loaded from: classes2.dex */
public class NormalBayesClassifier extends StatModel {
    private static native long create_0();

    private static native void delete(long j);

    private static native float predictProb_0(long j, long j2, long j3, long j4, int i);

    private static native float predictProb_1(long j, long j2, long j3, long j4);

    protected NormalBayesClassifier(long j) {
        super(j);
    }

    public static NormalBayesClassifier create() {
        return new NormalBayesClassifier(create_0());
    }

    public float predictProb(Mat mat, Mat mat2, Mat mat3, int i) {
        return predictProb_0(this.nativeObj, mat.nativeObj, mat2.nativeObj, mat3.nativeObj, i);
    }

    public float predictProb(Mat mat, Mat mat2, Mat mat3) {
        return predictProb_1(this.nativeObj, mat.nativeObj, mat2.nativeObj, mat3.nativeObj);
    }

    @Override // org.opencv.ml.StatModel, org.opencv.core.Algorithm
    protected void finalize() throws Throwable {
        delete(this.nativeObj);
    }
}
