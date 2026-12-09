package com.hannto.avocado.lib.wlan;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattService;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import com.clj.fastble.BleManager;
import com.clj.fastble.data.BleDevice;
import com.clj.fastble.utils.HexUtil;
import com.orhanobut.logger.Logger;
import io.netty.handler.codec.memcache.binary.BinaryMemcacheOpcodes;
import io.netty.internal.tcnative.CertificateRequestedCallback;
import java.util.List;
import java.util.Random;

/* renamed from: com.hannto.avocado.lib.wlan.y, reason: case insensitive filesystem */
/* loaded from: classes.dex */
public class C0042y {
    private String B;
    private String C;
    private byte[] E;
    private InterfaceC0019a b;
    private BleDevice c;
    private BluetoothGattService d;
    private BluetoothGatt e;
    private String f;
    private String g;
    private String h;
    private byte[] i;
    private com.hannto.avocado.lib.b.a j;
    private byte[] k;
    private byte[] l;
    private List<BluetoothGattCharacteristic> n;
    private byte[] q;
    private byte[] r;
    private final String a = "ConnectWlanUtils";
    private byte[] m = new byte[12];
    private Handler o = new Handler(Looper.getMainLooper());
    private byte[] p = {-112, -54, -123, -34};
    private boolean s = false;
    private boolean t = false;
    private byte[] u = {-6, 84, -85, -110};
    private byte[] v = {8, 0, -40, -79, -97, BinaryMemcacheOpcodes.STAT, 0, 0, 0, 0};
    private byte[] w = {4, 5, Byte.MIN_VALUE, 112, 0, 0};
    private byte[] x = {3, 6, 0, 0, 0};
    private byte[] y = {13, 7, CertificateRequestedCallback.TLS_CT_RSA_FIXED_ECDH, 115, 105, 97, 47, 83, 104, 97, 110, 103, 104, 97, 105};
    private byte[] z = {3, 8, 97, 112, 112};
    private byte[] A = {10, 9, 83, 107, 75, 111, 103, 101, 50, 89, 109, 56};
    private byte[] D = "602".getBytes();

    /* renamed from: com.hannto.avocado.lib.wlan.y$a */
    /* loaded from: classes.dex */
    public interface a {
        void a(boolean z);
    }

    public C0042y(BleDevice bleDevice, String str, String str2, InterfaceC0019a interfaceC0019a) {
        this.B = "602";
        this.C = "15067978550";
        this.E = this.C.getBytes();
        this.c = bleDevice;
        this.b = interfaceC0019a;
        this.B = str;
        this.C = str2;
        if (TextUtils.isEmpty(str2)) {
            this.C = "NULL";
        }
        BleDevice bleDevice2 = this.c;
        if (bleDevice2 == null) {
            return;
        }
        this.f = bleDevice2.getName();
        this.g = this.c.getMac();
        byte[] scanRecord = this.c.getScanRecord();
        this.i = scanRecord;
        this.j = new com.hannto.avocado.lib.b.a(scanRecord);
        Logger.e("scanRecord = " + HexUtil.formatHexString(this.i, true), new Object[0]);
        this.k = this.j.b();
        this.l = this.j.a();
        Logger.e("productIdBytes = " + HexUtil.formatHexString(this.k, true), new Object[0]);
        Logger.e("macBytes = " + HexUtil.formatHexString(this.l, true), new Object[0]);
        BluetoothGatt bluetoothGatt = BleManager.getInstance().getBluetoothGatt(this.c);
        this.e = bluetoothGatt;
        List<BluetoothGattService> services = bluetoothGatt.getServices();
        BluetoothGattService bluetoothGattService = services.get(services.size() - 1);
        this.d = bluetoothGattService;
        this.h = bluetoothGattService.getUuid().toString();
        this.n = this.d.getCharacteristics();
        Random random = new Random();
        int i = 0;
        while (true) {
            byte[] bArr = this.m;
            if (i >= bArr.length) {
                Logger.e("token = " + HexUtil.formatHexString(this.m), new Object[0]);
                return;
            }
            bArr[i] = (byte) random.nextInt();
            i++;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void a(byte[] bArr, a aVar) {
        try {
            Thread.sleep(50L);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        byte[] bArr2 = new byte[bArr.length];
        int ceil = (int) Math.ceil((bArr.length * 1.0f) / 20.0f);
        int i = 0;
        while (i < ceil) {
            com.hannto.avocado.lib.a.b bVar = new com.hannto.avocado.lib.a.b();
            bVar.c(this.m);
            byte[] bArr3 = new byte[i == ceil + (-1) ? bArr.length - (i * 20) : 20];
            int i2 = i * 20;
            System.arraycopy(bArr, i2, bArr3, 0, bArr3.length);
            byte[] b = bVar.b(bArr3);
            System.arraycopy(b, 0, bArr2, i2, b.length);
            i++;
        }
        BleManager.getInstance().write(this.c, this.d.getUuid().toString(), this.n.get(3).getUuid().toString(), bArr2, new C0041x(this, aVar));
    }

    private byte[] a(String str, byte b) {
        byte[] bytes = str.getBytes();
        int ceil = (int) Math.ceil((bytes.length * 1.0f) / 18.0f);
        byte[] bArr = new byte[bytes.length + (ceil * 2)];
        int i = 0;
        while (i < ceil) {
            int i2 = i * 20;
            int i3 = ceil - 1;
            int length = bytes.length;
            if (i == i3) {
                length -= i * 18;
            }
            bArr[i2] = (byte) length;
            bArr[i2 + 1] = b;
            int i4 = i * 18;
            System.arraycopy(bytes, i4, bArr, i2 + 2, i == i3 ? bytes.length - i4 : 18);
            i++;
        }
        return bArr;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void b() {
        Logger.w("step1()", new Object[0]);
        BleManager.getInstance().write(this.c, this.d.getUuid().toString(), this.n.get(4).getUuid().toString(), this.p, new C0022d(this));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void c() {
        Logger.w("step2()", new Object[0]);
        this.s = false;
        this.t = false;
        BleManager.getInstance().notify(this.c, this.d.getUuid().toString(), this.n.get(0).getUuid().toString(), new C0025g(this));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void d() {
        Logger.w("step3()", new Object[0]);
        com.hannto.avocado.lib.a.b bVar = new com.hannto.avocado.lib.a.b();
        bVar.a(this.l, this.k);
        this.q = bVar.b(this.m);
        Logger.e("temp1 = " + HexUtil.formatHexString(this.q), new Object[0]);
        Logger.e("temp_token = " + HexUtil.formatHexString(bVar.a(this.q)), new Object[0]);
        BleManager.getInstance().write(this.c, this.d.getUuid().toString(), this.n.get(0).getUuid().toString(), this.q, new C0027i(this));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void e() {
        byte[] bArr = this.u;
        byte[] bArr2 = {bArr[3], bArr[2], bArr[1], bArr[0]};
        Logger.w("step4()", new Object[0]);
        com.hannto.avocado.lib.a.b bVar = new com.hannto.avocado.lib.a.b();
        bVar.c(this.m);
        byte[] b = bVar.b(bArr2);
        Logger.e("result = " + HexUtil.formatHexString(b), new Object[0]);
        Logger.e("result1 = " + HexUtil.formatHexString(new byte[]{b[3], b[2], b[1], b[0]}), new Object[0]);
        Logger.e("result2 = " + HexUtil.formatHexString(bVar.a(b)), new Object[0]);
        BleManager.getInstance().write(this.c, this.d.getUuid().toString(), this.n.get(0).getUuid().toString(), b, new C0029k(this));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void f() {
        Logger.w("step5()", new Object[0]);
        BleManager.getInstance().read(this.c, this.d.getUuid().toString(), this.n.get(2).getUuid().toString(), new C0031m(this));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void g() {
        Logger.w("step6()", new Object[0]);
        this.s = false;
        this.t = false;
        BleManager.getInstance().notify(this.c, this.d.getUuid().toString(), this.n.get(3).getUuid().toString(), new C0032n(this));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void h() {
        this.D = a(this.B, (byte) 1);
        Logger.e("SSID = " + HexUtil.formatHexString(this.D), new Object[0]);
        this.E = a(this.C, (byte) 2);
        Logger.e("PWD = " + HexUtil.formatHexString(this.E), new Object[0]);
        Logger.w("step7()", new Object[0]);
        a(this.v, new C0040w(this));
    }

    public void a() {
        this.o.postDelayed(new RunnableC0020b(this), 50L);
    }
}
