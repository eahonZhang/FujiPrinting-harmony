package org.opencv.features2d;

/* loaded from: classes2.dex */
public class AKAZE extends Feature2D {
    public static final int DESCRIPTOR_KAZE = 3;
    public static final int DESCRIPTOR_KAZE_UPRIGHT = 2;
    public static final int DESCRIPTOR_MLDB = 5;
    public static final int DESCRIPTOR_MLDB_UPRIGHT = 4;

    private static native long create_0(int i, int i2, int i3, float f, int i4, int i5, int i6);

    private static native long create_1();

    private static native void delete(long j);

    private static native int getDescriptorChannels_0(long j);

    private static native int getDescriptorSize_0(long j);

    private static native int getDescriptorType_0(long j);

    private static native int getDiffusivity_0(long j);

    private static native int getNOctaveLayers_0(long j);

    private static native int getNOctaves_0(long j);

    private static native double getThreshold_0(long j);

    private static native void setDescriptorChannels_0(long j, int i);

    private static native void setDescriptorSize_0(long j, int i);

    private static native void setDescriptorType_0(long j, int i);

    private static native void setDiffusivity_0(long j, int i);

    private static native void setNOctaveLayers_0(long j, int i);

    private static native void setNOctaves_0(long j, int i);

    private static native void setThreshold_0(long j, double d);

    protected AKAZE(long j) {
        super(j);
    }

    public static AKAZE create(int i, int i2, int i3, float f, int i4, int i5, int i6) {
        return new AKAZE(create_0(i, i2, i3, f, i4, i5, i6));
    }

    public static AKAZE create() {
        return new AKAZE(create_1());
    }

    public double getThreshold() {
        return getThreshold_0(this.nativeObj);
    }

    public int getDescriptorChannels() {
        return getDescriptorChannels_0(this.nativeObj);
    }

    public int getDescriptorSize() {
        return getDescriptorSize_0(this.nativeObj);
    }

    public int getDescriptorType() {
        return getDescriptorType_0(this.nativeObj);
    }

    public int getDiffusivity() {
        return getDiffusivity_0(this.nativeObj);
    }

    public int getNOctaveLayers() {
        return getNOctaveLayers_0(this.nativeObj);
    }

    public int getNOctaves() {
        return getNOctaves_0(this.nativeObj);
    }

    public void setDescriptorChannels(int i) {
        setDescriptorChannels_0(this.nativeObj, i);
    }

    public void setDescriptorSize(int i) {
        setDescriptorSize_0(this.nativeObj, i);
    }

    public void setDescriptorType(int i) {
        setDescriptorType_0(this.nativeObj, i);
    }

    public void setDiffusivity(int i) {
        setDiffusivity_0(this.nativeObj, i);
    }

    public void setNOctaveLayers(int i) {
        setNOctaveLayers_0(this.nativeObj, i);
    }

    public void setNOctaves(int i) {
        setNOctaves_0(this.nativeObj, i);
    }

    public void setThreshold(double d) {
        setThreshold_0(this.nativeObj, d);
    }

    @Override // org.opencv.features2d.Feature2D, org.opencv.core.Algorithm
    protected void finalize() throws Throwable {
        delete(this.nativeObj);
    }
}
