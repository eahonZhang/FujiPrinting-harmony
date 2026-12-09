package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public final class MyprogressdialogBinding implements ViewBinding {
    public final TextView idTvLoadingmsg;
    public final ImageView loadingImageView;
    private final LinearLayout rootView;

    private MyprogressdialogBinding(LinearLayout linearLayout, TextView textView, ImageView imageView) {
        this.rootView = linearLayout;
        this.idTvLoadingmsg = textView;
        this.loadingImageView = imageView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static MyprogressdialogBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, null, false);
    }

    public static MyprogressdialogBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        View inflate = layoutInflater.inflate(R.layout.myprogressdialog, viewGroup, false);
        if (z) {
            viewGroup.addView(inflate);
        }
        return bind(inflate);
    }

    public static MyprogressdialogBinding bind(View view) {
        int i = R.id.id_tv_loadingmsg;
        TextView textView = (TextView) ViewBindings.findChildViewById(view, R.id.id_tv_loadingmsg);
        if (textView != null) {
            i = R.id.loadingImageView;
            ImageView imageView = (ImageView) ViewBindings.findChildViewById(view, R.id.loadingImageView);
            if (imageView != null) {
                return new MyprogressdialogBinding((LinearLayout) view, textView, imageView);
            }
        }
        throw new NullPointerException("Missing required view with ID: ".concat(view.getResources().getResourceName(i)));
    }
}
