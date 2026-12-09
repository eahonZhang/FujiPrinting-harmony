package com.hjq.permissions.permission.dangerous;

import android.app.Activity;
import android.content.Context;
import android.os.Parcel;
import android.os.Parcelable;
import com.hjq.permissions.permission.PermissionLists;
import com.hjq.permissions.permission.base.IPermission;
import com.hjq.permissions.permission.common.DangerousPermission;
import com.hjq.permissions.tools.PermissionUtils;
import com.hjq.permissions.tools.PermissionVersion;
import java.util.List;

/* loaded from: classes.dex */
public final class AccessMediaLocationPermission extends DangerousPermission {
    public static final Parcelable.Creator<AccessMediaLocationPermission> CREATOR = new Parcelable.Creator<AccessMediaLocationPermission>() { // from class: com.hjq.permissions.permission.dangerous.AccessMediaLocationPermission.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public AccessMediaLocationPermission createFromParcel(Parcel parcel) {
            return new AccessMediaLocationPermission(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public AccessMediaLocationPermission[] newArray(int i) {
            return new AccessMediaLocationPermission[i];
        }
    };
    public static final String PERMISSION_NAME = "android.permission.ACCESS_MEDIA_LOCATION";

    @Override // com.hjq.permissions.permission.base.IPermission
    public int getFromAndroidVersion(Context context) {
        return 29;
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public String getPermissionName() {
        return "android.permission.ACCESS_MEDIA_LOCATION";
    }

    public AccessMediaLocationPermission() {
    }

    private AccessMediaLocationPermission(Parcel parcel) {
        super(parcel);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.hjq.permissions.permission.common.DangerousPermission
    public boolean isGrantedPermissionByStandardVersion(Context context, boolean z) {
        return isGrantedReadMediaPermission(context, z) && super.isGrantedPermissionByStandardVersion(context, z);
    }

    @Override // com.hjq.permissions.permission.common.DangerousPermission
    protected boolean isGrantedPermissionByLowVersion(Context context, boolean z) {
        return PermissionLists.getReadExternalStoragePermission().isGrantedPermission(context, z);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.hjq.permissions.permission.common.DangerousPermission
    public boolean isDoNotAskAgainPermissionByStandardVersion(Activity activity) {
        return isGrantedReadMediaPermission(activity, true) && super.isDoNotAskAgainPermissionByStandardVersion(activity);
    }

    @Override // com.hjq.permissions.permission.common.DangerousPermission
    protected boolean isDoNotAskAgainPermissionByLowVersion(Activity activity) {
        return PermissionLists.getReadExternalStoragePermission().isDoNotAskAgainPermission(activity);
    }

    private boolean isGrantedReadMediaPermission(Context context, boolean z) {
        if (PermissionVersion.isAndroid13() && PermissionVersion.getTargetVersion(context) >= 33) {
            return PermissionLists.getReadMediaImagesPermission().isGrantedPermission(context, z) || PermissionLists.getReadMediaVideoPermission().isGrantedPermission(context, z) || PermissionLists.getManageExternalStoragePermission().isGrantedPermission(context, z);
        }
        if (!PermissionVersion.isAndroid11() || PermissionVersion.getTargetVersion(context) < 30) {
            return PermissionLists.getReadExternalStoragePermission().isGrantedPermission(context, z);
        }
        return PermissionLists.getReadExternalStoragePermission().isGrantedPermission(context, z) || PermissionLists.getManageExternalStoragePermission().isGrantedPermission(context, z);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.hjq.permissions.permission.base.BasePermission
    public void checkSelfByRequestPermissions(Activity activity, List<IPermission> list) {
        super.checkSelfByRequestPermissions(activity, list);
        int i = -1;
        int i2 = -1;
        int i3 = -1;
        int i4 = -1;
        int i5 = -1;
        int i6 = -1;
        int i7 = -1;
        for (int i8 = 0; i8 < list.size(); i8++) {
            IPermission iPermission = list.get(i8);
            if (PermissionUtils.equalsPermission(iPermission, this)) {
                i2 = i8;
            } else if (PermissionUtils.equalsPermission(iPermission, "android.permission.READ_MEDIA_IMAGES")) {
                i = i8;
            } else if (PermissionUtils.equalsPermission(iPermission, "android.permission.READ_MEDIA_VIDEO")) {
                i3 = i8;
            } else if (PermissionUtils.equalsPermission(iPermission, "android.permission.READ_MEDIA_VISUAL_USER_SELECTED")) {
                i4 = i8;
            } else if (PermissionUtils.equalsPermission(iPermission, "android.permission.MANAGE_EXTERNAL_STORAGE")) {
                i5 = i8;
            } else if (PermissionUtils.equalsPermission(iPermission, "android.permission.READ_EXTERNAL_STORAGE")) {
                i6 = i8;
            } else if (PermissionUtils.equalsPermission(iPermission, "android.permission.WRITE_EXTERNAL_STORAGE")) {
                i7 = i8;
            }
        }
        if (i != -1 && i > i2) {
            throw new IllegalArgumentException("Please place the " + getPermissionName() + "\" permission after the \"android.permission.READ_MEDIA_IMAGES\" permission");
        }
        if (i3 != -1 && i3 > i2) {
            throw new IllegalArgumentException("Please place the \"" + getPermissionName() + "\" permission after the \"android.permission.READ_MEDIA_VIDEO\" permission");
        }
        if (i4 != -1 && i4 > i2) {
            throw new IllegalArgumentException("Please place the \"" + getPermissionName() + "\" permission after the \"android.permission.READ_MEDIA_VISUAL_USER_SELECTED\" permission");
        }
        if (i5 != -1 && i5 > i2) {
            throw new IllegalArgumentException("Please place the \"" + getPermissionName() + "\" permission after the \"android.permission.MANAGE_EXTERNAL_STORAGE\" permission");
        }
        if (i6 != -1 && i6 > i2) {
            throw new IllegalArgumentException("Please place the \"" + getPermissionName() + "\" permission after the \"android.permission.READ_EXTERNAL_STORAGE\" permission");
        }
        if (i7 != -1 && i7 > i2) {
            throw new IllegalArgumentException("Please place the \"" + getPermissionName() + "\" permission after the \"android.permission.WRITE_EXTERNAL_STORAGE\" permission");
        }
        if (PermissionVersion.getTargetVersion(activity) >= 33) {
            if (PermissionUtils.containsPermission(list, "android.permission.READ_MEDIA_IMAGES") || PermissionUtils.containsPermission(list, "android.permission.READ_MEDIA_VIDEO") || PermissionUtils.containsPermission(list, "android.permission.MANAGE_EXTERNAL_STORAGE")) {
                return;
            }
            throw new IllegalArgumentException("You must add \"android.permission.READ_MEDIA_IMAGES\" or \"android.permission.READ_MEDIA_VIDEO\" or \"android.permission.MANAGE_EXTERNAL_STORAGE\" rights to apply for \"" + getPermissionName() + "\" rights");
        }
        if (PermissionUtils.containsPermission(list, "android.permission.READ_EXTERNAL_STORAGE") || PermissionUtils.containsPermission(list, "android.permission.MANAGE_EXTERNAL_STORAGE")) {
            return;
        }
        throw new IllegalArgumentException("You must add \"android.permission.READ_EXTERNAL_STORAGE\" or \"android.permission.MANAGE_EXTERNAL_STORAGE\" rights to apply for \"" + getPermissionName() + "\" rights");
    }
}
