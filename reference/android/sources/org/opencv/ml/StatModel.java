package org.opencv.ml;

import org.opencv.core.Algorithm;
import org.opencv.core.Mat;

/* loaded from: classes2.dex */
public class StatModel extends Algorithm {
    public static final int COMPRESSED_INPUT = 2;
    public static final int PREPROCESSED_INPUT = 4;
    public static final int RAW_OUTPUT = 1;
    public static final int UPDATE_MODEL = 1;

    private static native float calcError_0(long j, long j2, boolean z, long j3);

    private static native void delete(long j);

    private static native boolean empty_0(long j);

    private static native int getVarCount_0(long j);

    private static native boolean isClassifier_0(long j);

    private static native boolean isTrained_0(long j);

    private static native float predict_0(long j, long j2, long j3, int i);

    private static native float predict_1(long j, long j2);

    private static native boolean train_0(long j, long j2, int i, long j3);

    private static native boolean train_1(long j, long j2, int i);

    private static native boolean train_2(long j, long j2);

    /* JADX INFO: Access modifiers changed from: protected */
    public StatModel(long j) {
        super(j);
    }

    public boolean empty() {
        return empty_0(this.nativeObj);
    }

    public boolean isClassifier() {
        return isClassifier_0(this.nativeObj);
    }

    public boolean isTrained() {
        return isTrained_0(this.nativeObj);
    }

    public boolean train(Mat mat, int i, Mat mat2) {
        return train_0(this.nativeObj, mat.nativeObj, i, mat2.nativeObj);
    }

    public boolean train(TrainData trainData, int i) {
        return train_1(this.nativeObj, trainData.nativeObj, i);
    }

    public boolean train(TrainData trainData) {
        return train_2(this.nativeObj, trainData.nativeObj);
    }

    public float calcError(TrainData trainData, boolean z, Mat mat) {
        return calcError_0(this.nativeObj, trainData.nativeObj, z, mat.nativeObj);
    }

    public float predict(Mat mat, Mat mat2, int i) {
        return predict_0(this.nativeObj, mat.nativeObj, mat2.nativeObj, i);
    }

    public float predict(Mat mat) {
        return predict_1(this.nativeObj, mat.nativeObj);
    }

    public int getVarCount() {
        return getVarCount_0(this.nativeObj);
    }

    @Override // org.opencv.core.Algorithm
    protected void finalize() throws Throwable {
        delete(this.nativeObj);
    }
}
