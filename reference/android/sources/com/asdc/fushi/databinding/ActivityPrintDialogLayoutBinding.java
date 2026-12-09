package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public final class ActivityPrintDialogLayoutBinding implements ViewBinding {
    public final LinearLayout dialogBut;
    public final Button dialogCancle;
    public final ImageView dialogClose;
    public final Button dialogComfirm;
    public final LinearLayout dialogMsg;
    public final View dialogSplit;
    public final TextView dialogTitle;
    public final View line;
    private final RelativeLayout rootView;

    private ActivityPrintDialogLayoutBinding(RelativeLayout relativeLayout, LinearLayout linearLayout, Button button, ImageView imageView, Button button2, LinearLayout linearLayout2, View view, TextView textView, View view2) {
        this.rootView = relativeLayout;
        this.dialogBut = linearLayout;
        this.dialogCancle = button;
        this.dialogClose = imageView;
        this.dialogComfirm = button2;
        this.dialogMsg = linearLayout2;
        this.dialogSplit = view;
        this.dialogTitle = textView;
        this.line = view2;
    }

    @Override // androidx.viewbinding.ViewBinding
    public RelativeLayout getRoot() {
        return this.rootView;
    }

    public static ActivityPrintDialogLayoutBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, null, false);
    }

    public static ActivityPrintDialogLayoutBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        View inflate = layoutInflater.inflate(R.layout.activity_print_dialog_layout, viewGroup, false);
        if (z) {
            viewGroup.addView(inflate);
        }
        return bind(inflate);
    }

    public static ActivityPrintDialogLayoutBinding bind(View view) {
        int i = R.id.dialog_but;
        LinearLayout linearLayout = (LinearLayout) ViewBindings.findChildViewById(view, R.id.dialog_but);
        if (linearLayout != null) {
            i = R.id.dialog_cancle;
            Button button = (Button) ViewBindings.findChildViewById(view, R.id.dialog_cancle);
            if (button != null) {
                i = R.id.dialog_close;
                ImageView imageView = (ImageView) ViewBindings.findChildViewById(view, R.id.dialog_close);
                if (imageView != null) {
                    i = R.id.dialog_comfirm;
                    Button button2 = (Button) ViewBindings.findChildViewById(view, R.id.dialog_comfirm);
                    if (button2 != null) {
                        i = R.id.dialog_msg;
                        LinearLayout linearLayout2 = (LinearLayout) ViewBindings.findChildViewById(view, R.id.dialog_msg);
                        if (linearLayout2 != null) {
                            i = R.id.dialog_split;
                            View findChildViewById = ViewBindings.findChildViewById(view, R.id.dialog_split);
                            if (findChildViewById != null) {
                                i = R.id.dialog_title;
                                TextView textView = (TextView) ViewBindings.findChildViewById(view, R.id.dialog_title);
                                if (textView != null) {
                                    i = R.id.line;
                                    View findChildViewById2 = ViewBindings.findChildViewById(view, R.id.line);
                                    if (findChildViewById2 != null) {
                                        return new ActivityPrintDialogLayoutBinding((RelativeLayout) view, linearLayout, button, imageView, button2, linearLayout2, findChildViewById, textView, findChildViewById2);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        throw new NullPointerException("Missing required view with ID: ".concat(view.getResources().getResourceName(i)));
    }
}
