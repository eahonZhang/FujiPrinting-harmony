package com.hannto.avocado.lib.wlan;

import com.hannto.laser.HanntoError;
import com.hannto.laser.i;

/* loaded from: classes.dex */
class O implements i.a {
    final /* synthetic */ ProgressListener a;

    /* JADX INFO: Access modifiers changed from: package-private */
    public O(ProgressListener progressListener) {
        this.a = progressListener;
    }

    @Override // com.hannto.laser.i.a
    public void a(HanntoError hanntoError) {
        this.a.onFinished(false, hanntoError);
    }
}
