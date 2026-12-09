package com.hannto.avocado.lib;

import com.hannto.avocado.lib.wlan.ba;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public class f implements ConnectWlanDeviceCallback {
    final /* synthetic */ ConnectWlanDeviceCallback a;
    final /* synthetic */ String b;
    final /* synthetic */ AvocadoManager c;

    /* JADX INFO: Access modifiers changed from: package-private */
    public f(AvocadoManager avocadoManager, ConnectWlanDeviceCallback connectWlanDeviceCallback, String str) {
        this.c = avocadoManager;
        this.a = connectWlanDeviceCallback;
        this.b = str;
    }

    @Override // com.hannto.avocado.lib.ConnectWlanDeviceCallback
    public void onChannelActive(boolean z) {
        this.a.onChannelActive(z);
    }

    @Override // com.hannto.avocado.lib.ConnectWlanDeviceCallback
    public void onConnect(boolean z) {
        this.a.onConnect(z);
        if (z) {
            ba.d = this.b;
        }
    }
}
