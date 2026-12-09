package com.hjq.permissions.permission.common;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Parcel;
import com.hjq.device.compat.DeviceOs;
import com.hjq.permissions.manager.AlreadyRequestPermissionsManager;
import com.hjq.permissions.permission.PermissionChannel;
import com.hjq.permissions.permission.PermissionPageType;
import com.hjq.permissions.permission.base.BasePermission;
import com.hjq.permissions.tools.PermissionSettingPage;
import com.hjq.permissions.tools.PermissionVersion;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public abstract class DangerousPermission extends BasePermission {
    protected boolean isDoNotAskAgainPermissionByLowVersion(Activity activity) {
        return false;
    }

    protected boolean isGrantedPermissionByLowVersion(Context context, boolean z) {
        return true;
    }

    @Override // com.hjq.permissions.permission.base.BasePermission
    protected boolean isRegisterPermissionByManifestFile() {
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public DangerousPermission() {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public DangerousPermission(Parcel parcel) {
        super(parcel);
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public PermissionChannel getPermissionChannel(Context context) {
        return PermissionChannel.REQUEST_PERMISSIONS;
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public PermissionPageType getPermissionPageType(Context context) {
        return PermissionPageType.TRANSPARENT_ACTIVITY;
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public boolean isGrantedPermission(Context context, boolean z) {
        if (getFromAndroidVersion(context) > PermissionVersion.getCurrentVersion()) {
            return isGrantedPermissionByLowVersion(context, z);
        }
        return isGrantedPermissionByStandardVersion(context, z);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean isGrantedPermissionByStandardVersion(Context context, boolean z) {
        if (PermissionVersion.isAndroid6()) {
            return checkSelfPermission(context, getPermissionName());
        }
        return true;
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public boolean isDoNotAskAgainPermission(Activity activity) {
        if (getFromAndroidVersion(activity) > PermissionVersion.getCurrentVersion()) {
            return isDoNotAskAgainPermissionByLowVersion(activity);
        }
        return isDoNotAskAgainPermissionByStandardVersion(activity);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean isDoNotAskAgainPermissionByStandardVersion(Activity activity) {
        return PermissionVersion.isAndroid6() && AlreadyRequestPermissionsManager.isAlreadyRequestPermissions(this) && !checkSelfPermission(activity, getPermissionName()) && !shouldShowRequestPermissionRationale(activity, getPermissionName());
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public List<Intent> getPermissionSettingIntents(Context context, boolean z) {
        ArrayList arrayList = new ArrayList(5);
        if (DeviceOs.isMiuiByChina() && DeviceOs.isMiuiOptimization()) {
            arrayList.add(PermissionSettingPage.getXiaoMiApplicationPermissionPageIntent(context));
        } else if (DeviceOs.isHyperOsByChina() && DeviceOs.isHyperOsOptimization()) {
            if (!DeviceOs.getOsVersionName().matches("^2\\.0\\.[0-5]\\.\\d+$")) {
                arrayList.add(PermissionSettingPage.getXiaoMiApplicationPermissionPageIntent(context));
            }
        } else if (DeviceOs.isFlyme()) {
            arrayList.add(PermissionSettingPage.getMeiZuApplicationPermissionPageIntent(context));
        }
        arrayList.add(getApplicationDetailsSettingIntent(context));
        arrayList.add(getManageApplicationSettingIntent());
        arrayList.add(getApplicationSettingIntent());
        arrayList.add(getAndroidSettingIntent());
        return arrayList;
    }
}
