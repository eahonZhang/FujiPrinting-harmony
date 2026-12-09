package com.hannto.avocado.lib.wlan;

import com.hannto.avocado.lib.wlan.C0042y;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public class r implements C0042y.a {
    final /* synthetic */ C0036s a;

    /* JADX INFO: Access modifiers changed from: package-private */
    public r(C0036s c0036s) {
        this.a = c0036s;
    }

    @Override // com.hannto.avocado.lib.wlan.C0042y.a
    public void a(boolean z) {
        InterfaceC0019a interfaceC0019a;
        byte[] bArr;
        if (!z) {
            interfaceC0019a = this.a.a.a.a.a.a.b;
            interfaceC0019a.onSendInfo(false);
        } else {
            C0042y c0042y = this.a.a.a.a.a.a;
            bArr = c0042y.D;
            c0042y.a(bArr, new C0035q(this));
        }
    }
}
