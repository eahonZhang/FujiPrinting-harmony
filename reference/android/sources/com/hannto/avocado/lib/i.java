package com.hannto.avocado.lib;

import com.hannto.avocado.lib.wlan.ProgressListener;
import com.hannto.laser.HanntoError;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public class i implements ProgressListener {
    final /* synthetic */ SendFileListener a;
    final /* synthetic */ AvocadoManager b;

    /* JADX INFO: Access modifiers changed from: package-private */
    public i(AvocadoManager avocadoManager, SendFileListener sendFileListener) {
        this.b = avocadoManager;
        this.a = sendFileListener;
    }

    @Override // com.hannto.avocado.lib.wlan.ProgressListener
    public void onFinished(boolean z, HanntoError hanntoError) {
        this.a.onFinished(z, hanntoError);
    }

    @Override // com.hannto.avocado.lib.wlan.ProgressListener
    public void onProgressChange(boolean z, int i, HanntoError hanntoError) {
        this.a.onProgressChange(z, i, hanntoError);
    }
}
