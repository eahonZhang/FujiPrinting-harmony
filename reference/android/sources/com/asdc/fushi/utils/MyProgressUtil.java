package com.asdc.fushi.utils;

import android.app.Activity;
import com.asdc.fushi.widget.MyProgressDialog;

/* loaded from: classes.dex */
public class MyProgressUtil {
    private static MyProgressDialog myProgressDialog;

    public static void showProgress(Activity activity) {
        MyProgressDialog myProgressDialog2 = myProgressDialog;
        if (myProgressDialog2 == null) {
            myProgressDialog = MyProgressDialog.createDialog(activity);
        } else if (myProgressDialog2.isShowing()) {
            return;
        }
        if (activity == null || activity.isDestroyed() || activity.isFinishing()) {
            return;
        }
        myProgressDialog.show();
    }

    public static void showProgress(Activity activity, String str) {
        MyProgressDialog myProgressDialog2 = myProgressDialog;
        if (myProgressDialog2 == null) {
            myProgressDialog = MyProgressDialog.createDialog2(activity);
        } else if (myProgressDialog2.isShowing()) {
            return;
        }
        MyProgressDialog myProgressDialog3 = myProgressDialog;
        if (myProgressDialog3 != null) {
            myProgressDialog3.setMessage(str);
        }
        if (activity == null || activity.isDestroyed() || activity.isFinishing()) {
            return;
        }
        myProgressDialog.show();
    }

    public static void hideProgress() {
        MyProgressDialog myProgressDialog2 = myProgressDialog;
        if (myProgressDialog2 != null && myProgressDialog2.isShowing()) {
            try {
                myProgressDialog.dismiss();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        myProgressDialog = null;
    }

    public static boolean isShowing() {
        MyProgressDialog myProgressDialog2 = myProgressDialog;
        if (myProgressDialog2 != null) {
            return myProgressDialog2.isShowing();
        }
        return false;
    }
}
