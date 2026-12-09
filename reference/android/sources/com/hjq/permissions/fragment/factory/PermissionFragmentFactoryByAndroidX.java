package com.hjq.permissions.fragment.factory;

import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import com.hjq.permissions.core.OnPermissionFragmentCallback;
import com.hjq.permissions.fragment.impl.androidx.PermissionAndroidXFragment;
import com.hjq.permissions.fragment.impl.androidx.PermissionAndroidXFragmentByRequestPermissions;
import com.hjq.permissions.fragment.impl.androidx.PermissionAndroidXFragmentByStartActivity;
import com.hjq.permissions.manager.PermissionRequestCodeManager;
import com.hjq.permissions.permission.PermissionChannel;
import com.hjq.permissions.permission.base.IPermission;
import java.util.List;

/* loaded from: classes.dex */
public final class PermissionFragmentFactoryByAndroidX extends PermissionFragmentFactory<FragmentActivity, FragmentManager> {
    public PermissionFragmentFactoryByAndroidX(FragmentActivity fragmentActivity, FragmentManager fragmentManager) {
        super(fragmentActivity, fragmentManager);
    }

    @Override // com.hjq.permissions.fragment.factory.PermissionFragmentFactory
    public void createAndCommitFragment(List<IPermission> list, PermissionChannel permissionChannel, OnPermissionFragmentCallback onPermissionFragmentCallback) {
        PermissionAndroidXFragment permissionAndroidXFragmentByStartActivity;
        if (permissionChannel == PermissionChannel.REQUEST_PERMISSIONS) {
            permissionAndroidXFragmentByStartActivity = new PermissionAndroidXFragmentByRequestPermissions();
        } else {
            permissionAndroidXFragmentByStartActivity = new PermissionAndroidXFragmentByStartActivity();
        }
        int i = 65535;
        if (permissionChannel == PermissionChannel.REQUEST_PERMISSIONS) {
            try {
                getActivity().validateRequestPermissionsRequestCode(65535);
            } catch (IllegalArgumentException unused) {
                i = 255;
            } catch (Exception unused2) {
            }
        }
        permissionAndroidXFragmentByStartActivity.setArguments(generatePermissionArguments(list, PermissionRequestCodeManager.generateRandomRequestCode(i)));
        permissionAndroidXFragmentByStartActivity.setRetainInstance(true);
        permissionAndroidXFragmentByStartActivity.setNonSystemRestartMark(true);
        permissionAndroidXFragmentByStartActivity.setPermissionFragmentCallback(onPermissionFragmentCallback);
        permissionAndroidXFragmentByStartActivity.commitFragmentAttach((PermissionAndroidXFragment) getFragmentManager());
    }
}
