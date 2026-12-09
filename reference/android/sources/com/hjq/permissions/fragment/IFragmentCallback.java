package com.hjq.permissions.fragment;

import android.content.Intent;
import com.android.tools.r8.annotations.SynthesizedClassV2;

/* loaded from: classes.dex */
public interface IFragmentCallback {

    @SynthesizedClassV2(kind = 8, versionHash = "7a5b85d3ee2e0991ca3502602e9389a98f55c0576b887125894a7ec03823f8d3")
    /* renamed from: com.hjq.permissions.fragment.IFragmentCallback$-CC, reason: invalid class name */
    /* loaded from: classes.dex */
    public final /* synthetic */ class CC {
        public static void $default$onFragmentActivityResult(IFragmentCallback _this, int i, int i2, Intent intent) {
        }

        public static void $default$onFragmentRequestPermissionsResult(IFragmentCallback _this, int i, String[] strArr, int[] iArr) {
        }
    }

    void onFragmentActivityResult(int i, int i2, Intent intent);

    void onFragmentDestroy();

    void onFragmentRequestPermissionsResult(int i, String[] strArr, int[] iArr);

    void onFragmentResume();
}
