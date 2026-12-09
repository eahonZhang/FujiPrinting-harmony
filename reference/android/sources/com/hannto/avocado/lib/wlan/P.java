package com.hannto.avocado.lib.wlan;

import com.hannto.avocado.lib.RequestListener;
import com.hannto.laser.i;
import org.json.JSONObject;

/* loaded from: classes.dex */
class P implements i.b<JSONObject> {
    final /* synthetic */ RequestListener a;

    /* JADX INFO: Access modifiers changed from: package-private */
    public P(RequestListener requestListener) {
        this.a = requestListener;
    }

    @Override // com.hannto.laser.i.b
    public void a(JSONObject jSONObject) {
        this.a.onResponse(true, jSONObject, null);
    }
}
