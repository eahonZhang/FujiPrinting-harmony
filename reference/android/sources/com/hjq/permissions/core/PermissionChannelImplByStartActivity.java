package com.hjq.permissions.core;

import android.app.Activity;
import android.content.Intent;
import com.hjq.permissions.fragment.IFragmentMethod;
import com.hjq.permissions.manager.AlreadyRequestPermissionsManager;
import com.hjq.permissions.manager.PermissionRequestCodeManager;
import com.hjq.permissions.permission.base.IPermission;
import com.hjq.permissions.start.StartActivityAgent;
import com.hjq.permissions.tools.PermissionApi;
import java.util.List;

/* loaded from: classes.dex */
public final class PermissionChannelImplByStartActivity extends PermissionChannelImpl {
    private int mIgnoreActivityResultCount;

    public PermissionChannelImplByStartActivity(IFragmentMethod<?, ?> iFragmentMethod) {
        super(iFragmentMethod);
        this.mIgnoreActivityResultCount = 0;
    }

    @Override // com.hjq.permissions.core.PermissionChannelImpl
    protected void startPermissionRequest(Activity activity, List<IPermission> list, int i) {
        StartActivityAgent.startActivityForResult(activity, getStartActivityDelegate(), PermissionApi.getBestPermissionSettingIntent(activity, list, false), i, new Runnable() { // from class: com.hjq.permissions.core.PermissionChannelImplByStartActivity$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                PermissionChannelImplByStartActivity.this.m17x1be5ee4();
            }
        });
        AlreadyRequestPermissionsManager.addAlreadyRequestPermissions(list);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$startPermissionRequest$0$com-hjq-permissions-core-PermissionChannelImplByStartActivity, reason: not valid java name */
    public /* synthetic */ void m17x1be5ee4() {
        this.mIgnoreActivityResultCount++;
    }

    @Override // com.hjq.permissions.core.PermissionChannelImpl, com.hjq.permissions.fragment.IFragmentCallback
    public void onFragmentActivityResult(int i, int i2, Intent intent) {
        if (i != getPermissionRequestCode()) {
            return;
        }
        int i3 = this.mIgnoreActivityResultCount;
        if (i3 > 0) {
            this.mIgnoreActivityResultCount = i3 - 1;
        } else {
            PermissionRequestCodeManager.releaseRequestCode(i);
            notificationPermissionCallback();
        }
    }
}
