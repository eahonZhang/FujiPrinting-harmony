package com.hjq.permissions.core;

import android.app.Activity;
import com.hjq.permissions.fragment.IFragmentMethod;
import com.hjq.permissions.manager.AlreadyRequestPermissionsManager;
import com.hjq.permissions.manager.PermissionRequestCodeManager;
import com.hjq.permissions.permission.base.IPermission;
import com.hjq.permissions.tools.PermissionUtils;
import com.hjq.permissions.tools.PermissionVersion;
import java.util.List;

/* loaded from: classes.dex */
public final class PermissionChannelImplByRequestPermissions extends PermissionChannelImpl {
    public PermissionChannelImplByRequestPermissions(IFragmentMethod<?, ?> iFragmentMethod) {
        super(iFragmentMethod);
    }

    @Override // com.hjq.permissions.core.PermissionChannelImpl
    protected void startPermissionRequest(Activity activity, List<IPermission> list, int i) {
        if (!PermissionVersion.isAndroid6()) {
            sendTask(new Runnable() { // from class: com.hjq.permissions.core.PermissionChannelImplByRequestPermissions$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    PermissionChannelImplByRequestPermissions.this.handlerPermissionCallback();
                }
            }, 0L);
        } else {
            requestPermissions(PermissionUtils.convertPermissionArray(list), i);
            AlreadyRequestPermissionsManager.addAlreadyRequestPermissions(list);
        }
    }

    @Override // com.hjq.permissions.core.PermissionChannelImpl, com.hjq.permissions.fragment.IFragmentCallback
    public void onFragmentRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        if (i != getPermissionRequestCode()) {
            return;
        }
        PermissionRequestCodeManager.releaseRequestCode(i);
        notificationPermissionCallback();
    }
}
