package com.hannto.avocado.lib.wlan;

import android.os.Handler;
import com.clj.fastble.callback.BleReadCallback;
import com.clj.fastble.exception.BleException;
import com.clj.fastble.utils.HexUtil;
import com.orhanobut.logger.Logger;

/* JADX INFO: Access modifiers changed from: package-private */
/* renamed from: com.hannto.avocado.lib.wlan.m, reason: case insensitive filesystem */
/* loaded from: classes.dex */
public class C0031m extends BleReadCallback {
    final /* synthetic */ C0042y a;

    /* JADX INFO: Access modifiers changed from: package-private */
    public C0031m(C0042y c0042y) {
        this.a = c0042y;
    }

    @Override // com.clj.fastble.callback.BleReadCallback
    public void onReadFailure(BleException bleException) {
        InterfaceC0019a interfaceC0019a;
        Logger.e("读取数据失败 = " + bleException.toString(), new Object[0]);
        interfaceC0019a = this.a.b;
        interfaceC0019a.onAuthenticated(false);
    }

    @Override // com.clj.fastble.callback.BleReadCallback
    public void onReadSuccess(byte[] bArr) {
        byte[] bArr2;
        InterfaceC0019a interfaceC0019a;
        Handler handler;
        Logger.e("version 数据 = " + HexUtil.formatHexString(bArr, true), new Object[0]);
        com.hannto.avocado.lib.a.b bVar = new com.hannto.avocado.lib.a.b();
        bArr2 = this.a.m;
        bVar.c(bArr2);
        Logger.e("version = ".concat(new String(bVar.a(bArr))), new Object[0]);
        interfaceC0019a = this.a.b;
        interfaceC0019a.onAuthenticated(true);
        handler = this.a.o;
        handler.postDelayed(new RunnableC0030l(this), 50L);
    }
}
