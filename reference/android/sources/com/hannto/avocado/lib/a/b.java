package com.hannto.avocado.lib.a;

import io.netty.handler.codec.memcache.binary.BinaryMemcacheOpcodes;
import kotlin.UByte;

/* loaded from: classes.dex */
public class b {
    private final byte[] a = new byte[256];
    private int b;
    private int c;

    public int a(byte[] bArr, int i, byte[] bArr2, int i2, int i3) {
        return b(bArr, i, bArr2, i2, i3);
    }

    public void a(String str) {
        byte[] b = b(str);
        for (int i = 0; i < 256; i++) {
            this.a[i] = (byte) i;
        }
        int i2 = 0;
        for (int i3 = 0; i3 < 256; i3++) {
            byte[] bArr = this.a;
            byte b2 = bArr[i3];
            i2 = (i2 + (b2 & UByte.MAX_VALUE) + (b[i3 % b.length] & UByte.MAX_VALUE)) & 255;
            bArr[i3] = bArr[i2];
            bArr[i2] = b2;
        }
    }

    public void a(byte[] bArr, byte[] bArr2) {
        byte[] c = c(bArr, bArr2);
        for (int i = 0; i < 256; i++) {
            this.a[i] = (byte) i;
        }
        int i2 = 0;
        for (int i3 = 0; i3 < 256; i3++) {
            byte[] bArr3 = this.a;
            byte b = bArr3[i3];
            i2 = (i2 + (b & UByte.MAX_VALUE) + (c[i3 % c.length] & UByte.MAX_VALUE)) & 255;
            bArr3[i3] = bArr3[i2];
            bArr3[i2] = b;
        }
    }

    public byte[] a(byte[] bArr) {
        byte[] bArr2 = new byte[bArr.length];
        a(bArr, 0, bArr2, 0, bArr.length);
        return bArr2;
    }

    public int b(byte[] bArr, int i, byte[] bArr2, int i2, int i3) {
        int i4 = this.b;
        int i5 = this.c;
        byte[] bArr3 = this.a;
        for (int i6 = 0; i6 < i3; i6++) {
            i4 = (i4 + 1) & 255;
            byte b = bArr3[i4];
            i5 = (i5 + (b & UByte.MAX_VALUE)) & 255;
            bArr3[i4] = bArr3[i5];
            bArr3[i5] = b;
            bArr2[i2 + i6] = (byte) (bArr3[((bArr3[i4] & UByte.MAX_VALUE) + (b & UByte.MAX_VALUE)) & 255] ^ (bArr[i + i6] & UByte.MAX_VALUE));
        }
        this.b = i4;
        this.c = i5;
        return 0;
    }

    public void b(byte[] bArr, byte[] bArr2) {
        byte[] d = d(bArr, bArr2);
        for (int i = 0; i < 256; i++) {
            this.a[i] = (byte) i;
        }
        int i2 = 0;
        for (int i3 = 0; i3 < 256; i3++) {
            byte[] bArr3 = this.a;
            byte b = bArr3[i3];
            i2 = (i2 + (b & UByte.MAX_VALUE) + (d[i3 % d.length] & UByte.MAX_VALUE)) & 255;
            bArr3[i3] = bArr3[i2];
            bArr3[i2] = b;
        }
    }

    public byte[] b(String str) {
        byte[] a = a.a(str);
        byte b = a[0];
        return new byte[]{a[2], a[5], a[3], (byte) (b & BinaryMemcacheOpcodes.PREPEND), (byte) (a[3] & 240), b, a[1], a[4]};
    }

    public byte[] b(byte[] bArr) {
        byte[] bArr2 = new byte[bArr.length];
        b(bArr, 0, bArr2, 0, bArr.length);
        return bArr2;
    }

    public void c(byte[] bArr) {
        for (int i = 0; i < 256; i++) {
            this.a[i] = (byte) i;
        }
        int i2 = 0;
        for (int i3 = 0; i3 < 256; i3++) {
            byte[] bArr2 = this.a;
            byte b = bArr2[i3];
            i2 = (i2 + (b & UByte.MAX_VALUE) + (bArr[i3 % bArr.length] & UByte.MAX_VALUE)) & 255;
            bArr2[i3] = bArr2[i2];
            bArr2[i2] = b;
        }
    }

    public byte[] c(byte[] bArr, byte[] bArr2) {
        byte b = bArr2[0];
        return new byte[]{bArr[0], bArr[5], b, b, bArr[1], bArr[2], bArr[3], bArr[4]};
    }

    public byte[] d(byte[] bArr, byte[] bArr2) {
        byte b = bArr2[1];
        return new byte[]{bArr[4], bArr[3], bArr[2], bArr[1], b, b, bArr[5], bArr[0]};
    }
}
