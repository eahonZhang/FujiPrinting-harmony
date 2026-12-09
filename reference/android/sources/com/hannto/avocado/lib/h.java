package com.hannto.avocado.lib;

import android.os.Handler;
import com.hannto.laser.HanntoError;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public class h implements RequestListener {
    final /* synthetic */ SendFileListener a;
    final /* synthetic */ String b;
    final /* synthetic */ AvocadoManager c;

    /* JADX INFO: Access modifiers changed from: package-private */
    public h(AvocadoManager avocadoManager, SendFileListener sendFileListener, String str) {
        this.c = avocadoManager;
        this.a = sendFileListener;
        this.b = str;
    }

    @Override // com.hannto.avocado.lib.RequestListener
    public void onResponse(boolean z, JSONObject jSONObject, HanntoError hanntoError) {
        Handler handler;
        this.a.onCreated(z, jSONObject, hanntoError);
        if (z) {
            try {
                this.c.k = jSONObject.getJSONObject("result").getInt("job_id");
                handler = this.c.i;
                handler.postDelayed(new g(this), 50L);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }
}
