package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public final class AdapterDeviceBinding implements ViewBinding {
    public final RelativeLayout adapterRelative;
    public final ImageView imgBlue;
    private final LinearLayout rootView;
    public final TextView txtMac;
    public final TextView txtName;

    private AdapterDeviceBinding(LinearLayout linearLayout, RelativeLayout relativeLayout, ImageView imageView, TextView textView, TextView textView2) {
        this.rootView = linearLayout;
        this.adapterRelative = relativeLayout;
        this.imgBlue = imageView;
        this.txtMac = textView;
        this.txtName = textView2;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static AdapterDeviceBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, null, false);
    }

    public static AdapterDeviceBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        View inflate = layoutInflater.inflate(R.layout.adapter_device, viewGroup, false);
        if (z) {
            viewGroup.addView(inflate);
        }
        return bind(inflate);
    }

    public static AdapterDeviceBinding bind(View view) {
        int i = R.id.adapter_relative;
        RelativeLayout relativeLayout = (RelativeLayout) ViewBindings.findChildViewById(view, R.id.adapter_relative);
        if (relativeLayout != null) {
            i = R.id.img_blue;
            ImageView imageView = (ImageView) ViewBindings.findChildViewById(view, R.id.img_blue);
            if (imageView != null) {
                i = R.id.txt_mac;
                TextView textView = (TextView) ViewBindings.findChildViewById(view, R.id.txt_mac);
                if (textView != null) {
                    i = R.id.txt_name;
                    TextView textView2 = (TextView) ViewBindings.findChildViewById(view, R.id.txt_name);
                    if (textView2 != null) {
                        return new AdapterDeviceBinding((LinearLayout) view, relativeLayout, imageView, textView, textView2);
                    }
                }
            }
        }
        throw new NullPointerException("Missing required view with ID: ".concat(view.getResources().getResourceName(i)));
    }
}
