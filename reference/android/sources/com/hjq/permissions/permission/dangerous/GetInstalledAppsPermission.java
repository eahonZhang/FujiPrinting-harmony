package com.hjq.permissions.permission.dangerous;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.PermissionInfo;
import android.os.Parcel;
import android.os.Parcelable;
import android.provider.Settings;
import com.hjq.device.compat.DeviceOs;
import com.hjq.permissions.manifest.AndroidManifestInfo;
import com.hjq.permissions.manifest.node.PermissionManifestInfo;
import com.hjq.permissions.permission.PermissionChannel;
import com.hjq.permissions.permission.PermissionPageType;
import com.hjq.permissions.permission.base.IPermission;
import com.hjq.permissions.permission.common.DangerousPermission;
import com.hjq.permissions.tools.PermissionSettingPage;
import com.hjq.permissions.tools.PermissionVersion;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public final class GetInstalledAppsPermission extends DangerousPermission {
    public static final Parcelable.Creator<GetInstalledAppsPermission> CREATOR = new Parcelable.Creator<GetInstalledAppsPermission>() { // from class: com.hjq.permissions.permission.dangerous.GetInstalledAppsPermission.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public GetInstalledAppsPermission createFromParcel(Parcel parcel) {
            return new GetInstalledAppsPermission(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public GetInstalledAppsPermission[] newArray(int i) {
            return new GetInstalledAppsPermission[i];
        }
    };
    private static final int MIUI_OP_GET_INSTALLED_APPS_DEFAULT_VALUE = 10022;
    private static final String MIUI_OP_GET_INSTALLED_APPS_FIELD_NAME = "OP_GET_INSTALLED_APPS";
    private static final String ONE_UI_GET_APP_LIST_PERMISSION_NAME = "com.samsung.android.permission.GET_APP_LIST";
    public static final String PERMISSION_NAME = "com.android.permission.GET_INSTALLED_APPS";

    @Override // com.hjq.permissions.permission.base.IPermission
    public int getFromAndroidVersion(Context context) {
        return 17;
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public String getPermissionName() {
        return "com.android.permission.GET_INSTALLED_APPS";
    }

    public GetInstalledAppsPermission() {
    }

    private GetInstalledAppsPermission(Parcel parcel) {
        super(parcel);
    }

    @Override // com.hjq.permissions.permission.common.DangerousPermission, com.hjq.permissions.permission.base.IPermission
    public PermissionChannel getPermissionChannel(Context context) {
        if (PermissionVersion.isAndroid6()) {
            if (isSupportRequestPermissionBySystem(context)) {
                return PermissionChannel.REQUEST_PERMISSIONS;
            }
            if (isSupportRequestPermissionByOneUi(context)) {
                return PermissionChannel.START_ACTIVITY;
            }
            if (isSupportRequestPermissionByFlyme()) {
                return PermissionChannel.START_ACTIVITY;
            }
        }
        return PermissionChannel.START_ACTIVITY;
    }

    @Override // com.hjq.permissions.permission.common.DangerousPermission, com.hjq.permissions.permission.base.IPermission
    public PermissionPageType getPermissionPageType(Context context) {
        if (getPermissionChannel(context) == PermissionChannel.REQUEST_PERMISSIONS) {
            return PermissionPageType.TRANSPARENT_ACTIVITY;
        }
        return PermissionPageType.OPAQUE_ACTIVITY;
    }

    @Override // com.hjq.permissions.permission.base.BasePermission, com.hjq.permissions.permission.base.IPermission
    public boolean isSupportRequestPermission(Context context) {
        boolean isSupportRequestPermission = super.isSupportRequestPermission(context);
        if (isSupportRequestPermission) {
            if (PermissionVersion.isAndroid6() && (isSupportRequestPermissionBySystem(context) || isSupportRequestPermissionByOneUi(context))) {
                return true;
            }
            if (PermissionVersion.isAndroid4_4() && DeviceOs.isMiui() && isSupportRequestPermissionByMiui()) {
                return DeviceOs.isMiuiOptimization();
            }
        }
        return isSupportRequestPermission;
    }

    @Override // com.hjq.permissions.permission.common.DangerousPermission, com.hjq.permissions.permission.base.IPermission
    public boolean isGrantedPermission(Context context, boolean z) {
        if (PermissionVersion.isAndroid6()) {
            if (isSupportRequestPermissionBySystem(context)) {
                return checkSelfPermission(context, getPermissionName());
            }
            if (isSupportRequestPermissionByOneUi(context)) {
                return checkSelfPermission(context, ONE_UI_GET_APP_LIST_PERMISSION_NAME);
            }
            if (isSupportRequestPermissionByFlyme()) {
                int i = Settings.Secure.getInt(context.getContentResolver(), getOpsNameByFlyme(context), -1);
                return i == 4 || i == 6;
            }
        }
        if (PermissionVersion.isAndroid4_4() && isSupportRequestPermissionByMiui() && DeviceOs.isMiuiOptimization()) {
            return checkOpPermission(context, MIUI_OP_GET_INSTALLED_APPS_FIELD_NAME, MIUI_OP_GET_INSTALLED_APPS_DEFAULT_VALUE, true);
        }
        return true;
    }

    @Override // com.hjq.permissions.permission.common.DangerousPermission, com.hjq.permissions.permission.base.IPermission
    public boolean isDoNotAskAgainPermission(Activity activity) {
        if (PermissionVersion.isAndroid6()) {
            if (isSupportRequestPermissionBySystem(activity)) {
                return isDoNotAskAgainPermissionByStandardVersion(activity);
            }
            if (isSupportRequestPermissionByOneUi(activity)) {
                return false;
            }
        }
        if (PermissionVersion.isAndroid4_4() && DeviceOs.isMiui() && isSupportRequestPermissionByMiui() && DeviceOs.isMiuiOptimization()) {
            return !isGrantedPermission(activity);
        }
        return false;
    }

    @Override // com.hjq.permissions.permission.common.DangerousPermission, com.hjq.permissions.permission.base.IPermission
    public List<Intent> getPermissionSettingIntents(Context context, boolean z) {
        ArrayList arrayList = new ArrayList();
        if ((DeviceOs.isHyperOsByChina() && DeviceOs.isHyperOsOptimization()) || (DeviceOs.isMiuiByChina() && DeviceOs.isMiuiOptimization())) {
            arrayList.add(PermissionSettingPage.getXiaoMiApplicationPermissionPageIntent(context));
        } else if (DeviceOs.isFlyme()) {
            arrayList.add(PermissionSettingPage.getMeiZuApplicationPermissionPageIntent(context));
        }
        arrayList.add(getApplicationDetailsSettingIntent(context));
        arrayList.add(getManageApplicationSettingIntent());
        arrayList.add(getApplicationSettingIntent());
        arrayList.add(getAndroidSettingIntent());
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.hjq.permissions.permission.base.BasePermission
    public void checkSelfByManifestFile(Activity activity, List<IPermission> list, AndroidManifestInfo androidManifestInfo, List<PermissionManifestInfo> list2, PermissionManifestInfo permissionManifestInfo) {
        super.checkSelfByManifestFile(activity, list, androidManifestInfo, list2, permissionManifestInfo);
        if (PermissionVersion.getTargetVersion(activity) < 30) {
            return;
        }
        PermissionVersion.isAndroid11();
        if (findPermissionInfoByList(list2, "android.permission.QUERY_ALL_PACKAGES") == null && androidManifestInfo.queriesPackageList.isEmpty()) {
            throw new IllegalStateException("Please register permissions in the AndroidManifest.xml file <uses-permission android:name=\"android.permission.QUERY_ALL_PACKAGES\" />, or add the app package name to the <queries> tag in the AndroidManifest.xml file");
        }
    }

    private boolean isSupportRequestPermissionBySystem(Context context) {
        int i;
        try {
            PermissionInfo permissionInfo = context.getPackageManager().getPermissionInfo(getPermissionName(), 0);
            if (permissionInfo != null) {
                if (PermissionVersion.isAndroid9()) {
                    i = permissionInfo.getProtection();
                } else {
                    i = permissionInfo.protectionLevel & 15;
                }
                return i == 1;
            }
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        try {
            return Settings.Secure.getInt(context.getContentResolver(), "oem_installed_apps_runtime_permission_enable") == 1;
        } catch (Settings.SettingNotFoundException e2) {
            e2.printStackTrace();
            return false;
        }
    }

    private static boolean isSupportRequestPermissionByMiui() {
        if (DeviceOs.isMiui()) {
            return isExistOpPermission(MIUI_OP_GET_INSTALLED_APPS_FIELD_NAME);
        }
        return false;
    }

    private static boolean isSupportRequestPermissionByOneUi(Context context) {
        int i;
        if (!DeviceOs.isOneUi()) {
            return false;
        }
        try {
            PermissionInfo permissionInfo = context.getPackageManager().getPermissionInfo(ONE_UI_GET_APP_LIST_PERMISSION_NAME, 0);
            if (permissionInfo != null) {
                if (PermissionVersion.isAndroid9()) {
                    i = permissionInfo.getProtection();
                } else {
                    i = permissionInfo.protectionLevel & 15;
                }
                return i == 1;
            }
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return false;
    }

    private static boolean isSupportRequestPermissionByFlyme() {
        return DeviceOs.isFlyme() && DeviceOs.getOsBigVersionCode() >= 9;
    }

    private String getOpsNameByFlyme(Context context) {
        return context.getPackageName() + "_op_56";
    }
}
