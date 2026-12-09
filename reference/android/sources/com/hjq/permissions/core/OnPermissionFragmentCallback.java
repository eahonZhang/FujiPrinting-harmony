package com.hjq.permissions.core;

import com.android.tools.r8.annotations.SynthesizedClassV2;

/* loaded from: classes.dex */
public interface OnPermissionFragmentCallback {

    @SynthesizedClassV2(kind = 8, versionHash = "7a5b85d3ee2e0991ca3502602e9389a98f55c0576b887125894a7ec03823f8d3")
    /* renamed from: com.hjq.permissions.core.OnPermissionFragmentCallback$-CC, reason: invalid class name */
    /* loaded from: classes.dex */
    public final /* synthetic */ class CC {
        public static void $default$onRequestPermissionAnomaly(OnPermissionFragmentCallback _this) {
        }

        public static void $default$onRequestPermissionNow(OnPermissionFragmentCallback _this) {
        }
    }

    void onRequestPermissionAnomaly();

    void onRequestPermissionFinish();

    void onRequestPermissionNow();
}
