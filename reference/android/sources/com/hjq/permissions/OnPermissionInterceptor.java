package com.hjq.permissions;

import android.app.Activity;
import com.android.tools.r8.annotations.SynthesizedClassV2;
import com.hjq.permissions.fragment.factory.PermissionFragmentFactory;
import com.hjq.permissions.permission.base.IPermission;
import java.util.List;

/* loaded from: classes.dex */
public interface OnPermissionInterceptor {
    void dispatchPermissionRequest(Activity activity, List<IPermission> list, PermissionFragmentFactory<?, ?> permissionFragmentFactory, OnPermissionDescription onPermissionDescription, OnPermissionCallback onPermissionCallback);

    void onRequestPermissionEnd(Activity activity, boolean z, List<IPermission> list, List<IPermission> list2, List<IPermission> list3, OnPermissionCallback onPermissionCallback);

    void onRequestPermissionStart(Activity activity, List<IPermission> list, PermissionFragmentFactory<?, ?> permissionFragmentFactory, OnPermissionDescription onPermissionDescription, OnPermissionCallback onPermissionCallback);

    @SynthesizedClassV2(kind = 8, versionHash = "7a5b85d3ee2e0991ca3502602e9389a98f55c0576b887125894a7ec03823f8d3")
    /* renamed from: com.hjq.permissions.OnPermissionInterceptor$-CC, reason: invalid class name */
    /* loaded from: classes.dex */
    public final /* synthetic */ class CC {
        public static void $default$onRequestPermissionEnd(OnPermissionInterceptor _this, Activity activity, boolean z, List list, List list2, List list3, OnPermissionCallback onPermissionCallback) {
            if (onPermissionCallback == null) {
                return;
            }
            onPermissionCallback.onResult(list2, list3);
        }
    }
}
