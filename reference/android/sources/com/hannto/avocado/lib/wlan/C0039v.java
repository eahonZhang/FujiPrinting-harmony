package com.hannto.avocado.lib.wlan;

import com.hannto.avocado.lib.wlan.C0042y;

/* JADX INFO: Access modifiers changed from: package-private */
/* renamed from: com.hannto.avocado.lib.wlan.v, reason: case insensitive filesystem */
/* loaded from: classes.dex */
public class C0039v implements C0042y.a {
    final /* synthetic */ C0040w a;

    /* JADX INFO: Access modifiers changed from: package-private */
    public C0039v(C0040w c0040w) {
        this.a = c0040w;
    }

    @Override // com.hannto.avocado.lib.wlan.C0042y.a
    public void a(boolean z) {
        InterfaceC0019a interfaceC0019a;
        byte[] bArr;
        if (!z) {
            interfaceC0019a = this.a.a.b;
            interfaceC0019a.onSendInfo(false);
        } else {
            C0042y c0042y = this.a.a;
            bArr = c0042y.x;
            c0042y.a(bArr, new C0038u(this));
        }
    }
}
