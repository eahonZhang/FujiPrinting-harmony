package com.hannto.avocado.lib.b;

/* loaded from: classes.dex */
public class a {
    private byte[] a;

    public a(byte[] bArr) {
        this.a = bArr;
    }

    public byte[] a() {
        byte[] bArr = this.a;
        return new byte[]{bArr[12], bArr[13], bArr[14], bArr[15], bArr[16], bArr[17]};
    }

    public byte[] b() {
        byte[] bArr = this.a;
        return new byte[]{bArr[9], bArr[10]};
    }

    public byte[] c() {
        byte[] bArr = this.a;
        return new byte[]{bArr[5], bArr[6]};
    }

    public boolean d() {
        return (this.a[7] & 2) != 0;
    }
}
