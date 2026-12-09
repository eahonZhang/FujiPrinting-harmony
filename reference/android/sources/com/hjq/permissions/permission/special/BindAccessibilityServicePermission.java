package com.hjq.permissions.permission.special;

import android.accessibilityservice.AccessibilityService;
import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Parcel;
import android.os.Parcelable;
import android.provider.Settings;
import android.text.TextUtils;
import com.hjq.permissions.manifest.AndroidManifestInfo;
import com.hjq.permissions.manifest.node.IntentFilterManifestInfo;
import com.hjq.permissions.manifest.node.MetaDataManifestInfo;
import com.hjq.permissions.manifest.node.PermissionManifestInfo;
import com.hjq.permissions.manifest.node.ServiceManifestInfo;
import com.hjq.permissions.permission.base.IPermission;
import com.hjq.permissions.permission.common.SpecialPermission;
import com.hjq.permissions.tools.PermissionUtils;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/* loaded from: classes.dex */
public final class BindAccessibilityServicePermission extends SpecialPermission {
    public static final Parcelable.Creator<BindAccessibilityServicePermission> CREATOR = new Parcelable.Creator<BindAccessibilityServicePermission>() { // from class: com.hjq.permissions.permission.special.BindAccessibilityServicePermission.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public BindAccessibilityServicePermission createFromParcel(Parcel parcel) {
            return new BindAccessibilityServicePermission(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public BindAccessibilityServicePermission[] newArray(int i) {
            return new BindAccessibilityServicePermission[i];
        }
    };
    public static final String PERMISSION_NAME = "android.permission.BIND_ACCESSIBILITY_SERVICE";
    private final String mAccessibilityServiceClassName;

    @Override // com.hjq.permissions.permission.base.IPermission
    public int getFromAndroidVersion(Context context) {
        return 16;
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public String getPermissionName() {
        return "android.permission.BIND_ACCESSIBILITY_SERVICE";
    }

    public BindAccessibilityServicePermission(Class<? extends AccessibilityService> cls) {
        this(cls.getName());
    }

    public BindAccessibilityServicePermission(String str) {
        this.mAccessibilityServiceClassName = str;
    }

    private BindAccessibilityServicePermission(Parcel parcel) {
        this((String) Objects.requireNonNull(parcel.readString()));
    }

    @Override // com.hjq.permissions.permission.base.BasePermission, android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        super.writeToParcel(parcel, i);
        parcel.writeString(this.mAccessibilityServiceClassName);
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public boolean isGrantedPermission(Context context, boolean z) {
        String string = Settings.Secure.getString(context.getContentResolver(), "enabled_accessibility_services");
        if (TextUtils.isEmpty(string)) {
            return false;
        }
        String str = PermissionUtils.isClassExist(this.mAccessibilityServiceClassName) ? this.mAccessibilityServiceClassName : null;
        for (String str2 : string.split(":")) {
            ComponentName unflattenFromString = ComponentName.unflattenFromString(str2);
            if (unflattenFromString != null) {
                if (str != null) {
                    if (context.getPackageName().equals(unflattenFromString.getPackageName()) && str.equals(unflattenFromString.getClassName())) {
                        return true;
                    }
                } else if (context.getPackageName().equals(unflattenFromString.getPackageName())) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public List<Intent> getPermissionSettingIntents(Context context, boolean z) {
        ArrayList arrayList = new ArrayList(2);
        arrayList.add(new Intent("android.settings.ACCESSIBILITY_SETTINGS"));
        arrayList.add(getAndroidSettingIntent());
        return arrayList;
    }

    @Override // com.hjq.permissions.permission.base.BasePermission, com.hjq.permissions.permission.base.IPermission
    public void checkCompliance(Activity activity, List<IPermission> list, AndroidManifestInfo androidManifestInfo) {
        super.checkCompliance(activity, list, androidManifestInfo);
        if (TextUtils.isEmpty(this.mAccessibilityServiceClassName)) {
            throw new IllegalArgumentException("Pass the ServiceClass parameter as empty");
        }
        if (PermissionUtils.isClassExist(this.mAccessibilityServiceClassName)) {
            return;
        }
        throw new IllegalArgumentException("The passed-in " + this.mAccessibilityServiceClassName + " is an invalid class");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.hjq.permissions.permission.base.BasePermission
    public void checkSelfByManifestFile(Activity activity, List<IPermission> list, AndroidManifestInfo androidManifestInfo, List<PermissionManifestInfo> list2, PermissionManifestInfo permissionManifestInfo) {
        boolean z;
        super.checkSelfByManifestFile(activity, list, androidManifestInfo, list2, permissionManifestInfo);
        for (ServiceManifestInfo serviceManifestInfo : androidManifestInfo.serviceInfoList) {
            if (serviceManifestInfo != null && PermissionUtils.reverseEqualsString(this.mAccessibilityServiceClassName, serviceManifestInfo.name)) {
                if (serviceManifestInfo.permission == null || !PermissionUtils.equalsPermission(this, serviceManifestInfo.permission)) {
                    throw new IllegalArgumentException("Please register permission node in the AndroidManifest.xml file, for example: <service android:name=\"" + this.mAccessibilityServiceClassName + "\" android:permission=\"" + getPermissionName() + "\" />");
                }
                List<IntentFilterManifestInfo> list3 = serviceManifestInfo.intentFilterInfoList;
                boolean z2 = true;
                if (list3 != null) {
                    Iterator<IntentFilterManifestInfo> it = list3.iterator();
                    while (it.hasNext()) {
                        if (it.next().actionList.contains("android.accessibilityservice.AccessibilityService")) {
                            z = true;
                            break;
                        }
                    }
                }
                z = false;
                if (!z) {
                    throw new IllegalArgumentException("Please add an intent filter for \"" + this.mAccessibilityServiceClassName + "\" in the AndroidManifest.xml file.\n\t\t<intent-filter>\n\t\t    <action android:name=\"android.accessibilityservice.AccessibilityService\" />\n\t\t</intent-filter>");
                }
                List<MetaDataManifestInfo> list4 = serviceManifestInfo.metaDataInfoList;
                if (list4 != null) {
                    for (MetaDataManifestInfo metaDataManifestInfo : list4) {
                        if ("android.accessibilityservice".equals(metaDataManifestInfo.name) && metaDataManifestInfo.resource != 0) {
                            break;
                        }
                    }
                }
                z2 = false;
                if (z2) {
                    return;
                }
                throw new IllegalArgumentException("Please add an meta data for \"" + this.mAccessibilityServiceClassName + "\" in the AndroidManifest.xml file.\n\t\t<meta-data>\n\t\t    android:name=\"android.accessibilityservice\"\n\t\t    android:resource=\"@xml/accessibility_service_config\" />");
            }
        }
        throw new IllegalArgumentException("The \"" + this.mAccessibilityServiceClassName + "\" component is not registered in the AndroidManifest.xml file");
    }

    public String getAccessibilityServiceClassName() {
        return this.mAccessibilityServiceClassName;
    }
}
