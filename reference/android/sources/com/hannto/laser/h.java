package com.hannto.laser;

import android.os.Handler;
import android.os.Looper;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

/* loaded from: classes.dex */
public class h {
    private final AtomicInteger a;
    private final Set<g> b;
    private final PriorityBlockingQueue<g> c;
    private final d d;
    private final j e;
    private final e[] f;
    private final List<a> g;

    /* loaded from: classes.dex */
    public interface a<T> {
        void a(g<T> gVar);
    }

    public h(d dVar) {
        this(dVar, 4);
    }

    public h(d dVar, int i) {
        this(dVar, i, new c(new Handler(Looper.getMainLooper())));
    }

    public h(d dVar, int i, j jVar) {
        this.a = new AtomicInteger();
        this.b = new HashSet();
        this.c = new PriorityBlockingQueue<>();
        this.g = new ArrayList();
        this.d = dVar;
        this.f = new e[i];
        this.e = jVar;
    }

    public int a() {
        return this.a.incrementAndGet();
    }

    public <T> g<T> a(g<T> gVar) {
        gVar.a(this);
        synchronized (this.b) {
            this.b.add(gVar);
        }
        gVar.a(a());
        this.c.add(gVar);
        return gVar;
    }

    public void b() {
        c();
        for (int i = 0; i < this.f.length; i++) {
            e eVar = new e(this.c, this.d, this.e);
            this.f[i] = eVar;
            eVar.start();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void b(g gVar) {
        synchronized (this.b) {
            this.b.remove(gVar);
        }
        synchronized (this.g) {
            Iterator<a> it = this.g.iterator();
            while (it.hasNext()) {
                it.next().a(gVar);
            }
        }
    }

    public void c() {
        for (e eVar : this.f) {
            if (eVar != null) {
                eVar.a();
            }
        }
    }
}
