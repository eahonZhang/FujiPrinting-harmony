package com.hannto.avocado.lib;

import android.bluetooth.BluetoothGatt;
import com.clj.fastble.callback.BleGattCallback;
import com.clj.fastble.data.BleDevice;
import com.clj.fastble.exception.BleException;
import com.hannto.avocado.lib.wlan.C0042y;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public class c extends BleGattCallback {
    final /* synthetic */ AvocadoConfigureCallback a;
    final /* synthetic */ String b;
    final /* synthetic */ String c;
    final /* synthetic */ AvocadoManager d;

    /* JADX INFO: Access modifiers changed from: package-private */
    public c(AvocadoManager avocadoManager, AvocadoConfigureCallback avocadoConfigureCallback, String str, String str2) {
        this.d = avocadoManager;
        this.a = avocadoConfigureCallback;
        this.b = str;
        this.c = str2;
    }

    @Override // com.clj.fastble.callback.BleGattCallback
    public void onConnectFail(BleDevice bleDevice, BleException bleException) {
        this.a.onConnected(false, bleDevice, bleException);
    }

    @Override // com.clj.fastble.callback.BleGattCallback
    public void onConnectSuccess(BleDevice bleDevice, BluetoothGatt bluetoothGatt, int i) {
        this.a.onConnected(true, bleDevice, null);
        new C0042y(bleDevice, this.b, this.c, new b(this)).a();
    }

    @Override // com.clj.fastble.callback.BleGattCallback
    public void onDisConnected(boolean z, BleDevice bleDevice, BluetoothGatt bluetoothGatt, int i) {
    }

    @Override // com.clj.fastble.callback.BleGattCallback
    public void onStartConnect() {
        this.a.onStartConnect();
    }
}
