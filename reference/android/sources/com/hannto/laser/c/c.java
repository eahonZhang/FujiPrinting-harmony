package com.hannto.laser.c;

import android.os.SystemClock;
import com.hannto.laser.HanntoError;
import com.hannto.laser.k;
import com.hannto.laser.m;
import java.io.IOException;
import java.net.SocketTimeoutException;

/* loaded from: classes.dex */
public class c implements com.hannto.laser.d {
    private final e a;
    protected final b b;

    public c(e eVar) {
        this(eVar, new b(16));
    }

    public c(e eVar, b bVar) {
        this.a = eVar;
        this.b = bVar;
    }

    private static void a(String str, com.hannto.laser.g<?> gVar, HanntoError hanntoError) {
        k c = gVar.c();
        gVar.d();
        try {
            c.a(hanntoError);
        } catch (HanntoError e) {
            throw e;
        }
    }

    @Override // com.hannto.laser.d
    public com.hannto.laser.f a(com.hannto.laser.g<?> gVar) {
        HanntoError mVar;
        String str;
        byte[] bArr;
        long elapsedRealtime = SystemClock.elapsedRealtime();
        while (true) {
            try {
                try {
                    bArr = this.a.a(gVar).a();
                } catch (IOException unused) {
                    bArr = null;
                }
                try {
                    SystemClock.elapsedRealtime();
                    return new com.hannto.laser.f(bArr, SystemClock.elapsedRealtime() - elapsedRealtime);
                } catch (IOException unused2) {
                    str = "IOException";
                    if (bArr != null) {
                        new com.hannto.laser.f(bArr, SystemClock.elapsedRealtime() - elapsedRealtime);
                        mVar = new HanntoError();
                    } else {
                        mVar = new HanntoError();
                    }
                    a(str, gVar, mVar);
                }
            } catch (SocketTimeoutException unused3) {
                mVar = new m();
                str = "socket";
            }
            a(str, gVar, mVar);
        }
    }
}
