package com.hannto.avocado.lib.wlan;

import com.hannto.avocado.lib.wlan.C0042y;

/* JADX INFO: Access modifiers changed from: package-private */
/* renamed from: com.hannto.avocado.lib.wlan.t, reason: case insensitive filesystem */
/* loaded from: classes.dex */
public class C0037t implements C0042y.a {
    final /* synthetic */ C0038u a;

    /* JADX INFO: Access modifiers changed from: package-private */
    public C0037t(C0038u c0038u) {
        this.a = c0038u;
    }

    @Override // com.hannto.avocado.lib.wlan.C0042y.a
    public void a(boolean z) {
        InterfaceC0019a interfaceC0019a;
        byte[] bArr;
        if (!z) {
            interfaceC0019a = this.a.a.a.a.b;
            interfaceC0019a.onSendInfo(false);
        } else {
            C0042y c0042y = this.a.a.a.a;
            bArr = c0042y.z;
            c0042y.a(bArr, new C0036s(this));
        }
    }
}
