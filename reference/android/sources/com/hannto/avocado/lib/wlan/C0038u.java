package com.hannto.avocado.lib.wlan;

import com.hannto.avocado.lib.wlan.C0042y;

/* renamed from: com.hannto.avocado.lib.wlan.u, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class C0038u implements C0042y.a {
    final /* synthetic */ C0039v a;

    /* JADX INFO: Access modifiers changed from: package-private */
    public C0038u(C0039v c0039v) {
        this.a = c0039v;
    }

    @Override // com.hannto.avocado.lib.wlan.C0042y.a
    public void a(boolean z) {
        InterfaceC0019a interfaceC0019a;
        byte[] bArr;
        if (!z) {
            interfaceC0019a = this.a.a.a.b;
            interfaceC0019a.onSendInfo(false);
        } else {
            C0042y c0042y = this.a.a.a;
            bArr = c0042y.y;
            c0042y.a(bArr, new C0037t(this));
        }
    }
}
