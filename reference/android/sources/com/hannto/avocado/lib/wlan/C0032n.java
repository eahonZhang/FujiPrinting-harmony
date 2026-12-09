package com.hannto.avocado.lib.wlan;

import com.clj.fastble.BleManager;
import com.clj.fastble.callback.BleNotifyCallback;
import com.clj.fastble.data.BleDevice;
import com.clj.fastble.exception.BleException;
import com.clj.fastble.utils.HexUtil;
import com.orhanobut.logger.Logger;

/* JADX INFO: Access modifiers changed from: package-private */
/* renamed from: com.hannto.avocado.lib.wlan.n, reason: case insensitive filesystem */
/* loaded from: classes.dex */
public class C0032n extends BleNotifyCallback {
    final /* synthetic */ C0042y a;

    /* JADX INFO: Access modifiers changed from: package-private */
    public C0032n(C0042y c0042y) {
        this.a = c0042y;
    }

    @Override // com.clj.fastble.callback.BleNotifyCallback
    public void onCharacteristicChanged(byte[] bArr) {
        boolean z;
        BleDevice bleDevice;
        InterfaceC0019a interfaceC0019a;
        BleDevice bleDevice2;
        InterfaceC0019a interfaceC0019a2;
        Logger.e("收到最后的确认 = " + HexUtil.formatHexString(bArr, true), new Object[0]);
        z = this.a.s;
        if (z) {
            Logger.e("等待notify结果已超时2，不再处理", new Object[0]);
            return;
        }
        this.a.t = true;
        if (bArr != null) {
            if (bArr.length >= 1 && bArr[0] == 1) {
                Logger.e("连接中", new Object[0]);
            } else if (bArr.length >= 1 && bArr[0] == 2) {
                Logger.e("连接成功", new Object[0]);
                BleManager bleManager = BleManager.getInstance();
                bleDevice = this.a.c;
                if (bleManager.isConnected(bleDevice)) {
                    BleManager bleManager2 = BleManager.getInstance();
                    bleDevice2 = this.a.c;
                    bleManager2.disconnect(bleDevice2);
                }
                interfaceC0019a = this.a.b;
                interfaceC0019a.onDeviceConnectWlan(true, bArr);
                return;
            }
            interfaceC0019a2 = this.a.b;
            interfaceC0019a2.onDeviceConnectWlan(false, bArr);
        }
    }

    @Override // com.clj.fastble.callback.BleNotifyCallback
    public void onNotifyFailure(BleException bleException) {
        InterfaceC0019a interfaceC0019a;
        Logger.e(bleException.toString(), new Object[0]);
        interfaceC0019a = this.a.b;
        interfaceC0019a.onSendInfo(false);
    }

    @Override // com.clj.fastble.callback.BleNotifyCallback
    public void onNotifySuccess() {
        Logger.e("notify success", new Object[0]);
        this.a.h();
    }
}
