package com.hannto.avocado.lib;

/* loaded from: classes.dex */
class g implements Runnable {
    final /* synthetic */ h a;

    /* JADX INFO: Access modifiers changed from: package-private */
    public g(h hVar) {
        this.a = hVar;
    }

    @Override // java.lang.Runnable
    public void run() {
        int i;
        h hVar = this.a;
        AvocadoManager avocadoManager = hVar.c;
        String str = hVar.b;
        i = avocadoManager.k;
        avocadoManager.a(str, i, this.a.a);
    }
}
