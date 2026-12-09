package com.hjq.permissions.core;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.FragmentActivity;
import com.hjq.permissions.fragment.IFragmentCallback;
import com.hjq.permissions.fragment.IFragmentMethod;
import com.hjq.permissions.manager.ActivityOrientationManager;
import com.hjq.permissions.permission.base.IPermission;
import com.hjq.permissions.start.IStartActivityDelegate;
import com.hjq.permissions.tools.PermissionApi;
import com.hjq.permissions.tools.PermissionTaskHandler;
import com.hjq.permissions.tools.PermissionUtils;
import com.hjq.permissions.tools.PermissionVersion;
import java.util.List;

/* loaded from: classes.dex */
public abstract class PermissionChannelImpl implements IFragmentCallback {
    public static final String REQUEST_CODE = "request_code";
    public static final String REQUEST_PERMISSIONS = "request_permissions";
    private boolean mAlreadyRequest;
    private final IFragmentMethod<?, ?> mFragmentMethod;
    private boolean mManualDetach;
    private boolean mNonSystemRestartMark;
    private OnPermissionFragmentCallback mPermissionFragmentCallback;
    private final Object mTaskToken = new Object();

    @Override // com.hjq.permissions.fragment.IFragmentCallback
    public /* synthetic */ void onFragmentActivityResult(int i, int i2, Intent intent) {
        IFragmentCallback.CC.$default$onFragmentActivityResult(this, i, i2, intent);
    }

    @Override // com.hjq.permissions.fragment.IFragmentCallback
    public /* synthetic */ void onFragmentRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        IFragmentCallback.CC.$default$onFragmentRequestPermissionsResult(this, i, strArr, iArr);
    }

    protected abstract void startPermissionRequest(Activity activity, List<IPermission> list, int i);

    /* JADX INFO: Access modifiers changed from: protected */
    public PermissionChannelImpl(IFragmentMethod<?, ?> iFragmentMethod) {
        this.mFragmentMethod = iFragmentMethod;
    }

    public void setNonSystemRestartMark(boolean z) {
        this.mNonSystemRestartMark = z;
    }

    public void setPermissionFragmentCallback(OnPermissionFragmentCallback onPermissionFragmentCallback) {
        this.mPermissionFragmentCallback = onPermissionFragmentCallback;
    }

    private OnPermissionFragmentCallback getPermissionFragmentCallback() {
        return this.mPermissionFragmentCallback;
    }

    /* JADX WARN: Type inference failed for: r0v1, types: [android.app.Activity] */
    private Activity getActivity() {
        return this.mFragmentMethod.getActivity();
    }

    private void commitFragmentDetach() {
        this.mManualDetach = true;
        this.mFragmentMethod.commitFragmentDetach();
    }

    private boolean isFragmentUnavailable() {
        return !this.mFragmentMethod.isAdded() || this.mFragmentMethod.isRemoving();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Type inference failed for: r0v2, types: [android.app.Activity] */
    public void requestPermissions(String[] strArr, int i) {
        try {
            this.mFragmentMethod.requestPermissions(strArr, i);
        } catch (Exception e) {
            e.printStackTrace();
            ?? activity = this.mFragmentMethod.getActivity();
            if ((activity instanceof FragmentActivity) || PermissionUtils.isActivityUnavailable(activity)) {
                return;
            }
            try {
                activity.requestPermissions(strArr, i);
            } catch (Exception e2) {
                e2.printStackTrace();
            }
        }
    }

    protected List<IPermission> getPermissionRequestList() {
        Bundle arguments = this.mFragmentMethod.getArguments();
        if (arguments == null) {
            return null;
        }
        if (PermissionVersion.isAndroid13()) {
            return arguments.getParcelableArrayList(REQUEST_PERMISSIONS, IPermission.class);
        }
        return arguments.getParcelableArrayList(REQUEST_PERMISSIONS);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int getPermissionRequestCode() {
        Bundle arguments = this.mFragmentMethod.getArguments();
        if (arguments == null) {
            return 0;
        }
        return arguments.getInt(REQUEST_CODE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void sendTask(Runnable runnable, long j) {
        PermissionTaskHandler.sendTask(runnable, this.mTaskToken, j);
    }

    protected void cancelTask() {
        PermissionTaskHandler.cancelTask(this.mTaskToken);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public IStartActivityDelegate getStartActivityDelegate() {
        return this.mFragmentMethod;
    }

    @Override // com.hjq.permissions.fragment.IFragmentCallback
    public void onFragmentResume() {
        int permissionRequestCode;
        List<IPermission> permissionRequestList;
        if (!this.mNonSystemRestartMark) {
            this.mFragmentMethod.commitFragmentDetach();
            return;
        }
        if (this.mAlreadyRequest) {
            return;
        }
        this.mAlreadyRequest = true;
        Activity activity = getActivity();
        if (PermissionUtils.isActivityUnavailable(activity) || (permissionRequestCode = getPermissionRequestCode()) <= 0 || (permissionRequestList = getPermissionRequestList()) == null || permissionRequestList.isEmpty()) {
            return;
        }
        startPermissionRequest(activity, permissionRequestList, permissionRequestCode);
        OnPermissionFragmentCallback permissionFragmentCallback = getPermissionFragmentCallback();
        if (permissionFragmentCallback == null) {
            return;
        }
        permissionFragmentCallback.onRequestPermissionNow();
    }

    @Override // com.hjq.permissions.fragment.IFragmentCallback
    public void onFragmentDestroy() {
        cancelTask();
        OnPermissionFragmentCallback permissionFragmentCallback = getPermissionFragmentCallback();
        if (permissionFragmentCallback != null) {
            permissionFragmentCallback.onRequestPermissionAnomaly();
            setPermissionFragmentCallback(null);
        }
        if (this.mManualDetach) {
            return;
        }
        Activity activity = getActivity();
        if (PermissionUtils.isActivityUnavailable(activity)) {
            return;
        }
        ActivityOrientationManager.unlockActivityOrientation(activity);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void notificationPermissionCallback() {
        if (PermissionUtils.isActivityUnavailable(getActivity())) {
            return;
        }
        sendTask(new Runnable() { // from class: com.hjq.permissions.core.PermissionChannelImpl$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                PermissionChannelImpl.this.handlerPermissionCallback();
            }
        }, PermissionApi.getMaxWaitTimeByPermissions(r0, getPermissionRequestList()));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void handlerPermissionCallback() {
        if (isFragmentUnavailable() || PermissionUtils.isActivityUnavailable(getActivity())) {
            return;
        }
        OnPermissionFragmentCallback permissionFragmentCallback = getPermissionFragmentCallback();
        setPermissionFragmentCallback(null);
        if (permissionFragmentCallback != null) {
            permissionFragmentCallback.onRequestPermissionFinish();
        }
        commitFragmentDetach();
    }
}
