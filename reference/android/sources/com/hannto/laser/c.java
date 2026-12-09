package com.hannto.laser;

import android.os.Handler;
import java.util.concurrent.Executor;

/* loaded from: classes.dex */
public class c implements j {
    private final Executor a;

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public static class a implements Runnable {
        private final g a;
        private final i b;
        private final Runnable c;

        public a(g gVar, i iVar, Runnable runnable) {
            this.a = gVar;
            this.b = iVar;
            this.c = runnable;
        }

        @Override // java.lang.Runnable
        public void run() {
            if (this.a.e()) {
                this.a.a("canceled-at-delivery");
                return;
            }
            if (this.b.a()) {
                this.a.a((g) this.b.a);
            } else {
                this.a.a(this.b.b);
            }
            if (!this.b.c) {
                this.a.a("done");
            }
            Runnable runnable = this.c;
            if (runnable != null) {
                runnable.run();
            }
        }
    }

    public c(Handler handler) {
        this.a = new b(this, handler);
    }

    @Override // com.hannto.laser.j
    public void a(g<?> gVar, HanntoError hanntoError) {
        this.a.execute(new a(gVar, i.a(hanntoError), null));
    }

    @Override // com.hannto.laser.j
    public void a(g<?> gVar, i<?> iVar) {
        a(gVar, iVar, null);
    }

    public void a(g<?> gVar, i<?> iVar, Runnable runnable) {
        gVar.f();
        this.a.execute(new a(gVar, iVar, runnable));
    }
}
