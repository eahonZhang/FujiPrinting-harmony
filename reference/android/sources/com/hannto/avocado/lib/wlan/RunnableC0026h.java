package com.hannto.avocado.lib.wlan;

/* renamed from: com.hannto.avocado.lib.wlan.h, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0026h implements Runnable {
    final /* synthetic */ C0027i a;

    /* JADX INFO: Access modifiers changed from: package-private */
    public RunnableC0026h(C0027i c0027i) {
        this.a = c0027i;
    }

    @Override // java.lang.Runnable
    public void run() {
        boolean z;
        InterfaceC0019a interfaceC0019a;
        z = this.a.a.t;
        if (z) {
            return;
        }
        this.a.a.s = true;
        interfaceC0019a = this.a.a.b;
        interfaceC0019a.onAuthenticated(false);
    }
}
