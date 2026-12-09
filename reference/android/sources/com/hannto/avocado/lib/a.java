package com.hannto.avocado.lib;

import com.clj.fastble.callback.BleScanCallback;
import com.clj.fastble.data.BleDevice;
import com.clj.fastble.utils.HexUtil;
import com.orhanobut.logger.Logger;
import java.util.List;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public class a extends BleScanCallback {
    final /* synthetic */ AvocadoBluetoothScanCallback a;
    final /* synthetic */ AvocadoManager b;

    /* JADX INFO: Access modifiers changed from: package-private */
    public a(AvocadoManager avocadoManager, AvocadoBluetoothScanCallback avocadoBluetoothScanCallback) {
        this.b = avocadoManager;
        this.a = avocadoBluetoothScanCallback;
    }

    @Override // com.clj.fastble.callback.BleScanCallback
    public void onLeScan(BleDevice bleDevice) {
        super.onLeScan(bleDevice);
    }

    @Override // com.clj.fastble.callback.BleScanCallback
    public void onScanFinished(List<BleDevice> list) {
        this.a.onScanFinished(list);
    }

    @Override // com.clj.fastble.callback.BleScanPresenterImp
    public void onScanStarted(boolean z) {
        this.a.onScanStarted(z);
    }

    /* JADX WARN: Code restructure failed: missing block: B:14:0x0085, code lost:
    
        if (r0 != false) goto L15;
     */
    @Override // com.clj.fastble.callback.BleScanPresenterImp
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public void onScanning(BleDevice bleDevice) {
        byte[] bArr;
        boolean a;
        byte[] bArr2;
        boolean a2;
        byte[] bArr3;
        boolean a3;
        byte[] bArr4;
        boolean a4;
        com.hannto.avocado.lib.b.a aVar = new com.hannto.avocado.lib.b.a(bleDevice.getScanRecord());
        if (aVar.d()) {
            Logger.e("已配网设备，忽略 bleDevice = " + bleDevice.getName() + " MAC = " + bleDevice.getMac(), new Object[0]);
            return;
        }
        byte[] b = aVar.b();
        byte[] c = aVar.c();
        AvocadoManager avocadoManager = this.b;
        bArr = AvocadoManager.c;
        a = avocadoManager.a(c, bArr);
        if (a) {
            Logger.w("HANNTO_ID " + HexUtil.formatHexString(bleDevice.getScanRecord()), new Object[0]);
        }
        AvocadoManager avocadoManager2 = this.b;
        bArr2 = AvocadoManager.c;
        a2 = avocadoManager2.a(c, bArr2);
        if (a2) {
            AvocadoManager avocadoManager3 = this.b;
            bArr3 = AvocadoManager.a;
            a3 = avocadoManager3.a(b, bArr3);
            if (!a3) {
                AvocadoManager avocadoManager4 = this.b;
                bArr4 = AvocadoManager.b;
                a4 = avocadoManager4.a(b, bArr4);
            }
            Logger.w("搜索到设备 " + bleDevice.getMac(), new Object[0]);
            this.a.onScanning(bleDevice);
            return;
        }
        Logger.i("搜索到其他设备 " + bleDevice.getName() + " MAC = " + bleDevice.getMac(), new Object[0]);
    }
}
