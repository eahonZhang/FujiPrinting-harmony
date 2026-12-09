package com.hannto.avocado.lib.wlan;

/* renamed from: com.hannto.avocado.lib.wlan.o, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0033o implements Runnable {
    final /* synthetic */ C0034p a;

    /* JADX INFO: Access modifiers changed from: package-private */
    public RunnableC0033o(C0034p c0034p) {
        this.a = c0034p;
    }

    @Override // java.lang.Runnable
    public void run() {
        boolean z;
        InterfaceC0019a interfaceC0019a;
        z = this.a.a.a.a.a.a.a.a.a.t;
        if (z) {
            return;
        }
        this.a.a.a.a.a.a.a.a.a.s = true;
        interfaceC0019a = this.a.a.a.a.a.a.a.a.a.b;
        interfaceC0019a.onSendInfo(false);
    }
}
