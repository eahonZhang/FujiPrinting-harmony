package org.opencv.photo;

/* loaded from: classes2.dex */
public class TonemapMantiuk extends Tonemap {
    private static native void delete(long j);

    private static native float getSaturation_0(long j);

    private static native float getScale_0(long j);

    private static native void setSaturation_0(long j, float f);

    private static native void setScale_0(long j, float f);

    /* JADX INFO: Access modifiers changed from: protected */
    public TonemapMantiuk(long j) {
        super(j);
    }

    public float getSaturation() {
        return getSaturation_0(this.nativeObj);
    }

    public float getScale() {
        return getScale_0(this.nativeObj);
    }

    public void setSaturation(float f) {
        setSaturation_0(this.nativeObj, f);
    }

    public void setScale(float f) {
        setScale_0(this.nativeObj, f);
    }

    @Override // org.opencv.photo.Tonemap, org.opencv.core.Algorithm
    protected void finalize() throws Throwable {
        delete(this.nativeObj);
    }
}
