package com.hjq.permissions.permission.base;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Parcelable;
import com.android.tools.r8.annotations.SynthesizedClassV2;
import com.hjq.permissions.manifest.AndroidManifestInfo;
import com.hjq.permissions.permission.PermissionChannel;
import com.hjq.permissions.permission.PermissionPageType;
import com.hjq.permissions.tools.PermissionVersion;
import java.util.List;

/* loaded from: classes.dex */
public interface IPermission extends Parcelable {
    void checkCompliance(Activity activity, List<IPermission> list, AndroidManifestInfo androidManifestInfo);

    List<IPermission> getForegroundPermissions(Context context);

    int getFromAndroidVersion(Context context);

    int getMinTargetSdkVersion(Context context);

    List<IPermission> getOldPermissions(Context context);

    PermissionChannel getPermissionChannel(Context context);

    String getPermissionGroup(Context context);

    String getPermissionName();

    PermissionPageType getPermissionPageType(Context context);

    List<Intent> getPermissionSettingIntents(Context context);

    List<Intent> getPermissionSettingIntents(Context context, boolean z);

    int getRequestIntervalTime(Context context);

    int getResultWaitTime(Context context);

    boolean isBackgroundPermission(Context context);

    boolean isDoNotAskAgainPermission(Activity activity);

    boolean isGrantedPermission(Context context);

    boolean isGrantedPermission(Context context, boolean z);

    boolean isSupportRequestPermission(Context context);

    @SynthesizedClassV2(kind = 8, versionHash = "7a5b85d3ee2e0991ca3502602e9389a98f55c0576b887125894a7ec03823f8d3")
    /* renamed from: com.hjq.permissions.permission.base.IPermission$-CC, reason: invalid class name */
    /* loaded from: classes.dex */
    public final /* synthetic */ class CC {
        public static void $default$checkCompliance(IPermission _this, Activity activity, List list, AndroidManifestInfo androidManifestInfo) {
        }

        public static List $default$getForegroundPermissions(IPermission _this, Context context) {
            return null;
        }

        public static List $default$getOldPermissions(IPermission _this, Context context) {
            return null;
        }

        public static String $default$getPermissionGroup(IPermission _this, Context context) {
            return null;
        }

        public static int $default$getRequestIntervalTime(IPermission _this, Context context) {
            return 0;
        }

        public static int $default$getResultWaitTime(IPermission _this, Context context) {
            return 0;
        }

        public static boolean $default$isBackgroundPermission(IPermission _this, Context context) {
            if (_this.getForegroundPermissions(context) == null) {
                return false;
            }
            return !r1.isEmpty();
        }

        public static boolean $default$isSupportRequestPermission(IPermission _this, Context context) {
            return _this.getFromAndroidVersion(context) <= PermissionVersion.getCurrentVersion();
        }
    }
}
