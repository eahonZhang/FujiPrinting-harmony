package com.hannto.avocado.lib.wlan;

import com.clj.fastble.callback.BleWriteCallback;
import com.clj.fastble.exception.BleException;
import com.clj.fastble.utils.HexUtil;
import com.hannto.avocado.lib.wlan.C0042y;
import com.orhanobut.logger.Logger;

/* renamed from: com.hannto.avocado.lib.wlan.x, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class C0041x extends BleWriteCallback {
    final /* synthetic */ C0042y.a a;
    final /* synthetic */ C0042y b;

    /* JADX INFO: Access modifiers changed from: package-private */
    public C0041x(C0042y c0042y, C0042y.a aVar) {
        this.b = c0042y;
        this.a = aVar;
    }

    @Override // com.clj.fastble.callback.BleWriteCallback
    public void onWriteFailure(BleException bleException) {
        Logger.e(bleException.toString(), new Object[0]);
        this.a.a(false);
    }

    @Override // com.clj.fastble.callback.BleWriteCallback
    public void onWriteSuccess(int i, int i2, byte[] bArr) {
        Logger.e("write success, current: " + i + " total: " + i2 + " justWrite: " + HexUtil.formatHexString(bArr, true), new Object[0]);
        if (i == i2) {
            this.a.a(true);
        }
    }
}
