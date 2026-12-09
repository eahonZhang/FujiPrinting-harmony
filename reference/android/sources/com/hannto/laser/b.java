package com.hannto.laser;

import android.os.Handler;
import java.util.concurrent.Executor;

/* loaded from: classes.dex */
class b implements Executor {
    final /* synthetic */ Handler a;
    final /* synthetic */ c b;

    /* JADX INFO: Access modifiers changed from: package-private */
    public b(c cVar, Handler handler) {
        this.b = cVar;
        this.a = handler;
    }

    @Override // java.util.concurrent.Executor
    public void execute(Runnable runnable) {
        this.a.post(runnable);
    }
}
