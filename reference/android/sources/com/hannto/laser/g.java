package com.hannto.laser;

import com.hannto.laser.i;

/* loaded from: classes.dex */
public abstract class g<T> implements Comparable<g<T>> {
    private final byte[] a;
    private final Object b;
    private i.a c;
    private Integer d;
    private h e;
    private boolean f;
    private boolean g;
    private k h;
    private int i;
    private a j;

    /* loaded from: classes.dex */
    interface a {
        void a(g gVar);

        void a(g gVar, i iVar);
    }

    /* loaded from: classes.dex */
    public enum b {
        LOW,
        NORMAL,
        HIGH,
        IMMEDIATE
    }

    public g(int i, byte[] bArr, i.a aVar) {
        this.b = new Object();
        this.f = false;
        this.g = false;
        this.a = bArr;
        this.c = aVar;
        this.i = i;
        a((k) new com.hannto.laser.a());
    }

    public g(i.a aVar) {
        this.b = new Object();
        this.f = false;
        this.g = false;
        this.a = null;
        this.c = aVar;
        a((k) new com.hannto.laser.a());
    }

    @Override // java.lang.Comparable
    /* renamed from: a, reason: merged with bridge method [inline-methods] */
    public int compareTo(g<T> gVar) {
        b b2 = b();
        b b3 = gVar.b();
        return b2 == b3 ? this.d.intValue() - gVar.d.intValue() : b3.ordinal() - b2.ordinal();
    }

    public final g a(int i) {
        this.d = Integer.valueOf(i);
        return this;
    }

    public g a(h hVar) {
        this.e = hVar;
        return this;
    }

    public g a(k kVar) {
        this.h = kVar;
        return this;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public abstract i<T> a(f fVar);

    public void a(HanntoError hanntoError) {
        i.a aVar;
        synchronized (this.b) {
            aVar = this.c;
        }
        if (aVar != null) {
            aVar.a(hanntoError);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void a(i<?> iVar) {
        a aVar;
        synchronized (this.b) {
            aVar = this.j;
        }
        if (aVar != null) {
            aVar.a(this, iVar);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public abstract void a(T t);

    /* JADX INFO: Access modifiers changed from: package-private */
    public void a(String str) {
        h hVar = this.e;
        if (hVar != null) {
            hVar.b(this);
        }
    }

    public byte[] a() {
        return this.a;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public HanntoError b(HanntoError hanntoError) {
        return hanntoError;
    }

    public b b() {
        return b.NORMAL;
    }

    public k c() {
        return this.h;
    }

    public final int d() {
        return c().a();
    }

    public boolean e() {
        boolean z;
        synchronized (this.b) {
            z = this.f;
        }
        return z;
    }

    public void f() {
        synchronized (this.b) {
            this.g = true;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void g() {
        a aVar;
        synchronized (this.b) {
            aVar = this.j;
        }
        if (aVar != null) {
            aVar.a(this);
        }
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(e() ? "[X] " : "[ ] ");
        sb.append(b());
        sb.append(" ");
        sb.append(this.d);
        return sb.toString();
    }
}
