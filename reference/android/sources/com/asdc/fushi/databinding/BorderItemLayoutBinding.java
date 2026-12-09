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
public final class BorderItemLayoutBinding implements ViewBinding {
    public final ImageView borderItemIcon;
    public final TextView borderItemText;
    private final LinearLayout rootView;

    private BorderItemLayoutBinding(LinearLayout linearLayout, ImageView imageView, TextView textView) {
        this.rootView = linearLayout;
        this.borderItemIcon = imageView;
        this.borderItemText = textView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static BorderItemLayoutBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, null, false);
    }

    public static BorderItemLayoutBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        View inflate = layoutInflater.inflate(R.layout.border_item_layout, viewGroup, false);
        if (z) {
            viewGroup.addView(inflate);
        }
        return bind(inflate);
    }

    public static BorderItemLayoutBinding bind(View view) {
        int i = R.id.border_item_icon;
        ImageView imageView = (ImageView) ViewBindings.findChildViewById(view, R.id.border_item_icon);
        if (imageView != null) {
            i = R.id.border_item_text;
            TextView textView = (TextView) ViewBindings.findChildViewById(view, R.id.border_item_text);
            if (textView != null) {
                return new BorderItemLayoutBinding((LinearLayout) view, imageView, textView);
            }
        }
        throw new NullPointerException("Missing required view with ID: ".concat(view.getResources().getResourceName(i)));
    }
}
