package org.opencv.objdetect;

import org.opencv.core.Algorithm;

/* loaded from: classes2.dex */
public class BaseCascadeClassifier extends Algorithm {
    private static native void delete(long j);

    protected BaseCascadeClassifier(long j) {
        super(j);
    }

    @Override // org.opencv.core.Algorithm
    protected void finalize() throws Throwable {
        delete(this.nativeObj);
    }
}
