package com.hjq.permissions.permission.special;

import android.app.Activity;
import android.app.NotificationManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Parcel;
import android.os.Parcelable;
import android.provider.Settings;
import android.service.notification.NotificationListenerService;
import android.text.TextUtils;
import com.hjq.permissions.manifest.AndroidManifestInfo;
import com.hjq.permissions.manifest.node.IntentFilterManifestInfo;
import com.hjq.permissions.manifest.node.PermissionManifestInfo;
import com.hjq.permissions.manifest.node.ServiceManifestInfo;
import com.hjq.permissions.permission.base.IPermission;
import com.hjq.permissions.permission.common.SpecialPermission;
import com.hjq.permissions.tools.PermissionUtils;
import com.hjq.permissions.tools.PermissionVersion;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/* loaded from: classes.dex */
public final class BindNotificationListenerServicePermission extends SpecialPermission {
    public static final Parcelable.Creator<BindNotificationListenerServicePermission> CREATOR = new Parcelable.Creator<BindNotificationListenerServicePermission>() { // from class: com.hjq.permissions.permission.special.BindNotificationListenerServicePermission.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public BindNotificationListenerServicePermission createFromParcel(Parcel parcel) {
            return new BindNotificationListenerServicePermission(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public BindNotificationListenerServicePermission[] newArray(int i) {
            return new BindNotificationListenerServicePermission[i];
        }
    };
    public static final String PERMISSION_NAME = "android.permission.BIND_NOTIFICATION_LISTENER_SERVICE";
    private static final String SETTING_ENABLED_NOTIFICATION_LISTENERS = "enabled_notification_listeners";
    private final String mNotificationListenerServiceClassName;

    @Override // com.hjq.permissions.permission.base.IPermission
    public int getFromAndroidVersion(Context context) {
        return 18;
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public String getPermissionName() {
        return "android.permission.BIND_NOTIFICATION_LISTENER_SERVICE";
    }

    public BindNotificationListenerServicePermission(Class<? extends NotificationListenerService> cls) {
        this(cls.getName());
    }

    public BindNotificationListenerServicePermission(String str) {
        this.mNotificationListenerServiceClassName = str;
    }

    private BindNotificationListenerServicePermission(Parcel parcel) {
        this((String) Objects.requireNonNull(parcel.readString()));
    }

    @Override // com.hjq.permissions.permission.base.BasePermission, android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        super.writeToParcel(parcel, i);
        parcel.writeString(this.mNotificationListenerServiceClassName);
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public boolean isGrantedPermission(Context context, boolean z) {
        NotificationManager notificationManager;
        if (!PermissionVersion.isAndroid4_3()) {
            return true;
        }
        if (PermissionVersion.isAndroid6()) {
            notificationManager = (NotificationManager) context.getSystemService(NotificationManager.class);
        } else {
            notificationManager = (NotificationManager) context.getSystemService("notification");
        }
        String str = PermissionUtils.isClassExist(this.mNotificationListenerServiceClassName) ? this.mNotificationListenerServiceClassName : null;
        if (PermissionVersion.isAndroid8_1() && notificationManager != null && str != null) {
            return notificationManager.isNotificationListenerAccessGranted(new ComponentName(context, str));
        }
        String string = Settings.Secure.getString(context.getContentResolver(), SETTING_ENABLED_NOTIFICATION_LISTENERS);
        if (TextUtils.isEmpty(string)) {
            return false;
        }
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
        ArrayList arrayList = new ArrayList(3);
        if (PermissionVersion.isAndroid11() && PermissionUtils.isClassExist(this.mNotificationListenerServiceClassName)) {
            Intent intent = new Intent("android.settings.NOTIFICATION_LISTENER_DETAIL_SETTINGS");
            intent.putExtra("android.provider.extra.NOTIFICATION_LISTENER_COMPONENT_NAME", new ComponentName(context, this.mNotificationListenerServiceClassName).flattenToString());
            arrayList.add(intent);
        }
        PermissionVersion.isAndroid5_1();
        arrayList.add(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"));
        arrayList.add(getAndroidSettingIntent());
        return arrayList;
    }

    @Override // com.hjq.permissions.permission.base.BasePermission, com.hjq.permissions.permission.base.IPermission
    public void checkCompliance(Activity activity, List<IPermission> list, AndroidManifestInfo androidManifestInfo) {
        super.checkCompliance(activity, list, androidManifestInfo);
        if (TextUtils.isEmpty(this.mNotificationListenerServiceClassName)) {
            throw new IllegalArgumentException("Pass the ServiceClass parameter as empty");
        }
        if (PermissionUtils.isClassExist(this.mNotificationListenerServiceClassName)) {
            return;
        }
        throw new IllegalArgumentException("The passed-in " + this.mNotificationListenerServiceClassName + " is an invalid class");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.hjq.permissions.permission.base.BasePermission
    public void checkSelfByManifestFile(Activity activity, List<IPermission> list, AndroidManifestInfo androidManifestInfo, List<PermissionManifestInfo> list2, PermissionManifestInfo permissionManifestInfo) {
        boolean z;
        super.checkSelfByManifestFile(activity, list, androidManifestInfo, list2, permissionManifestInfo);
        for (ServiceManifestInfo serviceManifestInfo : androidManifestInfo.serviceInfoList) {
            if (serviceManifestInfo != null && PermissionUtils.reverseEqualsString(this.mNotificationListenerServiceClassName, serviceManifestInfo.name)) {
                if (serviceManifestInfo.permission == null || !PermissionUtils.equalsPermission(this, serviceManifestInfo.permission)) {
                    throw new IllegalArgumentException("Please register permission node in the AndroidManifest.xml file, for example: <service android:name=\"" + this.mNotificationListenerServiceClassName + "\" android:permission=\"" + getPermissionName() + "\" />");
                }
                PermissionVersion.isAndroid4_3();
                List<IntentFilterManifestInfo> list3 = serviceManifestInfo.intentFilterInfoList;
                if (list3 != null) {
                    Iterator<IntentFilterManifestInfo> it = list3.iterator();
                    while (it.hasNext()) {
                        if (it.next().actionList.contains("android.service.notification.NotificationListenerService")) {
                            z = true;
                            break;
                        }
                    }
                }
                z = false;
                if (z) {
                    return;
                }
                throw new IllegalArgumentException("Please add an intent filter for \"" + this.mNotificationListenerServiceClassName + "\" in the AndroidManifest.xml file.\n" + ("\t\t<intent-filter>\n\t\t    <action android:name=\"android.service.notification.NotificationListenerService\" />\n\t\t</intent-filter>"));
            }
        }
        throw new IllegalArgumentException("The \"" + this.mNotificationListenerServiceClassName + "\" component is not registered in the AndroidManifest.xml file");
    }

    public String getNotificationListenerServiceClassName() {
        return this.mNotificationListenerServiceClassName;
    }
}
