package com.hannto.avocado.lib;

import com.hannto.avocado.lib.wlan.InterfaceC0019a;

/* loaded from: classes.dex */
class b implements InterfaceC0019a {
    final /* synthetic */ c a;

    /* JADX INFO: Access modifiers changed from: package-private */
    public b(c cVar) {
        this.a = cVar;
    }

    @Override // com.hannto.avocado.lib.wlan.InterfaceC0019a
    public void onAuthenticated(boolean z) {
        this.a.a.onAuthenticated(z);
    }

    @Override // com.hannto.avocado.lib.wlan.InterfaceC0019a
    public void onDeviceConnectWlan(boolean z, byte[] bArr) {
        this.a.a.onDeviceConnectWlan(z, bArr);
    }

    @Override // com.hannto.avocado.lib.wlan.InterfaceC0019a
    public void onSendInfo(boolean z) {
        this.a.a.onSendInfo(z);
    }
}
