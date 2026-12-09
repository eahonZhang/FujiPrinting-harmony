package com.hjq.permissions.permission.dangerous;

import android.app.Activity;
import android.content.Context;
import android.os.Parcel;
import android.os.Parcelable;
import com.hjq.permissions.manifest.AndroidManifestInfo;
import com.hjq.permissions.manifest.node.PermissionManifestInfo;
import com.hjq.permissions.permission.PermissionGroups;
import com.hjq.permissions.permission.PermissionLists;
import com.hjq.permissions.permission.PermissionNames;
import com.hjq.permissions.permission.base.IPermission;
import com.hjq.permissions.permission.common.DangerousPermission;
import com.hjq.permissions.tools.PermissionUtils;
import com.hjq.permissions.tools.PermissionVersion;
import java.util.List;

/* loaded from: classes.dex */
public final class BluetoothScanPermission extends DangerousPermission {
    public static final Parcelable.Creator<BluetoothScanPermission> CREATOR = new Parcelable.Creator<BluetoothScanPermission>() { // from class: com.hjq.permissions.permission.dangerous.BluetoothScanPermission.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public BluetoothScanPermission createFromParcel(Parcel parcel) {
            return new BluetoothScanPermission(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public BluetoothScanPermission[] newArray(int i) {
            return new BluetoothScanPermission[i];
        }
    };
    public static final String PERMISSION_NAME = "android.permission.BLUETOOTH_SCAN";

    @Override // com.hjq.permissions.permission.base.IPermission
    public int getFromAndroidVersion(Context context) {
        return 31;
    }

    @Override // com.hjq.permissions.permission.base.BasePermission, com.hjq.permissions.permission.base.IPermission
    public int getMinTargetSdkVersion(Context context) {
        return 23;
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public String getPermissionName() {
        return "android.permission.BLUETOOTH_SCAN";
    }

    public BluetoothScanPermission() {
    }

    private BluetoothScanPermission(Parcel parcel) {
        super(parcel);
    }

    @Override // com.hjq.permissions.permission.base.BasePermission, com.hjq.permissions.permission.base.IPermission
    public String getPermissionGroup(Context context) {
        return PermissionVersion.isAndroid12() ? PermissionGroups.NEARBY_DEVICES : PermissionGroups.LOCATION;
    }

    @Override // com.hjq.permissions.permission.base.BasePermission, com.hjq.permissions.permission.base.IPermission
    public List<IPermission> getOldPermissions(Context context) {
        return PermissionUtils.asArrayList(PermissionLists.getAccessFineLocationPermission());
    }

    @Override // com.hjq.permissions.permission.common.DangerousPermission
    protected boolean isGrantedPermissionByLowVersion(Context context, boolean z) {
        return PermissionLists.getAccessFineLocationPermission().isGrantedPermission(context, z);
    }

    @Override // com.hjq.permissions.permission.common.DangerousPermission
    protected boolean isDoNotAskAgainPermissionByLowVersion(Activity activity) {
        return PermissionLists.getAccessFineLocationPermission().isDoNotAskAgainPermission(activity);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.hjq.permissions.permission.base.BasePermission
    public void checkSelfByManifestFile(Activity activity, List<IPermission> list, AndroidManifestInfo androidManifestInfo, List<PermissionManifestInfo> list2, PermissionManifestInfo permissionManifestInfo) {
        String str;
        super.checkSelfByManifestFile(activity, list, androidManifestInfo, list2, permissionManifestInfo);
        if (getFromAndroidVersion(activity) > getMinSdkVersion(activity, androidManifestInfo)) {
            checkPermissionRegistrationStatus(list2, "android.permission.BLUETOOTH_ADMIN", 30);
            checkPermissionRegistrationStatus(list2, PermissionNames.ACCESS_FINE_LOCATION, 30);
        }
        if (PermissionUtils.containsPermission(list, PermissionNames.ACCESS_FINE_LOCATION) || permissionManifestInfo == null || permissionManifestInfo.neverForLocation()) {
            return;
        }
        if (permissionManifestInfo.maxSdkVersion != Integer.MAX_VALUE) {
            str = "android:maxSdkVersion=\"" + permissionManifestInfo.maxSdkVersion + "\" ";
        } else {
            str = "";
        }
        throw new IllegalArgumentException("If your app doesn't use " + permissionManifestInfo.name + " to get physical location, please change the <uses-permission android:name=\"" + permissionManifestInfo.name + "\" " + str + "/> node in the manifest file to <uses-permission android:name=\"" + permissionManifestInfo.name + "\" android:usesPermissionFlags=\"neverForLocation\" " + str + "/> node, if your app need use \"" + permissionManifestInfo.name + "\" to get physical location, also need to add \"android.permission.ACCESS_FINE_LOCATION\" permissions");
    }
}
