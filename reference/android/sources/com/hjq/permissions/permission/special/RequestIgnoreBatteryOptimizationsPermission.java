package com.hjq.permissions.permission.special;

import android.content.Context;
import android.content.Intent;
import android.os.Parcel;
import android.os.Parcelable;
import android.os.PowerManager;
import com.hjq.device.compat.DeviceOs;
import com.hjq.permissions.permission.PermissionPageType;
import com.hjq.permissions.permission.common.SpecialPermission;
import com.hjq.permissions.tools.PermissionUtils;
import com.hjq.permissions.tools.PermissionVersion;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public final class RequestIgnoreBatteryOptimizationsPermission extends SpecialPermission {
    public static final Parcelable.Creator<RequestIgnoreBatteryOptimizationsPermission> CREATOR = new Parcelable.Creator<RequestIgnoreBatteryOptimizationsPermission>() { // from class: com.hjq.permissions.permission.special.RequestIgnoreBatteryOptimizationsPermission.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public RequestIgnoreBatteryOptimizationsPermission createFromParcel(Parcel parcel) {
            return new RequestIgnoreBatteryOptimizationsPermission(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public RequestIgnoreBatteryOptimizationsPermission[] newArray(int i) {
            return new RequestIgnoreBatteryOptimizationsPermission[i];
        }
    };
    public static final String PERMISSION_NAME = "android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS";

    @Override // com.hjq.permissions.permission.base.IPermission
    public int getFromAndroidVersion(Context context) {
        return 23;
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public String getPermissionName() {
        return "android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS";
    }

    @Override // com.hjq.permissions.permission.common.SpecialPermission, com.hjq.permissions.permission.base.BasePermission
    protected boolean isRegisterPermissionByManifestFile() {
        return true;
    }

    public RequestIgnoreBatteryOptimizationsPermission() {
    }

    private RequestIgnoreBatteryOptimizationsPermission(Parcel parcel) {
        super(parcel);
    }

    @Override // com.hjq.permissions.permission.common.SpecialPermission, com.hjq.permissions.permission.base.IPermission
    public PermissionPageType getPermissionPageType(Context context) {
        if (PermissionVersion.isAndroid11() && (DeviceOs.isHyperOs() || DeviceOs.isMiui())) {
            return PermissionPageType.OPAQUE_ACTIVITY;
        }
        if (DeviceOs.isColorOs() && DeviceOs.getOsBigVersionCode() == 15) {
            return PermissionPageType.OPAQUE_ACTIVITY;
        }
        if (PermissionVersion.isAndroid6() && !isGrantedPermission(context)) {
            Intent intent = new Intent("android.settings.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS");
            intent.setData(getPackageNameUri(context));
            if (PermissionUtils.areActivityIntent(context, intent)) {
                return PermissionPageType.TRANSPARENT_ACTIVITY;
            }
        }
        return PermissionPageType.OPAQUE_ACTIVITY;
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public boolean isGrantedPermission(Context context, boolean z) {
        if (!PermissionVersion.isAndroid6()) {
            return true;
        }
        PowerManager powerManager = (PowerManager) context.getSystemService(PowerManager.class);
        if (powerManager == null) {
            return false;
        }
        return powerManager.isIgnoringBatteryOptimizations(context.getPackageName());
    }

    /* JADX WARN: Code restructure failed: missing block: B:6:0x0025, code lost:
    
        if (com.hjq.device.compat.DeviceOs.isHyperOs() == false) goto L8;
     */
    /* JADX WARN: Removed duplicated region for block: B:12:0x0044  */
    /* JADX WARN: Removed duplicated region for block: B:35:0x0071  */
    /* JADX WARN: Removed duplicated region for block: B:37:0x0076  */
    /* JADX WARN: Removed duplicated region for block: B:39:0x007b  */
    /* JADX WARN: Removed duplicated region for block: B:40:0x003d  */
    /* JADX WARN: Removed duplicated region for block: B:9:0x002e  */
    @Override // com.hjq.permissions.permission.base.IPermission
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public List<Intent> getPermissionSettingIntents(Context context, boolean z) {
        Intent intent;
        Intent intent2;
        Intent intent3;
        ArrayList arrayList = new ArrayList(7);
        if (PermissionVersion.isAndroid6()) {
            intent = new Intent("android.settings.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS");
            intent.setData(getPackageNameUri(context));
            if (isGrantedPermission(context, z)) {
            }
            if (PermissionVersion.isAndroid12()) {
                intent2 = null;
            } else {
                intent2 = new Intent("android.settings.VIEW_ADVANCED_POWER_USAGE_DETAIL");
                intent2.setData(getPackageNameUri(context));
            }
            intent3 = PermissionVersion.isAndroid6() ? new Intent("android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS") : null;
            if (z || (PermissionVersion.isAndroid11() && (DeviceOs.isHyperOs() || DeviceOs.isMiui()))) {
                if (intent != null) {
                    arrayList.add(intent);
                }
                if (intent2 != null) {
                    arrayList.add(intent2);
                }
                if (intent3 != null) {
                    arrayList.add(intent3);
                }
            } else {
                if (intent2 != null) {
                    arrayList.add(intent2);
                }
                if (intent3 != null) {
                    arrayList.add(intent3);
                }
                if (intent != null) {
                    arrayList.add(intent);
                }
            }
            if (!DeviceOs.isHyperOs() || DeviceOs.isMiui()) {
                arrayList.add(getApplicationDetailsSettingIntent(context));
                arrayList.add(getManageApplicationSettingIntent());
                arrayList.add(getApplicationSettingIntent());
            }
            arrayList.add(getAndroidSettingIntent());
            return arrayList;
        }
        intent = null;
        if (PermissionVersion.isAndroid12()) {
        }
        if (PermissionVersion.isAndroid6()) {
        }
        if (z) {
        }
        if (intent != null) {
        }
        if (intent2 != null) {
        }
        if (intent3 != null) {
        }
        if (!DeviceOs.isHyperOs()) {
        }
        arrayList.add(getApplicationDetailsSettingIntent(context));
        arrayList.add(getManageApplicationSettingIntent());
        arrayList.add(getApplicationSettingIntent());
        arrayList.add(getAndroidSettingIntent());
        return arrayList;
    }

    @Override // com.hjq.permissions.permission.common.SpecialPermission, com.hjq.permissions.permission.base.BasePermission, com.hjq.permissions.permission.base.IPermission
    public int getResultWaitTime(Context context) {
        if (!isSupportRequestPermission(context)) {
            return 0;
        }
        if (DeviceOs.isHyperOs()) {
            if (PermissionVersion.isAndroid15()) {
                return super.getResultWaitTime(context);
            }
            if (!PermissionVersion.isAndroid14() || DeviceOs.getOsBigVersionCode() < 2) {
                return 1000;
            }
            return super.getResultWaitTime(context);
        }
        if (DeviceOs.isMiui() && PermissionVersion.isAndroid11()) {
            return 1000;
        }
        return super.getResultWaitTime(context);
    }
}
