package com.hjq.permissions;

import android.app.Activity;
import android.app.Fragment;
import android.content.Context;
import androidx.fragment.app.FragmentActivity;
import com.hjq.permissions.core.OnPermissionFragmentCallback;
import com.hjq.permissions.fragment.factory.PermissionFragmentFactory;
import com.hjq.permissions.fragment.factory.PermissionFragmentFactoryByAndroid;
import com.hjq.permissions.fragment.factory.PermissionFragmentFactoryByAndroidX;
import com.hjq.permissions.manifest.AndroidManifestParser;
import com.hjq.permissions.permission.PermissionChannel;
import com.hjq.permissions.permission.base.IPermission;
import com.hjq.permissions.start.StartActivityAgent;
import com.hjq.permissions.tools.PermissionApi;
import com.hjq.permissions.tools.PermissionChecker;
import com.hjq.permissions.tools.PermissionSettingPage;
import com.hjq.permissions.tools.PermissionUtils;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public final class XXPermissions {
    public static final int REQUEST_CODE = 1025;
    private static Boolean sCheckMode;
    private static Class<? extends OnPermissionDescription> sPermissionDescriptionClass;
    private static Class<? extends OnPermissionInterceptor> sPermissionInterceptorClass;
    private Boolean mCheckMode;
    private final Context mContext;
    private Fragment mFragment;
    private OnPermissionDescription mPermissionDescription;
    private OnPermissionInterceptor mPermissionInterceptor;
    private final List<IPermission> mRequestList = new ArrayList();
    private androidx.fragment.app.Fragment mXFragment;

    public static XXPermissions with(Context context) {
        return new XXPermissions(context);
    }

    public static XXPermissions with(Fragment fragment) {
        return new XXPermissions(fragment);
    }

    public static XXPermissions with(androidx.fragment.app.Fragment fragment) {
        return new XXPermissions(fragment);
    }

    public static void setCheckMode(boolean z) {
        sCheckMode = Boolean.valueOf(z);
    }

    public static void setPermissionInterceptor(Class<? extends OnPermissionInterceptor> cls) {
        sPermissionInterceptorClass = cls;
    }

    public static OnPermissionInterceptor getPermissionInterceptor() {
        Class<? extends OnPermissionInterceptor> cls = sPermissionInterceptorClass;
        if (cls != null) {
            try {
                return cls.newInstance();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return new DefaultPermissionInterceptor();
    }

    public static void setPermissionDescription(Class<? extends OnPermissionDescription> cls) {
        sPermissionDescriptionClass = cls;
    }

    public static OnPermissionDescription getPermissionDescription() {
        Class<? extends OnPermissionDescription> cls = sPermissionDescriptionClass;
        if (cls != null) {
            try {
                return cls.newInstance();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return new DefaultPermissionDescription();
    }

    private XXPermissions(Context context) {
        this.mContext = context;
    }

    private XXPermissions(Fragment fragment) {
        this.mFragment = fragment;
        this.mContext = fragment.getActivity();
    }

    private XXPermissions(androidx.fragment.app.Fragment fragment) {
        this.mXFragment = fragment;
        this.mContext = fragment.getActivity();
    }

    public XXPermissions permission(IPermission iPermission) {
        this.mRequestList.remove(iPermission);
        this.mRequestList.add(iPermission);
        return this;
    }

    public XXPermissions permissions(List<IPermission> list) {
        if (list.isEmpty()) {
            return this;
        }
        for (int i = 0; i < list.size(); i++) {
            permission(list.get(i));
        }
        return this;
    }

    public XXPermissions permissions(IPermission[] iPermissionArr) {
        return permissions(PermissionUtils.asArrayList(iPermissionArr));
    }

    public XXPermissions interceptor(OnPermissionInterceptor onPermissionInterceptor) {
        this.mPermissionInterceptor = onPermissionInterceptor;
        return this;
    }

    public XXPermissions description(OnPermissionDescription onPermissionDescription) {
        this.mPermissionDescription = onPermissionDescription;
        return this;
    }

    public XXPermissions unchecked() {
        this.mCheckMode = false;
        return this;
    }

    public void request(OnPermissionCallback onPermissionCallback) {
        PermissionFragmentFactory<?, ?> generatePermissionFragmentFactory;
        if (this.mContext == null) {
            return;
        }
        if (this.mPermissionInterceptor == null) {
            this.mPermissionInterceptor = getPermissionInterceptor();
        }
        if (this.mPermissionDescription == null) {
            this.mPermissionDescription = getPermissionDescription();
        }
        Context context = this.mContext;
        Fragment fragment = this.mFragment;
        androidx.fragment.app.Fragment fragment2 = this.mXFragment;
        OnPermissionInterceptor onPermissionInterceptor = this.mPermissionInterceptor;
        OnPermissionDescription onPermissionDescription = this.mPermissionDescription;
        ArrayList arrayList = new ArrayList(this.mRequestList);
        Activity findActivity = PermissionUtils.findActivity(context);
        if (isCheckMode(context)) {
            PermissionChecker.checkActivityStatus(findActivity);
            if (fragment != null) {
                PermissionChecker.checkAndroidFragmentStatus(fragment);
            } else if (fragment2 != null) {
                PermissionChecker.checkAndroidXFragmentStatus(fragment2);
            }
            PermissionChecker.checkPermissionList(findActivity, arrayList, AndroidManifestParser.getAndroidManifestInfo(context));
        }
        if (PermissionUtils.isActivityUnavailable(findActivity)) {
            return;
        }
        PermissionApi.addOldPermissionsByNewPermissions(findActivity, arrayList);
        if (PermissionApi.isGrantedPermissions(context, arrayList)) {
            onPermissionInterceptor.onRequestPermissionEnd(findActivity, true, arrayList, arrayList, new ArrayList(), onPermissionCallback);
            return;
        }
        if (fragment2 != null) {
            if (PermissionUtils.isFragmentUnavailable(fragment2)) {
                return;
            } else {
                generatePermissionFragmentFactory = generatePermissionFragmentFactory(findActivity, fragment2);
            }
        } else if (fragment != null) {
            if (PermissionUtils.isFragmentUnavailable(fragment)) {
                return;
            } else {
                generatePermissionFragmentFactory = generatePermissionFragmentFactory(findActivity, fragment);
            }
        } else {
            generatePermissionFragmentFactory = generatePermissionFragmentFactory(findActivity);
        }
        onPermissionInterceptor.onRequestPermissionStart(findActivity, arrayList, generatePermissionFragmentFactory, onPermissionDescription, onPermissionCallback);
    }

    private boolean isCheckMode(Context context) {
        if (this.mCheckMode == null) {
            if (sCheckMode == null) {
                sCheckMode = Boolean.valueOf(PermissionUtils.isDebugMode(context));
            }
            this.mCheckMode = sCheckMode;
        }
        return this.mCheckMode.booleanValue();
    }

    public static boolean isGrantedPermission(Context context, IPermission iPermission) {
        return iPermission.isGrantedPermission(context);
    }

    public static boolean isGrantedPermissions(Context context, IPermission[] iPermissionArr) {
        return isGrantedPermissions(context, PermissionUtils.asArrayList(iPermissionArr));
    }

    public static boolean isGrantedPermissions(Context context, List<IPermission> list) {
        return PermissionApi.isGrantedPermissions(context, list);
    }

    public static List<IPermission> getGrantedPermissions(Context context, IPermission[] iPermissionArr) {
        return getGrantedPermissions(context, PermissionUtils.asArrayList(iPermissionArr));
    }

    public static List<IPermission> getGrantedPermissions(Context context, List<IPermission> list) {
        return PermissionApi.getGrantedPermissions(context, list);
    }

    public static List<IPermission> getDeniedPermissions(Context context, IPermission[] iPermissionArr) {
        return getDeniedPermissions(context, PermissionUtils.asArrayList(iPermissionArr));
    }

    public static List<IPermission> getDeniedPermissions(Context context, List<IPermission> list) {
        return PermissionApi.getDeniedPermissions(context, list);
    }

    public static boolean equalsPermission(IPermission iPermission, IPermission iPermission2) {
        return PermissionUtils.equalsPermission(iPermission, iPermission2);
    }

    public static boolean equalsPermission(IPermission iPermission, String str) {
        return PermissionUtils.equalsPermission(iPermission, str);
    }

    public static boolean equalsPermission(String str, String str2) {
        return PermissionUtils.equalsPermission(str, str2);
    }

    public static boolean containsPermission(List<IPermission> list, IPermission iPermission) {
        return PermissionUtils.containsPermission(list, iPermission);
    }

    public static boolean containsPermission(List<IPermission> list, String str) {
        return PermissionUtils.containsPermission(list, str);
    }

    public static boolean isHealthPermission(IPermission iPermission) {
        return PermissionApi.isHealthPermission(iPermission);
    }

    public static boolean isDoNotAskAgainPermission(Activity activity, IPermission iPermission) {
        return iPermission.isDoNotAskAgainPermission(activity);
    }

    public static boolean isDoNotAskAgainPermissions(Activity activity, IPermission[] iPermissionArr) {
        return isDoNotAskAgainPermissions(activity, PermissionUtils.asArrayList(iPermissionArr));
    }

    public static boolean isDoNotAskAgainPermissions(Activity activity, List<IPermission> list) {
        return PermissionApi.isDoNotAskAgainPermissions(activity, list);
    }

    public static void startPermissionActivity(Context context) {
        startPermissionActivity(context, new ArrayList(0));
    }

    public static void startPermissionActivity(Context context, IPermission... iPermissionArr) {
        startPermissionActivity(context, PermissionUtils.asArrayList(iPermissionArr));
    }

    public static void startPermissionActivity(Context context, List<IPermission> list) {
        Activity findActivity = PermissionUtils.findActivity(context);
        if (findActivity != null) {
            startPermissionActivity(findActivity, list);
        } else {
            StartActivityAgent.startActivity(context, PermissionApi.getBestPermissionSettingIntent(context, list, true));
        }
    }

    public static void startPermissionActivity(Activity activity) {
        startPermissionActivity(activity, (List<IPermission>) new ArrayList(0));
    }

    public static void startPermissionActivity(Activity activity, IPermission... iPermissionArr) {
        startPermissionActivity(activity, (List<IPermission>) PermissionUtils.asArrayList(iPermissionArr));
    }

    public static void startPermissionActivity(Activity activity, List<IPermission> list) {
        startPermissionActivity(activity, list, 1025);
    }

    public static void startPermissionActivity(Activity activity, List<IPermission> list, int i) {
        StartActivityAgent.startActivityForResult(activity, PermissionApi.getBestPermissionSettingIntent(activity, list, true), i);
    }

    public static void startPermissionActivity(Activity activity, IPermission iPermission, OnPermissionCallback onPermissionCallback) {
        startPermissionActivity(activity, PermissionUtils.asArrayList(iPermission), onPermissionCallback);
    }

    public static void startPermissionActivity(final Activity activity, final List<IPermission> list, final OnPermissionCallback onPermissionCallback) {
        if (PermissionUtils.isActivityUnavailable(activity)) {
            return;
        }
        if (list.isEmpty()) {
            StartActivityAgent.startActivity(activity, PermissionSettingPage.getCommonPermissionSettingIntent(activity));
        } else {
            generatePermissionFragmentFactory(activity).createAndCommitFragment(list, PermissionChannel.START_ACTIVITY, new OnPermissionFragmentCallback() { // from class: com.hjq.permissions.XXPermissions$$ExternalSyntheticLambda2
                @Override // com.hjq.permissions.core.OnPermissionFragmentCallback
                public /* synthetic */ void onRequestPermissionAnomaly() {
                    OnPermissionFragmentCallback.CC.$default$onRequestPermissionAnomaly(this);
                }

                @Override // com.hjq.permissions.core.OnPermissionFragmentCallback
                public final void onRequestPermissionFinish() {
                    XXPermissions.lambda$startPermissionActivity$0(activity, list, onPermissionCallback);
                }

                @Override // com.hjq.permissions.core.OnPermissionFragmentCallback
                public /* synthetic */ void onRequestPermissionNow() {
                    OnPermissionFragmentCallback.CC.$default$onRequestPermissionNow(this);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$startPermissionActivity$0(Activity activity, List list, OnPermissionCallback onPermissionCallback) {
        if (PermissionUtils.isActivityUnavailable(activity)) {
            return;
        }
        dispatchPermissionPageCallback(activity, list, onPermissionCallback);
    }

    public static void startPermissionActivity(Fragment fragment) {
        startPermissionActivity(fragment, new ArrayList(0));
    }

    public static void startPermissionActivity(Fragment fragment, IPermission... iPermissionArr) {
        startPermissionActivity(fragment, PermissionUtils.asArrayList(iPermissionArr));
    }

    public static void startPermissionActivity(Fragment fragment, List<IPermission> list) {
        startPermissionActivity(fragment, list, 1025);
    }

    public static void startPermissionActivity(Fragment fragment, List<IPermission> list, int i) {
        if (PermissionUtils.isFragmentUnavailable(fragment)) {
            return;
        }
        Activity activity = fragment.getActivity();
        if (PermissionUtils.isActivityUnavailable(activity) || PermissionUtils.isFragmentUnavailable(fragment)) {
            return;
        }
        if (list.isEmpty()) {
            StartActivityAgent.startActivity(fragment, PermissionSettingPage.getCommonPermissionSettingIntent(activity));
        } else {
            StartActivityAgent.startActivityForResult(fragment, PermissionApi.getBestPermissionSettingIntent(activity, list, true), i);
        }
    }

    public static void startPermissionActivity(Fragment fragment, IPermission iPermission, OnPermissionCallback onPermissionCallback) {
        startPermissionActivity(fragment, PermissionUtils.asArrayList(iPermission), onPermissionCallback);
    }

    public static void startPermissionActivity(final Fragment fragment, final List<IPermission> list, final OnPermissionCallback onPermissionCallback) {
        if (PermissionUtils.isFragmentUnavailable(fragment)) {
            return;
        }
        final Activity activity = fragment.getActivity();
        if (PermissionUtils.isActivityUnavailable(activity) || PermissionUtils.isFragmentUnavailable(fragment)) {
            return;
        }
        if (list.isEmpty()) {
            StartActivityAgent.startActivity(fragment, PermissionSettingPage.getCommonPermissionSettingIntent(activity));
        } else {
            generatePermissionFragmentFactory(activity, fragment).createAndCommitFragment(list, PermissionChannel.START_ACTIVITY, new OnPermissionFragmentCallback() { // from class: com.hjq.permissions.XXPermissions$$ExternalSyntheticLambda0
                @Override // com.hjq.permissions.core.OnPermissionFragmentCallback
                public /* synthetic */ void onRequestPermissionAnomaly() {
                    OnPermissionFragmentCallback.CC.$default$onRequestPermissionAnomaly(this);
                }

                @Override // com.hjq.permissions.core.OnPermissionFragmentCallback
                public final void onRequestPermissionFinish() {
                    XXPermissions.lambda$startPermissionActivity$1(activity, fragment, list, onPermissionCallback);
                }

                @Override // com.hjq.permissions.core.OnPermissionFragmentCallback
                public /* synthetic */ void onRequestPermissionNow() {
                    OnPermissionFragmentCallback.CC.$default$onRequestPermissionNow(this);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$startPermissionActivity$1(Activity activity, Fragment fragment, List list, OnPermissionCallback onPermissionCallback) {
        if (PermissionUtils.isActivityUnavailable(activity) || PermissionUtils.isFragmentUnavailable(fragment)) {
            return;
        }
        dispatchPermissionPageCallback(activity, list, onPermissionCallback);
    }

    public static void startPermissionActivity(androidx.fragment.app.Fragment fragment) {
        startPermissionActivity(fragment, new ArrayList());
    }

    public static void startPermissionActivity(androidx.fragment.app.Fragment fragment, IPermission... iPermissionArr) {
        startPermissionActivity(fragment, PermissionUtils.asArrayList(iPermissionArr));
    }

    public static void startPermissionActivity(androidx.fragment.app.Fragment fragment, List<IPermission> list) {
        startPermissionActivity(fragment, list, 1025);
    }

    public static void startPermissionActivity(androidx.fragment.app.Fragment fragment, List<IPermission> list, int i) {
        if (PermissionUtils.isFragmentUnavailable(fragment)) {
            return;
        }
        FragmentActivity activity = fragment.getActivity();
        if (PermissionUtils.isActivityUnavailable(activity) || PermissionUtils.isFragmentUnavailable(fragment)) {
            return;
        }
        if (list.isEmpty()) {
            StartActivityAgent.startActivity(fragment, PermissionSettingPage.getCommonPermissionSettingIntent(activity));
        } else {
            StartActivityAgent.startActivityForResult(fragment, PermissionApi.getBestPermissionSettingIntent(activity, list, true), i);
        }
    }

    public static void startPermissionActivity(androidx.fragment.app.Fragment fragment, IPermission iPermission, OnPermissionCallback onPermissionCallback) {
        startPermissionActivity(fragment, PermissionUtils.asArrayList(iPermission), onPermissionCallback);
    }

    public static void startPermissionActivity(final androidx.fragment.app.Fragment fragment, final List<IPermission> list, final OnPermissionCallback onPermissionCallback) {
        if (PermissionUtils.isFragmentUnavailable(fragment)) {
            return;
        }
        final FragmentActivity activity = fragment.getActivity();
        if (PermissionUtils.isActivityUnavailable(activity) || PermissionUtils.isFragmentUnavailable(fragment)) {
            return;
        }
        if (list.isEmpty()) {
            StartActivityAgent.startActivity(fragment, PermissionSettingPage.getCommonPermissionSettingIntent(activity));
        } else {
            generatePermissionFragmentFactory(activity, fragment).createAndCommitFragment(list, PermissionChannel.START_ACTIVITY, new OnPermissionFragmentCallback() { // from class: com.hjq.permissions.XXPermissions$$ExternalSyntheticLambda1
                @Override // com.hjq.permissions.core.OnPermissionFragmentCallback
                public /* synthetic */ void onRequestPermissionAnomaly() {
                    OnPermissionFragmentCallback.CC.$default$onRequestPermissionAnomaly(this);
                }

                @Override // com.hjq.permissions.core.OnPermissionFragmentCallback
                public final void onRequestPermissionFinish() {
                    XXPermissions.lambda$startPermissionActivity$2(activity, fragment, list, onPermissionCallback);
                }

                @Override // com.hjq.permissions.core.OnPermissionFragmentCallback
                public /* synthetic */ void onRequestPermissionNow() {
                    OnPermissionFragmentCallback.CC.$default$onRequestPermissionNow(this);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$startPermissionActivity$2(Activity activity, androidx.fragment.app.Fragment fragment, List list, OnPermissionCallback onPermissionCallback) {
        if (PermissionUtils.isActivityUnavailable(activity) || PermissionUtils.isFragmentUnavailable(fragment)) {
            return;
        }
        dispatchPermissionPageCallback(activity, list, onPermissionCallback);
    }

    private static PermissionFragmentFactory<?, ?> generatePermissionFragmentFactory(Activity activity) {
        return generatePermissionFragmentFactory(activity, null, null);
    }

    private static PermissionFragmentFactory<?, ?> generatePermissionFragmentFactory(Activity activity, androidx.fragment.app.Fragment fragment) {
        return generatePermissionFragmentFactory(activity, fragment, null);
    }

    private static PermissionFragmentFactory<?, ?> generatePermissionFragmentFactory(Activity activity, Fragment fragment) {
        return generatePermissionFragmentFactory(activity, null, fragment);
    }

    private static PermissionFragmentFactory<?, ?> generatePermissionFragmentFactory(Activity activity, androidx.fragment.app.Fragment fragment, Fragment fragment2) {
        PermissionFragmentFactory<?, ?> permissionFragmentFactoryByAndroid;
        if (fragment != null) {
            return new PermissionFragmentFactoryByAndroidX(fragment.getActivity(), fragment.getChildFragmentManager());
        }
        if (fragment2 != null) {
            return new PermissionFragmentFactoryByAndroid(fragment2.getActivity(), fragment2.getChildFragmentManager());
        }
        if (activity instanceof FragmentActivity) {
            FragmentActivity fragmentActivity = (FragmentActivity) activity;
            permissionFragmentFactoryByAndroid = new PermissionFragmentFactoryByAndroidX(fragmentActivity, fragmentActivity.getSupportFragmentManager());
        } else {
            permissionFragmentFactoryByAndroid = new PermissionFragmentFactoryByAndroid(activity, activity.getFragmentManager());
        }
        return permissionFragmentFactoryByAndroid;
    }

    private static void dispatchPermissionPageCallback(Context context, List<IPermission> list, OnPermissionCallback onPermissionCallback) {
        if (onPermissionCallback == null) {
            return;
        }
        ArrayList arrayList = new ArrayList(list.size());
        ArrayList arrayList2 = new ArrayList(list.size());
        for (IPermission iPermission : list) {
            if (iPermission.isGrantedPermission(context, false)) {
                arrayList.add(iPermission);
            } else {
                arrayList2.add(iPermission);
            }
        }
        onPermissionCallback.onResult(arrayList, arrayList2);
    }
}
