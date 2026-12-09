package com.hjq.permissions;

import android.app.Activity;
import com.hjq.permissions.OnPermissionInterceptor;
import com.hjq.permissions.core.PermissionRequestMainLogic;
import com.hjq.permissions.fragment.factory.PermissionFragmentFactory;
import java.util.List;

/* loaded from: classes.dex */
final class DefaultPermissionInterceptor implements OnPermissionInterceptor {
    @Override // com.hjq.permissions.OnPermissionInterceptor
    public /* synthetic */ void dispatchPermissionRequest(Activity activity, List list, PermissionFragmentFactory permissionFragmentFactory, OnPermissionDescription onPermissionDescription, OnPermissionCallback onPermissionCallback) {
        new PermissionRequestMainLogic(activity, list, permissionFragmentFactory, this, onPermissionDescription, onPermissionCallback).request();
    }

    @Override // com.hjq.permissions.OnPermissionInterceptor
    public /* synthetic */ void onRequestPermissionEnd(Activity activity, boolean z, List list, List list2, List list3, OnPermissionCallback onPermissionCallback) {
        OnPermissionInterceptor.CC.$default$onRequestPermissionEnd(this, activity, z, list, list2, list3, onPermissionCallback);
    }

    @Override // com.hjq.permissions.OnPermissionInterceptor
    public /* synthetic */ void onRequestPermissionStart(Activity activity, List list, PermissionFragmentFactory permissionFragmentFactory, OnPermissionDescription onPermissionDescription, OnPermissionCallback onPermissionCallback) {
        dispatchPermissionRequest(activity, list, permissionFragmentFactory, onPermissionDescription, onPermissionCallback);
    }
}
