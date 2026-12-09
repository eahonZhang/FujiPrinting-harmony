package com.hannto.avocado.lib.wlan;

import com.hannto.avocado.lib.wlan.C0042y;

/* renamed from: com.hannto.avocado.lib.wlan.q, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class C0035q implements C0042y.a {
    final /* synthetic */ r a;

    /* JADX INFO: Access modifiers changed from: package-private */
    public C0035q(r rVar) {
        this.a = rVar;
    }

    @Override // com.hannto.avocado.lib.wlan.C0042y.a
    public void a(boolean z) {
        InterfaceC0019a interfaceC0019a;
        byte[] bArr;
        if (!z) {
            interfaceC0019a = this.a.a.a.a.a.a.a.b;
            interfaceC0019a.onSendInfo(false);
        } else {
            C0042y c0042y = this.a.a.a.a.a.a.a;
            bArr = c0042y.E;
            c0042y.a(bArr, new C0034p(this));
        }
    }
}
