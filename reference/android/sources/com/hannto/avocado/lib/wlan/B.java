package com.hannto.avocado.lib.wlan;

import com.hannto.laser.HanntoError;
import com.hannto.laser.i;

/* loaded from: classes.dex */
public class B extends com.hannto.laser.g<Boolean> {
    private final Object k;
    private String l;
    private int m;
    private ProgressListener n;
    private i.b<Boolean> o;

    public B(String str, int i, ProgressListener progressListener, i.b<Boolean> bVar, i.a aVar) {
        super(aVar);
        this.k = new Object();
        this.o = bVar;
        this.n = progressListener;
        this.l = str;
        this.m = i;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.hannto.laser.g
    public com.hannto.laser.i<Boolean> a(com.hannto.laser.f fVar) {
        try {
            byte[] bArr = fVar.a;
            return (bArr != null && bArr.length == 1 && bArr[0] == 1) ? com.hannto.laser.i.a(true) : (bArr != null && bArr.length == 1 && bArr[0] == 2) ? com.hannto.laser.i.a(new HanntoError("overtime")) : com.hannto.laser.i.a(new HanntoError("send file data error"));
        } catch (Exception e) {
            e.printStackTrace();
            return com.hannto.laser.i.a((HanntoError) new com.hannto.laser.l(e));
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.hannto.laser.g
    public void a(Boolean bool) {
        i.b<Boolean> bVar;
        synchronized (this.k) {
            bVar = this.o;
        }
        if (bVar != null) {
            bVar.a(bool);
        }
    }

    public String getPath() {
        return this.l;
    }

    public int h() {
        return this.m;
    }

    public ProgressListener i() {
        return this.n;
    }
}
