package com.hjq.permissions.start;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import com.hjq.permissions.tools.PermissionUtils;

/* loaded from: classes.dex */
public final class StartActivityDelegateByContext implements IStartActivityDelegate {
    private final Context mContext;

    public StartActivityDelegateByContext(Context context) {
        this.mContext = context;
    }

    @Override // com.hjq.permissions.start.IStartActivityDelegate
    public void startActivity(Intent intent) {
        Activity findActivity = PermissionUtils.findActivity(this.mContext);
        if (findActivity != null) {
            findActivity.startActivity(intent);
        } else {
            intent.addFlags(268435456);
            this.mContext.startActivity(intent);
        }
    }

    @Override // com.hjq.permissions.start.IStartActivityDelegate
    public void startActivityForResult(Intent intent, int i) {
        Activity findActivity = PermissionUtils.findActivity(this.mContext);
        if (findActivity != null) {
            findActivity.startActivityForResult(intent, i);
        } else {
            intent.addFlags(268435456);
            this.mContext.startActivity(intent);
        }
    }
}
