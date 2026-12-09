package com.hjq.permissions.permission.common;

import android.app.Activity;
import android.content.Context;
import android.os.Parcel;
import com.hjq.device.compat.DeviceOs;
import com.hjq.permissions.permission.PermissionChannel;
import com.hjq.permissions.permission.PermissionPageType;
import com.hjq.permissions.permission.base.BasePermission;
import com.hjq.permissions.tools.PermissionVersion;

/* loaded from: classes.dex */
public abstract class SpecialPermission extends BasePermission {
    @Override // com.hjq.permissions.permission.base.IPermission
    public boolean isDoNotAskAgainPermission(Activity activity) {
        return false;
    }

    @Override // com.hjq.permissions.permission.base.BasePermission
    protected boolean isRegisterPermissionByManifestFile() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public SpecialPermission() {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public SpecialPermission(Parcel parcel) {
        super(parcel);
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public PermissionChannel getPermissionChannel(Context context) {
        return PermissionChannel.START_ACTIVITY;
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public PermissionPageType getPermissionPageType(Context context) {
        return PermissionPageType.OPAQUE_ACTIVITY;
    }

    @Override // com.hjq.permissions.permission.base.BasePermission, com.hjq.permissions.permission.base.IPermission
    public int getResultWaitTime(Context context) {
        if (isSupportRequestPermission(context)) {
            return (DeviceOs.isEmui() || DeviceOs.isHarmonyOs() || DeviceOs.isHarmonyOsNextAndroidCompatible()) ? PermissionVersion.isAndroid8() ? 300 : 500 : PermissionVersion.isAndroid11() ? 200 : 300;
        }
        return 0;
    }
}
