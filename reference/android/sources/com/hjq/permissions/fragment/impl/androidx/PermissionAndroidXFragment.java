package com.hjq.permissions.fragment.impl.androidx;

import android.app.Activity;
import android.content.Intent;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import com.hjq.permissions.core.OnPermissionFragmentCallback;
import com.hjq.permissions.fragment.IFragmentMethod;

/* loaded from: classes.dex */
public abstract class PermissionAndroidXFragment extends Fragment implements IFragmentMethod<FragmentActivity, FragmentManager> {
    @Override // com.hjq.permissions.fragment.IFragmentMethodNative
    public /* bridge */ /* synthetic */ Activity getActivity() {
        return super.getActivity();
    }

    @Override // com.hjq.permissions.fragment.IFragmentMethodExtension
    public void setPermissionFragmentCallback(OnPermissionFragmentCallback onPermissionFragmentCallback) {
        getPermissionChannelImpl().setPermissionFragmentCallback(onPermissionFragmentCallback);
    }

    @Override // com.hjq.permissions.fragment.IFragmentMethodExtension
    public void setNonSystemRestartMark(boolean z) {
        getPermissionChannelImpl().setNonSystemRestartMark(z);
    }

    @Override // com.hjq.permissions.fragment.IFragmentMethodExtension
    public void commitFragmentAttach(FragmentManager fragmentManager) {
        if (fragmentManager == null) {
            return;
        }
        fragmentManager.beginTransaction().add(this, toString()).commitAllowingStateLoss();
    }

    @Override // com.hjq.permissions.fragment.IFragmentMethodExtension
    public void commitFragmentDetach() {
        FragmentManager fragmentManager = getFragmentManager();
        if (fragmentManager == null) {
            return;
        }
        fragmentManager.beginTransaction().remove(this).commitAllowingStateLoss();
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        getPermissionChannelImpl().onFragmentResume();
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        getPermissionChannelImpl().onFragmentDestroy();
    }

    @Override // androidx.fragment.app.Fragment
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        getPermissionChannelImpl().onFragmentRequestPermissionsResult(i, strArr, iArr);
    }

    @Override // androidx.fragment.app.Fragment
    public void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        getPermissionChannelImpl().onFragmentActivityResult(i, i2, intent);
    }
}
