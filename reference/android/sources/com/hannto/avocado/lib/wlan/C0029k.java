package com.hannto.avocado.lib.wlan;

import android.os.Handler;
import com.clj.fastble.callback.BleWriteCallback;
import com.clj.fastble.exception.BleException;
import com.clj.fastble.utils.HexUtil;
import com.orhanobut.logger.Logger;

/* JADX INFO: Access modifiers changed from: package-private */
/* renamed from: com.hannto.avocado.lib.wlan.k, reason: case insensitive filesystem */
/* loaded from: classes.dex */
public class C0029k extends BleWriteCallback {
    final /* synthetic */ C0042y a;

    /* JADX INFO: Access modifiers changed from: package-private */
    public C0029k(C0042y c0042y) {
        this.a = c0042y;
    }

    @Override // com.clj.fastble.callback.BleWriteCallback
    public void onWriteFailure(BleException bleException) {
        InterfaceC0019a interfaceC0019a;
        Logger.e(bleException.toString(), new Object[0]);
        interfaceC0019a = this.a.b;
        interfaceC0019a.onAuthenticated(false);
    }

    @Override // com.clj.fastble.callback.BleWriteCallback
    public void onWriteSuccess(int i, int i2, byte[] bArr) {
        Handler handler;
        Logger.e("write success, current: " + i + " total: " + i2 + " justWrite: " + HexUtil.formatHexString(bArr, true), new Object[0]);
        handler = this.a.o;
        handler.postDelayed(new RunnableC0028j(this), 50L);
    }
}
