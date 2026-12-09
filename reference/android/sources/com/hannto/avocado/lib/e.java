package com.hannto.avocado.lib;

import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public class e implements NsdManager.ResolveListener {
    final /* synthetic */ WlanDiscoverCallback a;
    final /* synthetic */ AvocadoManager b;

    /* JADX INFO: Access modifiers changed from: package-private */
    public e(AvocadoManager avocadoManager, WlanDiscoverCallback wlanDiscoverCallback) {
        this.b = avocadoManager;
        this.a = wlanDiscoverCallback;
    }

    @Override // android.net.nsd.NsdManager.ResolveListener
    public void onResolveFailed(NsdServiceInfo nsdServiceInfo, int i) {
        int i2;
        if (i != 0) {
            if (i == 3) {
                i2 = this.b.j;
                if (i2 < 3) {
                    AvocadoManager.d(this.b);
                    this.b.a(nsdServiceInfo, this.a);
                    return;
                }
                this.b.j = 0;
            } else if (i != 4) {
                return;
            }
        }
        this.a.onResolveFailed(nsdServiceInfo, i);
    }

    @Override // android.net.nsd.NsdManager.ResolveListener
    public void onServiceResolved(NsdServiceInfo nsdServiceInfo) {
        String str = new String(nsdServiceInfo.getAttributes().get("pid"));
        if (AvocadoManager.PRODUCT_ID_STRING.equals(str) || AvocadoManager.AVOCADO_PRODUCT_ID_STRING.equals(str)) {
            this.a.onServiceResolved(nsdServiceInfo);
        }
    }
}
