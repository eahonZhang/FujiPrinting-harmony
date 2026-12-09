package com.hannto.avocado.lib.wlan;

import com.hannto.avocado.lib.wlan.C0042y;

/* JADX INFO: Access modifiers changed from: package-private */
/* renamed from: com.hannto.avocado.lib.wlan.w, reason: case insensitive filesystem */
/* loaded from: classes.dex */
public class C0040w implements C0042y.a {
    final /* synthetic */ C0042y a;

    /* JADX INFO: Access modifiers changed from: package-private */
    public C0040w(C0042y c0042y) {
        this.a = c0042y;
    }

    @Override // com.hannto.avocado.lib.wlan.C0042y.a
    public void a(boolean z) {
        InterfaceC0019a interfaceC0019a;
        byte[] bArr;
        if (!z) {
            interfaceC0019a = this.a.b;
            interfaceC0019a.onSendInfo(false);
        } else {
            C0042y c0042y = this.a;
            bArr = c0042y.w;
            c0042y.a(bArr, new C0039v(this));
        }
    }
}
