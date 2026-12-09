package com.hjq.permissions.permission.special;

import android.app.Activity;
import android.app.admin.DeviceAdminReceiver;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;
import com.hjq.permissions.manifest.AndroidManifestInfo;
import com.hjq.permissions.manifest.node.BroadcastReceiverManifestInfo;
import com.hjq.permissions.manifest.node.IntentFilterManifestInfo;
import com.hjq.permissions.manifest.node.MetaDataManifestInfo;
import com.hjq.permissions.manifest.node.PermissionManifestInfo;
import com.hjq.permissions.permission.PermissionNames;
import com.hjq.permissions.permission.base.IPermission;
import com.hjq.permissions.permission.common.SpecialPermission;
import com.hjq.permissions.tools.PermissionUtils;
import com.hjq.permissions.tools.PermissionVersion;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/* loaded from: classes.dex */
public final class BindDeviceAdminPermission extends SpecialPermission {
    public static final Parcelable.Creator<BindDeviceAdminPermission> CREATOR = new Parcelable.Creator<BindDeviceAdminPermission>() { // from class: com.hjq.permissions.permission.special.BindDeviceAdminPermission.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public BindDeviceAdminPermission createFromParcel(Parcel parcel) {
            return new BindDeviceAdminPermission(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public BindDeviceAdminPermission[] newArray(int i) {
            return new BindDeviceAdminPermission[i];
        }
    };
    private final String mDeviceAdminReceiverClassName;
    private final String mExtraAddExplanation;

    @Override // com.hjq.permissions.permission.base.IPermission
    public int getFromAndroidVersion(Context context) {
        return 8;
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public String getPermissionName() {
        return PermissionNames.BIND_DEVICE_ADMIN;
    }

    public BindDeviceAdminPermission(Class<? extends DeviceAdminReceiver> cls, String str) {
        this(cls.getName(), str);
    }

    public BindDeviceAdminPermission(String str, String str2) {
        this.mDeviceAdminReceiverClassName = str;
        this.mExtraAddExplanation = str2;
    }

    private BindDeviceAdminPermission(Parcel parcel) {
        this((String) Objects.requireNonNull(parcel.readString()), parcel.readString());
    }

    @Override // com.hjq.permissions.permission.base.BasePermission, android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        super.writeToParcel(parcel, i);
        parcel.writeString(this.mDeviceAdminReceiverClassName);
        parcel.writeString(this.mExtraAddExplanation);
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public boolean isGrantedPermission(Context context, boolean z) {
        DevicePolicyManager devicePolicyManager;
        if (PermissionVersion.isAndroid6()) {
            devicePolicyManager = (DevicePolicyManager) context.getSystemService(DevicePolicyManager.class);
        } else {
            devicePolicyManager = (DevicePolicyManager) context.getSystemService("device_policy");
        }
        if (devicePolicyManager == null) {
            return false;
        }
        return devicePolicyManager.isAdminActive(new ComponentName(context, this.mDeviceAdminReceiverClassName));
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public List<Intent> getPermissionSettingIntents(Context context, boolean z) {
        ArrayList arrayList = new ArrayList(2);
        Intent intent = new Intent("android.app.action.ADD_DEVICE_ADMIN");
        intent.putExtra("android.app.extra.DEVICE_ADMIN", new ComponentName(context, this.mDeviceAdminReceiverClassName));
        intent.putExtra("android.app.extra.ADD_EXPLANATION", this.mExtraAddExplanation);
        arrayList.add(intent);
        arrayList.add(getAndroidSettingIntent());
        return arrayList;
    }

    @Override // com.hjq.permissions.permission.base.BasePermission, com.hjq.permissions.permission.base.IPermission
    public void checkCompliance(Activity activity, List<IPermission> list, AndroidManifestInfo androidManifestInfo) {
        super.checkCompliance(activity, list, androidManifestInfo);
        if (TextUtils.isEmpty(this.mDeviceAdminReceiverClassName)) {
            throw new IllegalArgumentException("Pass the BroadcastReceiverClass parameter as empty");
        }
        if (PermissionUtils.isClassExist(this.mDeviceAdminReceiverClassName)) {
            return;
        }
        throw new IllegalArgumentException("The passed-in " + this.mDeviceAdminReceiverClassName + " is an invalid class");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.hjq.permissions.permission.base.BasePermission
    public void checkSelfByManifestFile(Activity activity, List<IPermission> list, AndroidManifestInfo androidManifestInfo, List<PermissionManifestInfo> list2, PermissionManifestInfo permissionManifestInfo) {
        boolean z;
        super.checkSelfByManifestFile(activity, list, androidManifestInfo, list2, permissionManifestInfo);
        for (BroadcastReceiverManifestInfo broadcastReceiverManifestInfo : androidManifestInfo.receiverInfoList) {
            if (broadcastReceiverManifestInfo != null && PermissionUtils.reverseEqualsString(this.mDeviceAdminReceiverClassName, broadcastReceiverManifestInfo.name)) {
                if (broadcastReceiverManifestInfo.permission == null || !PermissionUtils.equalsPermission(this, broadcastReceiverManifestInfo.permission)) {
                    throw new IllegalArgumentException("Please register permission node in the AndroidManifest.xml file, for example: <receiver android:name=\"" + this.mDeviceAdminReceiverClassName + "\" android:permission=\"" + getPermissionName() + "\" />");
                }
                List<IntentFilterManifestInfo> list3 = broadcastReceiverManifestInfo.intentFilterInfoList;
                boolean z2 = true;
                if (list3 != null) {
                    Iterator<IntentFilterManifestInfo> it = list3.iterator();
                    while (it.hasNext()) {
                        if (it.next().actionList.contains("android.app.action.DEVICE_ADMIN_ENABLED")) {
                            z = true;
                            break;
                        }
                    }
                }
                z = false;
                if (!z) {
                    throw new IllegalArgumentException("Please add an intent filter for \"" + this.mDeviceAdminReceiverClassName + "\" in the AndroidManifest.xml file.\n\t\t<intent-filter>\n\t\t    <action android:name=\"android.app.action.DEVICE_ADMIN_ENABLED\" />\n\t\t</intent-filter>");
                }
                List<MetaDataManifestInfo> list4 = broadcastReceiverManifestInfo.metaDataInfoList;
                if (list4 != null) {
                    for (MetaDataManifestInfo metaDataManifestInfo : list4) {
                        if ("android.app.device_admin".equals(metaDataManifestInfo.name) && metaDataManifestInfo.resource != 0) {
                            break;
                        }
                    }
                }
                z2 = false;
                if (z2) {
                    return;
                }
                throw new IllegalArgumentException("Please add an meta data for \"" + this.mDeviceAdminReceiverClassName + "\" in the AndroidManifest.xml file.\n\t\t<meta-data>\n\t\t    android:name=\"android.app.device_admin\"\n\t\t    android:resource=\"@xml/device_admin_config\" />");
            }
        }
        throw new IllegalArgumentException("The \"" + this.mDeviceAdminReceiverClassName + "\" component is not registered in the AndroidManifest.xml file");
    }

    public String getDeviceAdminReceiverClassName() {
        return this.mDeviceAdminReceiverClassName;
    }

    public String getExtraAddExplanation() {
        return this.mExtraAddExplanation;
    }
}
