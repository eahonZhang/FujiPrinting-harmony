package com.hannto.laser.b;

import com.hannto.laser.b.a.b;
import org.apache.commons.net.bsd.RCommandClient;

/* loaded from: classes.dex */
public class a {
    private final byte[] a;
    private boolean b;
    private boolean c;

    /* renamed from: com.hannto.laser.b.a$a, reason: collision with other inner class name */
    /* loaded from: classes.dex */
    public static class C0014a {
        private byte a;
        private byte b;
        private byte c;
        private byte d;
        private byte e;
        private long f;
        private long g;
        private int h;
        private int i;
        private boolean j = false;
        private int k = 0;
        private int l;
        private byte[] m;

        public C0014a a(byte b) {
            this.c = b;
            return this;
        }

        public C0014a a(int i) {
            this.k = i;
            return this;
        }

        public C0014a a(boolean z) {
            this.j = z;
            return this;
        }

        public C0014a a(byte[] bArr) {
            this.m = bArr;
            b(bArr.length);
            return this;
        }

        public byte[] a() {
            int i = this.l + 22;
            byte[] bArr = new byte[i];
            byte b = 0;
            bArr[0] = 126;
            bArr[1] = this.a;
            bArr[2] = this.b;
            bArr[3] = this.c;
            bArr[4] = this.d;
            bArr[5] = this.e;
            System.arraycopy(b.a(this.f), 0, bArr, 6, 4);
            System.arraycopy(b.a(this.g), 0, bArr, 10, 4);
            System.arraycopy(b.a(this.h), 0, bArr, 14, 2);
            System.arraycopy(b.a(this.i), 0, bArr, 16, 2);
            int i2 = this.j ? 8192 : 0;
            int i3 = this.k;
            if (i3 == 1) {
                i2 |= 1024;
            } else if (i3 == 2) {
                i2 |= 2048;
            } else if (i3 == 3) {
                i2 |= 3072;
            }
            int i4 = this.l & RCommandClient.MAX_CLIENT_PORT;
            this.l = i4;
            System.arraycopy(b.a(i2 | i4), 0, bArr, 18, 2);
            int i5 = this.l;
            if (i5 > 0) {
                System.arraycopy(this.m, 0, bArr, 20, i5);
            }
            int i6 = 1;
            while (true) {
                int i7 = i - 2;
                if (i6 >= i7) {
                    bArr[i7] = b;
                    bArr[i - 1] = 126;
                    return bArr;
                }
                b = (byte) (b + bArr[i6]);
                i6++;
            }
        }

        public C0014a b(byte b) {
            this.e = b;
            return this;
        }

        public C0014a b(int i) {
            this.l = i;
            return this;
        }

        public C0014a c(byte b) {
            this.d = b;
            return this;
        }

        public C0014a c(int i) {
            this.i = i;
            return this;
        }

        public C0014a d(byte b) {
            this.b = b;
            return this;
        }

        public C0014a d(int i) {
            this.h = i;
            return this;
        }

        public C0014a e(byte b) {
            this.a = b;
            return this;
        }

        public C0014a e(int i) {
            this.g = i;
            return this;
        }

        public C0014a f(int i) {
            this.f = i;
            return this;
        }
    }

    public a(byte[] bArr, boolean z, boolean z2) {
        this.a = bArr;
        this.b = z;
        this.c = z2;
    }

    private a c(a aVar) {
        return aVar;
    }

    private a d(a aVar) {
        a aVar2 = new a(a(), f(), e());
        if (aVar.f()) {
            aVar2 = aVar.b(aVar2);
            aVar2.b(false);
        }
        if (!aVar.e()) {
            return aVar2;
        }
        a a = aVar.a(aVar);
        a.a(false);
        return a;
    }

    private a e(a aVar) {
        return aVar;
    }

    public a a(a aVar) {
        return c(aVar);
    }

    public void a(boolean z) {
        this.c = z;
    }

    public byte[] a() {
        return this.a;
    }

    public int b() {
        byte[] a = d(this).a();
        return b.a(a[18], a[19]);
    }

    public a b(a aVar) {
        return e(aVar);
    }

    public void b(boolean z) {
        this.b = z;
    }

    public byte[] c() {
        byte[] bArr = new byte[d()];
        System.arraycopy(d(this).a(), 20, bArr, 0, d());
        return bArr;
    }

    public int d() {
        return b() & (((int) Math.pow(2.0d, 10.0d)) - 1);
    }

    public boolean e() {
        return this.c;
    }

    public boolean f() {
        return this.b;
    }
}
