package com.hannto.avocado.lib.wlan;

import com.hannto.laser.i;

/* loaded from: classes.dex */
class N implements i.b<Boolean> {
    final /* synthetic */ ProgressListener a;

    /* JADX INFO: Access modifiers changed from: package-private */
    public N(ProgressListener progressListener) {
        this.a = progressListener;
    }

    @Override // com.hannto.laser.i.b
    public void a(Boolean bool) {
        this.a.onFinished(true, null);
    }
}
