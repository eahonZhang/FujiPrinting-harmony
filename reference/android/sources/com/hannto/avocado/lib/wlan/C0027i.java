package com.hannto.avocado.lib.wlan;

import android.os.Handler;
import com.clj.fastble.callback.BleWriteCallback;
import com.clj.fastble.exception.BleException;
import com.clj.fastble.utils.HexUtil;
import com.orhanobut.logger.Logger;
import javax.jmdns.impl.constants.DNSConstants;

/* JADX INFO: Access modifiers changed from: package-private */
/* renamed from: com.hannto.avocado.lib.wlan.i, reason: case insensitive filesystem */
/* loaded from: classes.dex */
public class C0027i extends BleWriteCallback {
    final /* synthetic */ C0042y a;

    /* JADX INFO: Access modifiers changed from: package-private */
    public C0027i(C0042y c0042y) {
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
        handler.postDelayed(new RunnableC0026h(this), DNSConstants.CLOSE_TIMEOUT);
    }
}
