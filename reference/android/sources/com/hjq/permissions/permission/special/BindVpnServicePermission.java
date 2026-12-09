package com.hjq.permissions.permission.special;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.VpnService;
import android.os.Parcel;
import android.os.Parcelable;
import com.hjq.device.compat.DeviceOs;
import com.hjq.permissions.manifest.AndroidManifestInfo;
import com.hjq.permissions.manifest.node.IntentFilterManifestInfo;
import com.hjq.permissions.manifest.node.PermissionManifestInfo;
import com.hjq.permissions.manifest.node.ServiceManifestInfo;
import com.hjq.permissions.permission.PermissionPageType;
import com.hjq.permissions.permission.base.IPermission;
import com.hjq.permissions.permission.common.SpecialPermission;
import com.hjq.permissions.tools.PermissionUtils;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes.dex */
public final class BindVpnServicePermission extends SpecialPermission {
    public static final Parcelable.Creator<BindVpnServicePermission> CREATOR = new Parcelable.Creator<BindVpnServicePermission>() { // from class: com.hjq.permissions.permission.special.BindVpnServicePermission.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public BindVpnServicePermission createFromParcel(Parcel parcel) {
            return new BindVpnServicePermission(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public BindVpnServicePermission[] newArray(int i) {
            return new BindVpnServicePermission[i];
        }
    };
    public static final String PERMISSION_NAME = "android.permission.BIND_VPN_SERVICE";

    @Override // com.hjq.permissions.permission.base.IPermission
    public int getFromAndroidVersion(Context context) {
        return 14;
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public String getPermissionName() {
        return "android.permission.BIND_VPN_SERVICE";
    }

    public BindVpnServicePermission() {
    }

    private BindVpnServicePermission(Parcel parcel) {
        super(parcel);
    }

    @Override // com.hjq.permissions.permission.common.SpecialPermission, com.hjq.permissions.permission.base.IPermission
    public PermissionPageType getPermissionPageType(Context context) {
        if (!DeviceOs.isColorOs() || (DeviceOs.getOsBigVersionCode() < 16 && !DeviceOs.getOsVersionName().startsWith("15.0.0"))) {
            return VpnService.prepare(context) != null ? PermissionPageType.TRANSPARENT_ACTIVITY : PermissionPageType.OPAQUE_ACTIVITY;
        }
        return PermissionPageType.OPAQUE_ACTIVITY;
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public boolean isGrantedPermission(Context context, boolean z) {
        return VpnService.prepare(context) == null;
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public List<Intent> getPermissionSettingIntents(Context context, boolean z) {
        ArrayList arrayList = new ArrayList(2);
        arrayList.add(VpnService.prepare(context));
        arrayList.add(getAndroidSettingIntent());
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.hjq.permissions.permission.base.BasePermission
    public void checkSelfByManifestFile(Activity activity, List<IPermission> list, AndroidManifestInfo androidManifestInfo, List<PermissionManifestInfo> list2, PermissionManifestInfo permissionManifestInfo) {
        super.checkSelfByManifestFile(activity, list, androidManifestInfo, list2, permissionManifestInfo);
        List<ServiceManifestInfo> list3 = androidManifestInfo.serviceInfoList;
        boolean z = false;
        for (int i = 0; i < list3.size(); i++) {
            ServiceManifestInfo serviceManifestInfo = list3.get(i);
            String str = serviceManifestInfo.permission;
            if (str != null && PermissionUtils.equalsPermission(this, str)) {
                List<IntentFilterManifestInfo> list4 = serviceManifestInfo.intentFilterInfoList;
                if (list4 != null) {
                    Iterator<IntentFilterManifestInfo> it = list4.iterator();
                    while (true) {
                        if (it.hasNext()) {
                            if (it.next().actionList.contains("android.net.VpnService")) {
                                z = true;
                                break;
                            }
                        } else {
                            break;
                        }
                    }
                }
                if (z) {
                    return;
                }
                throw new IllegalArgumentException("Please add an intent filter for \"" + serviceManifestInfo.name + "\" in the AndroidManifest.xml file.\n\t\t<intent-filter>\n\t\t    <action android:name=\"android.net.VpnService\" />\n\t\t</intent-filter>");
            }
        }
        throw new IllegalArgumentException("No Service was found to have registered the android:permission=\"" + getPermissionName() + "\" property, Please register this property to VpnService subclass by AndroidManifest.xml file, otherwise it will lead to can't apply for the permission");
    }
}
