package com.asdc.fushi.utils;

import android.app.Dialog;
import android.content.Context;
import android.util.DisplayMetrics;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public class AppPermissionToast {
    private static AppPermissionToast mAppPermissionToast;
    private static Dialog mDialog;

    public static AppPermissionToast getInstance() {
        if (mAppPermissionToast == null) {
            mAppPermissionToast = new AppPermissionToast();
        }
        return mAppPermissionToast;
    }

    public void showToast(Context context, String str) {
        Dialog dialog = new Dialog(context, R.style.weight_dailog_transparent);
        mDialog = dialog;
        dialog.requestWindowFeature(1);
        mDialog.setContentView(R.layout.app_permission_tips);
        WindowManager windowManager = mDialog.getWindow().getWindowManager();
        DisplayMetrics displayMetrics = new DisplayMetrics();
        windowManager.getDefaultDisplay().getMetrics(displayMetrics);
        LinearLayout linearLayout = (LinearLayout) mDialog.findViewById(R.id.weight_dialog_confirm_layout);
        ViewGroup.LayoutParams layoutParams = linearLayout.getLayoutParams();
        layoutParams.width = (int) (displayMetrics.widthPixels * 0.9d);
        layoutParams.height = displayMetrics.heightPixels / 2;
        linearLayout.setLayoutParams(layoutParams);
        ((TextView) mDialog.findViewById(R.id.weight_dialog_message)).setText(str);
        mDialog.show();
    }

    public void hideToast() {
        Dialog dialog = mDialog;
        if (dialog != null && dialog.isShowing()) {
            try {
                mDialog.dismiss();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        mDialog = null;
    }
}
