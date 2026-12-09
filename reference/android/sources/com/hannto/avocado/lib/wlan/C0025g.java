package com.hannto.avocado.lib.wlan;

import android.os.Handler;
import com.clj.fastble.callback.BleNotifyCallback;
import com.clj.fastble.exception.BleException;
import com.clj.fastble.utils.HexUtil;
import com.orhanobut.logger.Logger;

/* JADX INFO: Access modifiers changed from: package-private */
/* renamed from: com.hannto.avocado.lib.wlan.g, reason: case insensitive filesystem */
/* loaded from: classes.dex */
public class C0025g extends BleNotifyCallback {
    final /* synthetic */ C0042y a;

    /* JADX INFO: Access modifiers changed from: package-private */
    public C0025g(C0042y c0042y) {
        this.a = c0042y;
    }

    /* JADX WARN: Incorrect condition in loop: B:10:0x0072 */
    @Override // com.clj.fastble.callback.BleNotifyCallback
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public void onCharacteristicChanged(byte[] bArr) {
        boolean z;
        byte[] bArr2;
        byte[] bArr3;
        byte[] bArr4;
        byte[] bArr5;
        byte[] bArr6;
        InterfaceC0019a interfaceC0019a;
        byte[] bArr7;
        Handler handler;
        byte[] bArr8;
        byte[] bArr9;
        InterfaceC0019a interfaceC0019a2;
        Logger.e(HexUtil.formatHexString(bArr, true), new Object[0]);
        z = this.a.s;
        if (z) {
            Logger.e("等待notify结果已超时，不再处理", new Object[0]);
            return;
        }
        this.a.t = true;
        com.hannto.avocado.lib.a.b bVar = new com.hannto.avocado.lib.a.b();
        bArr2 = this.a.l;
        bArr3 = this.a.k;
        bVar.b(bArr2, bArr3);
        this.a.r = bVar.a(bArr);
        StringBuilder sb = new StringBuilder("temp2 = ");
        bArr4 = this.a.r;
        sb.append(HexUtil.formatHexString(bArr4));
        Logger.e(sb.toString(), new Object[0]);
        bArr5 = this.a.q;
        int length = bArr5.length;
        bArr6 = this.a.r;
        if (length != bArr6.length) {
            Logger.e("长度不等", new Object[0]);
            interfaceC0019a = this.a.b;
            interfaceC0019a.onAuthenticated(false);
            return;
        }
        for (int i = 0; i < bArr7.length; i++) {
            bArr8 = this.a.q;
            byte b = bArr8[i];
            bArr9 = this.a.r;
            if (b != bArr9[i]) {
                Logger.e("temp1 != temp2", new Object[0]);
                interfaceC0019a2 = this.a.b;
                interfaceC0019a2.onAuthenticated(false);
                return;
            }
        }
        handler = this.a.o;
        handler.postDelayed(new RunnableC0024f(this), 50L);
    }

    @Override // com.clj.fastble.callback.BleNotifyCallback
    public void onNotifyFailure(BleException bleException) {
        InterfaceC0019a interfaceC0019a;
        Logger.e(bleException.toString(), new Object[0]);
        interfaceC0019a = this.a.b;
        interfaceC0019a.onAuthenticated(false);
    }

    @Override // com.clj.fastble.callback.BleNotifyCallback
    public void onNotifySuccess() {
        Handler handler;
        Logger.e("notify success", new Object[0]);
        handler = this.a.o;
        handler.postDelayed(new RunnableC0023e(this), 100L);
    }
}
