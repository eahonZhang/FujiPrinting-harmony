package com.hjq.permissions.permission.base;

import android.app.Activity;
import android.app.AppOpsManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Parcel;
import com.hjq.permissions.manifest.AndroidManifestInfo;
import com.hjq.permissions.manifest.node.PermissionManifestInfo;
import com.hjq.permissions.permission.base.IPermission;
import com.hjq.permissions.tools.PermissionSettingPage;
import com.hjq.permissions.tools.PermissionUtils;
import com.hjq.permissions.tools.PermissionVersion;
import java.lang.reflect.InvocationTargetException;
import java.util.List;

/* loaded from: classes.dex */
public abstract class BasePermission implements IPermission {
    public static final int MODE_UNKNOWN = -1;

    /* JADX INFO: Access modifiers changed from: protected */
    public void checkSelfByRequestPermissions(Activity activity, List<IPermission> list) {
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public /* synthetic */ List getForegroundPermissions(Context context) {
        return IPermission.CC.$default$getForegroundPermissions(this, context);
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public /* synthetic */ int getMinTargetSdkVersion(Context context) {
        int fromAndroidVersion;
        fromAndroidVersion = getFromAndroidVersion(context);
        return fromAndroidVersion;
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public /* synthetic */ List getOldPermissions(Context context) {
        return IPermission.CC.$default$getOldPermissions(this, context);
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public /* synthetic */ String getPermissionGroup(Context context) {
        return IPermission.CC.$default$getPermissionGroup(this, context);
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public /* synthetic */ List getPermissionSettingIntents(Context context) {
        List permissionSettingIntents;
        permissionSettingIntents = getPermissionSettingIntents(context, true);
        return permissionSettingIntents;
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public /* synthetic */ int getRequestIntervalTime(Context context) {
        return IPermission.CC.$default$getRequestIntervalTime(this, context);
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public /* synthetic */ int getResultWaitTime(Context context) {
        return IPermission.CC.$default$getResultWaitTime(this, context);
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public /* synthetic */ boolean isBackgroundPermission(Context context) {
        return IPermission.CC.$default$isBackgroundPermission(this, context);
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public /* synthetic */ boolean isGrantedPermission(Context context) {
        boolean isGrantedPermission;
        isGrantedPermission = isGrantedPermission(context, true);
        return isGrantedPermission;
    }

    protected abstract boolean isRegisterPermissionByManifestFile();

    @Override // com.hjq.permissions.permission.base.IPermission
    public /* synthetic */ boolean isSupportRequestPermission(Context context) {
        return IPermission.CC.$default$isSupportRequestPermission(this, context);
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public BasePermission() {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public BasePermission(Parcel parcel) {
    }

    public String toString() {
        return getPermissionName();
    }

    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (obj instanceof IPermission) {
            return PermissionUtils.equalsPermission(this, (IPermission) obj);
        }
        if (obj instanceof String) {
            return PermissionUtils.equalsPermission(this, (String) obj);
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Uri getPackageNameUri(Context context) {
        return PermissionUtils.getPackageNameUri(context);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Intent getApplicationDetailsSettingIntent(Context context) {
        return PermissionSettingPage.getApplicationDetailsSettingsIntent(context, this);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static Intent getManageApplicationSettingIntent() {
        return PermissionSettingPage.getManageApplicationSettingsIntent();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static Intent getApplicationSettingIntent() {
        return PermissionSettingPage.getApplicationSettingsIntent();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Intent getAndroidSettingIntent() {
        return PermissionSettingPage.getAndroidSettingsIntent();
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public void checkCompliance(Activity activity, List<IPermission> list, AndroidManifestInfo androidManifestInfo) {
        checkSelfByTargetSdkVersion(activity);
        if (androidManifestInfo != null) {
            List<PermissionManifestInfo> list2 = androidManifestInfo.permissionInfoList;
            checkSelfByManifestFile(activity, list, androidManifestInfo, list2, findPermissionInfoByList(list2, getPermissionName()));
        }
        checkSelfByRequestPermissions(activity, list);
    }

    protected void checkSelfByTargetSdkVersion(Context context) {
        int minTargetSdkVersion = getMinTargetSdkVersion(context);
        if (PermissionVersion.getTargetVersion(context) >= minTargetSdkVersion) {
            return;
        }
        throw new IllegalStateException("Request \"" + getPermissionName() + "\" permission, The targetSdkVersion SDK must be " + minTargetSdkVersion + " or more, if you do not want to upgrade targetSdkVersion, please apply with the old permission");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void checkSelfByManifestFile(Activity activity, List<IPermission> list, AndroidManifestInfo androidManifestInfo, List<PermissionManifestInfo> list2, PermissionManifestInfo permissionManifestInfo) {
        if (isRegisterPermissionByManifestFile()) {
            checkPermissionRegistrationStatus(permissionManifestInfo, getPermissionName());
        }
    }

    protected static void checkPermissionRegistrationStatus(PermissionManifestInfo permissionManifestInfo, String str) {
        checkPermissionRegistrationStatus(permissionManifestInfo, str, Integer.MAX_VALUE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static void checkPermissionRegistrationStatus(List<PermissionManifestInfo> list, String str) {
        checkPermissionRegistrationStatus(list, str, Integer.MAX_VALUE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static void checkPermissionRegistrationStatus(List<PermissionManifestInfo> list, String str, int i) {
        checkPermissionRegistrationStatus(list != null ? findPermissionInfoByList(list, str) : null, str, i);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static void checkPermissionRegistrationStatus(PermissionManifestInfo permissionManifestInfo, String str, int i) {
        String str2;
        if (permissionManifestInfo == null) {
            throw new IllegalStateException("Please register permissions in the AndroidManifest.xml file <uses-permission android:name=\"" + str + "\" />");
        }
        int i2 = permissionManifestInfo.maxSdkVersion;
        if (i2 < i) {
            StringBuilder sb = new StringBuilder("The AndroidManifest.xml file <uses-permission android:name=\"");
            sb.append(str);
            sb.append("\" android:maxSdkVersion=\"");
            sb.append(i2);
            sb.append("\" /> does not meet the requirements, ");
            if (i != Integer.MAX_VALUE) {
                str2 = "the minimum requirement for maxSdkVersion is " + i;
            } else {
                str2 = "please delete the android:maxSdkVersion=\"" + i2 + "\" attribute";
            }
            sb.append(str2);
            throw new IllegalArgumentException(sb.toString());
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static int getMinSdkVersion(Context context, AndroidManifestInfo androidManifestInfo) {
        if (PermissionVersion.isAndroid7()) {
            return context.getApplicationInfo().minSdkVersion;
        }
        if (androidManifestInfo == null || androidManifestInfo.usesSdkInfo == null) {
            return 17;
        }
        return androidManifestInfo.usesSdkInfo.minSdkVersion;
    }

    public static PermissionManifestInfo findPermissionInfoByList(List<PermissionManifestInfo> list, String str) {
        for (PermissionManifestInfo permissionManifestInfo : list) {
            if (PermissionUtils.equalsPermission(permissionManifestInfo.name, str)) {
                return permissionManifestInfo;
            }
        }
        return null;
    }

    public static boolean checkSelfPermission(Context context, String str) {
        return context.checkSelfPermission(str) == 0;
    }

    public static boolean shouldShowRequestPermissionRationale(Activity activity, String str) {
        if (PermissionVersion.getCurrentVersion() == 31) {
            try {
                return ((Boolean) PackageManager.class.getMethod("shouldShowRequestPermissionRationale", String.class).invoke(activity.getApplication().getPackageManager(), str)).booleanValue();
            } catch (IllegalAccessException | NoSuchMethodException | InvocationTargetException e) {
                e.printStackTrace();
            }
        }
        return activity.shouldShowRequestPermissionRationale(str);
    }

    public static boolean checkOpPermission(Context context, String str, boolean z) {
        int opPermissionMode = getOpPermissionMode(context, str);
        return opPermissionMode == -1 ? z : opPermissionMode == 0;
    }

    public static boolean checkOpPermission(Context context, String str, int i, boolean z) {
        int opPermissionMode = getOpPermissionMode(context, str, i);
        return opPermissionMode == -1 ? z : opPermissionMode == 0;
    }

    public static int getOpPermissionMode(Context context, String str) {
        AppOpsManager appOpsManager;
        if (PermissionVersion.isAndroid6()) {
            appOpsManager = (AppOpsManager) context.getSystemService(AppOpsManager.class);
        } else {
            appOpsManager = (AppOpsManager) context.getSystemService("appops");
        }
        if (appOpsManager == null) {
            return -1;
        }
        try {
            if (PermissionVersion.isAndroid10()) {
                return appOpsManager.unsafeCheckOpNoThrow(str, context.getApplicationInfo().uid, context.getPackageName());
            }
            return appOpsManager.checkOpNoThrow(str, context.getApplicationInfo().uid, context.getPackageName());
        } catch (Throwable th) {
            th.printStackTrace();
            return -1;
        }
    }

    public static int getOpPermissionMode(Context context, String str, int i) {
        AppOpsManager appOpsManager;
        if (PermissionVersion.isAndroid6()) {
            appOpsManager = (AppOpsManager) context.getSystemService(AppOpsManager.class);
        } else {
            appOpsManager = (AppOpsManager) context.getSystemService("appops");
        }
        if (appOpsManager == null) {
            return -1;
        }
        try {
            Class<?> cls = Class.forName(AppOpsManager.class.getName());
            try {
                i = ((Integer) cls.getDeclaredField(str).get(Integer.class)).intValue();
            } catch (NoSuchFieldException unused) {
            }
            return ((Integer) cls.getMethod("checkOpNoThrow", Integer.TYPE, Integer.TYPE, String.class).invoke(appOpsManager, Integer.valueOf(i), Integer.valueOf(context.getApplicationInfo().uid), context.getPackageName())).intValue();
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    public static boolean isExistOpPermission(String str) {
        try {
            Class.forName(AppOpsManager.class.getName()).getDeclaredField(str);
            return true;
        } catch (Exception unused) {
            return false;
        }
    }
}
