package org.opencv.features2d;

/* loaded from: classes2.dex */
public class AgastFeatureDetector extends Feature2D {
    public static final int AGAST_5_8 = 0;
    public static final int AGAST_7_12d = 1;
    public static final int AGAST_7_12s = 2;
    public static final int NONMAX_SUPPRESSION = 10001;
    public static final int OAST_9_16 = 3;
    public static final int THRESHOLD = 10000;

    private static native long create_0(int i, boolean z, int i2);

    private static native long create_1();

    private static native void delete(long j);

    private static native boolean getNonmaxSuppression_0(long j);

    private static native int getThreshold_0(long j);

    private static native int getType_0(long j);

    private static native void setNonmaxSuppression_0(long j, boolean z);

    private static native void setThreshold_0(long j, int i);

    private static native void setType_0(long j, int i);

    protected AgastFeatureDetector(long j) {
        super(j);
    }

    public static AgastFeatureDetector create(int i, boolean z, int i2) {
        return new AgastFeatureDetector(create_0(i, z, i2));
    }

    public static AgastFeatureDetector create() {
        return new AgastFeatureDetector(create_1());
    }

    public boolean getNonmaxSuppression() {
        return getNonmaxSuppression_0(this.nativeObj);
    }

    public int getThreshold() {
        return getThreshold_0(this.nativeObj);
    }

    public int getType() {
        return getType_0(this.nativeObj);
    }

    public void setNonmaxSuppression(boolean z) {
        setNonmaxSuppression_0(this.nativeObj, z);
    }

    public void setThreshold(int i) {
        setThreshold_0(this.nativeObj, i);
    }

    public void setType(int i) {
        setType_0(this.nativeObj, i);
    }

    @Override // org.opencv.features2d.Feature2D, org.opencv.core.Algorithm
    protected void finalize() throws Throwable {
        delete(this.nativeObj);
    }
}
