package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public final class DialogUploadImgBinding implements ViewBinding {
    public final Button btnAblums;
    public final Button btnCam;
    public final Button btnCancel;
    private final LinearLayout rootView;

    private DialogUploadImgBinding(LinearLayout linearLayout, Button button, Button button2, Button button3) {
        this.rootView = linearLayout;
        this.btnAblums = button;
        this.btnCam = button2;
        this.btnCancel = button3;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static DialogUploadImgBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, null, false);
    }

    public static DialogUploadImgBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        View inflate = layoutInflater.inflate(R.layout.dialog_upload_img, viewGroup, false);
        if (z) {
            viewGroup.addView(inflate);
        }
        return bind(inflate);
    }

    public static DialogUploadImgBinding bind(View view) {
        int i = R.id.btn_ablums;
        Button button = (Button) ViewBindings.findChildViewById(view, R.id.btn_ablums);
        if (button != null) {
            i = R.id.btn_cam;
            Button button2 = (Button) ViewBindings.findChildViewById(view, R.id.btn_cam);
            if (button2 != null) {
                i = R.id.btn_cancel;
                Button button3 = (Button) ViewBindings.findChildViewById(view, R.id.btn_cancel);
                if (button3 != null) {
                    return new DialogUploadImgBinding((LinearLayout) view, button, button2, button3);
                }
            }
        }
        throw new NullPointerException("Missing required view with ID: ".concat(view.getResources().getResourceName(i)));
    }
}
