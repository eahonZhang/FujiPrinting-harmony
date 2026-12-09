package com.hannto.avocado.lib.wlan;

import android.content.Context;
import com.hannto.laser.i;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class ba {
    private static ca a = null;
    private static com.hannto.laser.h b = null;
    private static ba c = null;
    public static String d = "";

    public static ba a() {
        if (c == null) {
            synchronized (ba.class) {
                if (c == null) {
                    ca caVar = new ca();
                    a = caVar;
                    b = com.hannto.laser.c.f.a((Context) null, caVar);
                    c = new ba();
                }
            }
        }
        if (a != F.c().b()) {
            F.c().a(a);
        }
        return c;
    }

    public void a(String str, int i, ProgressListener progressListener, i.b<Boolean> bVar, i.a aVar) {
        b.a(new B(str, i, progressListener, bVar, aVar));
    }

    public void a(byte[] bArr, int i, i.b<JSONObject> bVar, i.a aVar) {
        b.a(new A(i, bArr, bVar, aVar));
    }
}
