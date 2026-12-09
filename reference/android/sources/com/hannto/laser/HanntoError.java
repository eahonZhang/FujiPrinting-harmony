package com.hannto.laser;

/* loaded from: classes.dex */
public class HanntoError extends Exception {
    private long a;
    public final f networkResponse;

    public HanntoError() {
        this.networkResponse = null;
    }

    public HanntoError(f fVar) {
        this.networkResponse = fVar;
    }

    public HanntoError(String str) {
        super(str);
        this.networkResponse = null;
    }

    public HanntoError(String str, Throwable th) {
        super(str, th);
        this.networkResponse = null;
    }

    public HanntoError(Throwable th) {
        super(th);
        this.networkResponse = null;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void a(long j) {
        this.a = j;
    }

    public long getNetworkTimeMs() {
        return this.a;
    }
}
