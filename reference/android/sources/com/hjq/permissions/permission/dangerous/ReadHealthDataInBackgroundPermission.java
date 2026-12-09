package com.hjq.permissions.permission.dangerous;

import android.app.Activity;
import android.content.Context;
import android.os.Parcel;
import android.os.Parcelable;
import com.hjq.permissions.manifest.AndroidManifestInfo;
import com.hjq.permissions.manifest.node.PermissionManifestInfo;
import com.hjq.permissions.permission.PermissionLists;
import com.hjq.permissions.permission.base.IPermission;
import com.hjq.permissions.tools.PermissionApi;
import com.hjq.permissions.tools.PermissionUtils;
import com.hjq.permissions.tools.PermissionVersion;
import java.util.List;

/* loaded from: classes.dex */
public final class ReadHealthDataInBackgroundPermission extends HealthDataBasePermission {
    public static final Parcelable.Creator<ReadHealthDataInBackgroundPermission> CREATOR = new Parcelable.Creator<ReadHealthDataInBackgroundPermission>() { // from class: com.hjq.permissions.permission.dangerous.ReadHealthDataInBackgroundPermission.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ReadHealthDataInBackgroundPermission createFromParcel(Parcel parcel) {
            return new ReadHealthDataInBackgroundPermission(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ReadHealthDataInBackgroundPermission[] newArray(int i) {
            return new ReadHealthDataInBackgroundPermission[i];
        }
    };
    public static final String PERMISSION_NAME = "android.permission.health.READ_HEALTH_DATA_IN_BACKGROUND";

    @Override // com.hjq.permissions.permission.base.IPermission
    public int getFromAndroidVersion(Context context) {
        return 35;
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public String getPermissionName() {
        return "android.permission.health.READ_HEALTH_DATA_IN_BACKGROUND";
    }

    public ReadHealthDataInBackgroundPermission() {
    }

    private ReadHealthDataInBackgroundPermission(Parcel parcel) {
        super(parcel);
    }

    @Override // com.hjq.permissions.permission.base.BasePermission, com.hjq.permissions.permission.base.IPermission
    public List<IPermission> getOldPermissions(Context context) {
        if (PermissionVersion.isAndroid14()) {
            return null;
        }
        return PermissionUtils.asArrayList(PermissionLists.getBodySensorsBackgroundPermission());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.hjq.permissions.permission.dangerous.HealthDataBasePermission, com.hjq.permissions.permission.base.BasePermission
    public void checkSelfByManifestFile(Activity activity, List<IPermission> list, AndroidManifestInfo androidManifestInfo, List<PermissionManifestInfo> list2, PermissionManifestInfo permissionManifestInfo) {
        super.checkSelfByManifestFile(activity, list, androidManifestInfo, list2, permissionManifestInfo);
        if (getFromAndroidVersion(activity) > getMinSdkVersion(activity, androidManifestInfo)) {
            checkPermissionRegistrationStatus(list2, "android.permission.BODY_SENSORS_BACKGROUND", 34);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.hjq.permissions.permission.base.BasePermission
    public void checkSelfByRequestPermissions(Activity activity, List<IPermission> list) {
        super.checkSelfByRequestPermissions(activity, list);
        int i = -1;
        int i2 = -1;
        int i3 = -1;
        for (int i4 = 0; i4 < list.size(); i4++) {
            IPermission iPermission = list.get(i4);
            if (PermissionUtils.equalsPermission(iPermission, this)) {
                i2 = i4;
            } else if (PermissionUtils.equalsPermission(iPermission, "android.permission.health.READ_HEALTH_DATA_HISTORY")) {
                i = i4;
            } else if (PermissionApi.isHealthPermission(iPermission)) {
                i3 = i4;
            }
        }
        if (i != -1 && i > i2) {
            throw new IllegalArgumentException("Please place the " + getPermissionName() + "\" permission after the \"android.permission.health.READ_HEALTH_DATA_HISTORY\" permission");
        }
        if (i3 == -1 || i3 <= i2) {
            return;
        }
        throw new IllegalArgumentException("Please place the \"" + getPermissionName() + "\" permission after the \"" + list.get(i3) + "\" permission");
    }
}
