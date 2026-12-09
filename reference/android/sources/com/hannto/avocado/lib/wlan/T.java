package com.hannto.avocado.lib.wlan;

import com.hannto.avocado.lib.RequestListener;
import com.hannto.laser.HanntoError;
import com.hannto.laser.i;
import com.orhanobut.logger.Logger;

/* loaded from: classes.dex */
class T implements i.a {
    final /* synthetic */ RequestListener a;

    /* JADX INFO: Access modifiers changed from: package-private */
    public T(RequestListener requestListener) {
        this.a = requestListener;
    }

    @Override // com.hannto.laser.i.a
    public void a(HanntoError hanntoError) {
        Logger.e("error = " + hanntoError.getMessage(), new Object[0]);
        this.a.onResponse(false, null, hanntoError);
    }
}
