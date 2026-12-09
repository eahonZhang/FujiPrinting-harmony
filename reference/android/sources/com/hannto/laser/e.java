package com.hannto.laser;

import android.os.Process;
import android.os.SystemClock;
import java.util.concurrent.BlockingQueue;

/* loaded from: classes.dex */
public class e extends Thread {
    private final BlockingQueue<g> a;
    private final d b;
    private final j c;
    private volatile boolean d = false;

    public e(BlockingQueue<g> blockingQueue, d dVar, j jVar) {
        this.a = blockingQueue;
        this.b = dVar;
        this.c = jVar;
    }

    private void a(g<?> gVar, HanntoError hanntoError) {
        this.c.a(gVar, gVar.b(hanntoError));
    }

    private void b() {
        a(this.a.take());
    }

    public void a() {
        this.d = true;
        interrupt();
    }

    void a(g gVar) {
        long elapsedRealtime = SystemClock.elapsedRealtime();
        try {
            if (gVar.e()) {
                gVar.a("com.hannto.basil.android.utils.network-discard-cancelled");
                gVar.g();
            } else {
                i<?> a = gVar.a(this.b.a(gVar));
                gVar.f();
                this.c.a((g<?>) gVar, a);
                gVar.a(a);
            }
        } catch (HanntoError e) {
            e.a(SystemClock.elapsedRealtime() - elapsedRealtime);
            a(gVar, e);
            gVar.g();
        } catch (Exception e2) {
            HanntoError hanntoError = new HanntoError(e2);
            hanntoError.a(SystemClock.elapsedRealtime() - elapsedRealtime);
            this.c.a((g<?>) gVar, hanntoError);
            gVar.g();
        }
    }

    @Override // java.lang.Thread, java.lang.Runnable
    public void run() {
        Process.setThreadPriority(10);
        while (true) {
            try {
                b();
            } catch (InterruptedException unused) {
                if (this.d) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
    }
}
