package com.hannto.avocado.lib.wlan;

import android.os.Handler;
import com.hannto.avocado.lib.wlan.C0042y;
import com.orhanobut.logger.Logger;
import javax.jmdns.impl.constants.DNSConstants;

/* JADX INFO: Access modifiers changed from: package-private */
/* renamed from: com.hannto.avocado.lib.wlan.p, reason: case insensitive filesystem */
/* loaded from: classes.dex */
public class C0034p implements C0042y.a {
    final /* synthetic */ C0035q a;

    /* JADX INFO: Access modifiers changed from: package-private */
    public C0034p(C0035q c0035q) {
        this.a = c0035q;
    }

    @Override // com.hannto.avocado.lib.wlan.C0042y.a
    public void a(boolean z) {
        InterfaceC0019a interfaceC0019a;
        Handler handler;
        if (z) {
            Logger.e("发送数据结束", new Object[0]);
            interfaceC0019a = this.a.a.a.a.a.a.a.a.b;
            interfaceC0019a.onSendInfo(true);
            handler = this.a.a.a.a.a.a.a.a.o;
            handler.postDelayed(new RunnableC0033o(this), DNSConstants.CLOSE_TIMEOUT);
        }
    }
}
