package com.hannto.avocado.lib.wlan;

import com.hannto.laser.HanntoError;
import com.hannto.laser.i;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class A extends com.hannto.laser.g<JSONObject> {
    private final Object k;
    private int l;
    private i.b<JSONObject> m;

    public A(int i, byte[] bArr, i.b<JSONObject> bVar, i.a aVar) {
        super(i, bArr, aVar);
        this.k = new Object();
        this.l = i;
        this.m = bVar;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.hannto.laser.g
    public com.hannto.laser.i<JSONObject> a(com.hannto.laser.f fVar) {
        try {
            byte[] c = new com.hannto.laser.b.a(fVar.a, false, false).c();
            com.hannto.avocado.lib.a.b bVar = new com.hannto.avocado.lib.a.b();
            bVar.a(ba.d);
            return com.hannto.laser.i.a(new JSONObject(new String(bVar.a(c))));
        } catch (JSONException e) {
            e.printStackTrace();
            return com.hannto.laser.i.a((HanntoError) new com.hannto.laser.l(e));
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.hannto.laser.g
    public void a(JSONObject jSONObject) {
        i.b<JSONObject> bVar;
        synchronized (this.k) {
            bVar = this.m;
        }
        if (bVar != null) {
            bVar.a(jSONObject);
        }
    }

    public int h() {
        return this.l;
    }
}
