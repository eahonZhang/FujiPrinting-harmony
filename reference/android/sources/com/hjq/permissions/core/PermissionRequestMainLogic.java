package com.hjq.permissions.core;

import android.app.Activity;
import android.text.TextUtils;
import com.hjq.permissions.OnPermissionCallback;
import com.hjq.permissions.OnPermissionDescription;
import com.hjq.permissions.OnPermissionInterceptor;
import com.hjq.permissions.core.PermissionRequestMainLogic;
import com.hjq.permissions.fragment.factory.PermissionFragmentFactory;
import com.hjq.permissions.manager.ActivityOrientationManager;
import com.hjq.permissions.permission.PermissionChannel;
import com.hjq.permissions.permission.base.IPermission;
import com.hjq.permissions.tools.PermissionApi;
import com.hjq.permissions.tools.PermissionTaskHandler;
import com.hjq.permissions.tools.PermissionUtils;
import com.hjq.permissions.tools.PermissionVersion;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes.dex */
public final class PermissionRequestMainLogic {
    private final Activity mActivity;
    private final OnPermissionCallback mCallBack;
    private final PermissionFragmentFactory<?, ?> mFragmentFactory;
    private final OnPermissionDescription mPermissionDescription;
    private final OnPermissionInterceptor mPermissionInterceptor;
    private final List<IPermission> mRequestList;

    public PermissionRequestMainLogic(Activity activity, List<IPermission> list, PermissionFragmentFactory<?, ?> permissionFragmentFactory, OnPermissionInterceptor onPermissionInterceptor, OnPermissionDescription onPermissionDescription, OnPermissionCallback onPermissionCallback) {
        this.mActivity = activity;
        this.mRequestList = list;
        this.mFragmentFactory = permissionFragmentFactory;
        this.mPermissionInterceptor = onPermissionInterceptor;
        this.mPermissionDescription = onPermissionDescription;
        this.mCallBack = onPermissionCallback;
    }

    public void request() {
        if (this.mRequestList.isEmpty()) {
            return;
        }
        List<List<IPermission>> unauthorizedList = getUnauthorizedList(this.mActivity, this.mRequestList);
        if (unauthorizedList.isEmpty()) {
            handlePermissionRequestResult();
            return;
        }
        Iterator<List<IPermission>> it = unauthorizedList.iterator();
        List<IPermission> list = null;
        while (it.hasNext() && (list == null || list.isEmpty())) {
            list = it.next();
        }
        if (list == null || list.isEmpty()) {
            handlePermissionRequestResult();
            return;
        }
        Activity activity = this.mActivity;
        PermissionFragmentFactory<?, ?> permissionFragmentFactory = this.mFragmentFactory;
        OnPermissionDescription onPermissionDescription = this.mPermissionDescription;
        ActivityOrientationManager.lockActivityOrientation(activity);
        requestPermissionsByFragment(activity, list, permissionFragmentFactory, onPermissionDescription, new AnonymousClass1(it, activity, permissionFragmentFactory, onPermissionDescription));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: com.hjq.permissions.core.PermissionRequestMainLogic$1, reason: invalid class name */
    /* loaded from: classes.dex */
    public class AnonymousClass1 implements Runnable {
        final /* synthetic */ Activity val$activity;
        final /* synthetic */ PermissionFragmentFactory val$fragmentFactory;
        final /* synthetic */ Iterator val$iterator;
        final /* synthetic */ OnPermissionDescription val$permissionDescription;

        AnonymousClass1(Iterator it, Activity activity, PermissionFragmentFactory permissionFragmentFactory, OnPermissionDescription onPermissionDescription) {
            this.val$iterator = it;
            this.val$activity = activity;
            this.val$fragmentFactory = permissionFragmentFactory;
            this.val$permissionDescription = onPermissionDescription;
        }

        @Override // java.lang.Runnable
        public void run() {
            List list;
            loop0: do {
                list = null;
                while (true) {
                    if (!this.val$iterator.hasNext()) {
                        break loop0;
                    }
                    list = (List) this.val$iterator.next();
                    if (list != null && !list.isEmpty()) {
                        break;
                    }
                }
            } while (PermissionApi.isGrantedPermissions(this.val$activity, list));
            final List list2 = list;
            if (list2 == null || list2.isEmpty()) {
                PermissionRequestMainLogic.this.postDelayedHandlerRequestPermissionsResult();
                return;
            }
            boolean z = false;
            IPermission iPermission = (IPermission) list2.get(0);
            if (iPermission.isBackgroundPermission(this.val$activity)) {
                List<IPermission> foregroundPermissions = iPermission.getForegroundPermissions(this.val$activity);
                boolean z2 = true;
                if (foregroundPermissions != null && !foregroundPermissions.isEmpty()) {
                    Iterator<IPermission> it = foregroundPermissions.iterator();
                    while (it.hasNext()) {
                        if (it.next().isGrantedPermission(this.val$activity)) {
                            z = true;
                        }
                    }
                    z2 = z;
                }
                if (!z2) {
                    run();
                    return;
                }
            }
            int maxIntervalTimeByPermissions = PermissionApi.getMaxIntervalTimeByPermissions(this.val$activity, list2);
            if (maxIntervalTimeByPermissions == 0) {
                PermissionRequestMainLogic.requestPermissionsByFragment(this.val$activity, list2, this.val$fragmentFactory, this.val$permissionDescription, this);
                return;
            }
            final Activity activity = this.val$activity;
            final PermissionFragmentFactory permissionFragmentFactory = this.val$fragmentFactory;
            final OnPermissionDescription onPermissionDescription = this.val$permissionDescription;
            PermissionTaskHandler.sendTask(new Runnable() { // from class: com.hjq.permissions.core.PermissionRequestMainLogic$1$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    PermissionRequestMainLogic.AnonymousClass1.this.m18x8370fc43(activity, list2, permissionFragmentFactory, onPermissionDescription);
                }
            }, maxIntervalTimeByPermissions);
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$run$0$com-hjq-permissions-core-PermissionRequestMainLogic$1, reason: not valid java name */
        public /* synthetic */ void m18x8370fc43(Activity activity, List list, PermissionFragmentFactory permissionFragmentFactory, OnPermissionDescription onPermissionDescription) {
            PermissionRequestMainLogic.requestPermissionsByFragment(activity, list, permissionFragmentFactory, onPermissionDescription, this);
        }
    }

    private static List<List<IPermission>> getUnauthorizedList(Activity activity, List<IPermission> list) {
        ArrayList arrayList = new ArrayList(list.size());
        ArrayList arrayList2 = new ArrayList(list.size());
        for (int i = 0; i < list.size(); i++) {
            IPermission iPermission = list.get(i);
            if (!PermissionUtils.containsPermission(arrayList2, iPermission)) {
                arrayList2.add(iPermission);
                if (iPermission.isSupportRequestPermission(activity) && !iPermission.isGrantedPermission(activity)) {
                    if (iPermission.getPermissionChannel(activity) == PermissionChannel.START_ACTIVITY) {
                        arrayList.add(PermissionUtils.asArrayList(iPermission));
                    } else {
                        String permissionGroup = iPermission.getPermissionGroup(activity);
                        if (TextUtils.isEmpty(permissionGroup)) {
                            arrayList.add(PermissionUtils.asArrayList(iPermission));
                        } else {
                            ArrayList arrayList3 = null;
                            ArrayList arrayList4 = null;
                            for (int i2 = i; i2 < list.size(); i2++) {
                                IPermission iPermission2 = list.get(i2);
                                if (PermissionUtils.equalsString(iPermission2.getPermissionGroup(activity), permissionGroup) && iPermission2.isSupportRequestPermission(activity) && !iPermission2.isGrantedPermission(activity)) {
                                    if (arrayList4 == null) {
                                        arrayList4 = new ArrayList();
                                    }
                                    arrayList4.add(iPermission2);
                                    if (!PermissionUtils.containsPermission(arrayList2, iPermission2)) {
                                        arrayList2.add(iPermission2);
                                    }
                                }
                            }
                            if (arrayList4 != null && !arrayList4.isEmpty() && !PermissionApi.isGrantedPermissions(activity, arrayList4)) {
                                Iterator it = arrayList4.iterator();
                                while (true) {
                                    if (!it.hasNext()) {
                                        break;
                                    }
                                    IPermission iPermission3 = (IPermission) it.next();
                                    if (iPermission3.isBackgroundPermission(activity)) {
                                        it.remove();
                                        arrayList3 = new ArrayList();
                                        arrayList3.add(iPermission3);
                                        break;
                                    }
                                }
                                if (!arrayList4.isEmpty()) {
                                    arrayList.add(arrayList4);
                                }
                                if (arrayList3 != null && !arrayList3.isEmpty()) {
                                    arrayList.add(arrayList3);
                                }
                            }
                        }
                    }
                }
            }
        }
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void requestPermissionsByFragment(final Activity activity, final List<IPermission> list, final PermissionFragmentFactory<?, ?> permissionFragmentFactory, final OnPermissionDescription onPermissionDescription, final Runnable runnable) {
        if (list.isEmpty()) {
            runnable.run();
            return;
        }
        PermissionChannel permissionChannel = PermissionChannel.REQUEST_PERMISSIONS;
        Iterator<IPermission> it = list.iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            } else if (it.next().getPermissionChannel(activity) != PermissionChannel.REQUEST_PERMISSIONS) {
                permissionChannel = PermissionChannel.START_ACTIVITY;
                break;
            }
        }
        final PermissionChannel permissionChannel2 = permissionChannel;
        if (!PermissionVersion.isAndroid6() && permissionChannel2 == PermissionChannel.REQUEST_PERMISSIONS) {
            runnable.run();
        } else {
            onPermissionDescription.askWhetherRequestPermission(activity, list, new Runnable() { // from class: com.hjq.permissions.core.PermissionRequestMainLogic$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    PermissionFragmentFactory.this.createAndCommitFragment(r1, permissionChannel2, new OnPermissionFragmentCallback() { // from class: com.hjq.permissions.core.PermissionRequestMainLogic.2
                        @Override // com.hjq.permissions.core.OnPermissionFragmentCallback
                        public void onRequestPermissionNow() {
                            OnPermissionDescription.this.onRequestPermissionStart(r2, r3);
                        }

                        @Override // com.hjq.permissions.core.OnPermissionFragmentCallback
                        public void onRequestPermissionFinish() {
                            OnPermissionDescription.this.onRequestPermissionEnd(r2, r3);
                            r4.run();
                        }

                        @Override // com.hjq.permissions.core.OnPermissionFragmentCallback
                        public void onRequestPermissionAnomaly() {
                            OnPermissionDescription.this.onRequestPermissionEnd(r2, r3);
                        }
                    });
                }
            }, runnable);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void postDelayedHandlerRequestPermissionsResult() {
        PermissionTaskHandler.sendTask(new Runnable() { // from class: com.hjq.permissions.core.PermissionRequestMainLogic$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                PermissionRequestMainLogic.this.handlePermissionRequestResult();
            }
        }, 100L);
    }

    private void postDelayedUnlockActivityOrientation(final Activity activity) {
        PermissionTaskHandler.sendTask(new Runnable() { // from class: com.hjq.permissions.core.PermissionRequestMainLogic$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                ActivityOrientationManager.unlockActivityOrientation(activity);
            }
        }, 100L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handlePermissionRequestResult() {
        Activity activity = this.mActivity;
        List<IPermission> list = this.mRequestList;
        if (PermissionUtils.isActivityUnavailable(activity)) {
            return;
        }
        ArrayList arrayList = new ArrayList(list.size());
        ArrayList arrayList2 = new ArrayList(list.size());
        for (IPermission iPermission : list) {
            if (iPermission.isGrantedPermission(activity, false)) {
                arrayList.add(iPermission);
            } else {
                arrayList2.add(iPermission);
            }
        }
        this.mPermissionInterceptor.onRequestPermissionEnd(activity, false, list, arrayList, arrayList2, this.mCallBack);
        postDelayedUnlockActivityOrientation(activity);
    }
}
