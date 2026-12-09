package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.ImageView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public final class RepalceListItemBinding implements ViewBinding {
    public final FrameLayout detailItemLayout;
    public final CheckBox localRepalceImage;
    public final ImageView localRepalceImageView;
    private final FrameLayout rootView;

    private RepalceListItemBinding(FrameLayout frameLayout, FrameLayout frameLayout2, CheckBox checkBox, ImageView imageView) {
        this.rootView = frameLayout;
        this.detailItemLayout = frameLayout2;
        this.localRepalceImage = checkBox;
        this.localRepalceImageView = imageView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public FrameLayout getRoot() {
        return this.rootView;
    }

    public static RepalceListItemBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, null, false);
    }

    public static RepalceListItemBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        View inflate = layoutInflater.inflate(R.layout.repalce_list_item, viewGroup, false);
        if (z) {
            viewGroup.addView(inflate);
        }
        return bind(inflate);
    }

    public static RepalceListItemBinding bind(View view) {
        FrameLayout frameLayout = (FrameLayout) view;
        int i = R.id.local_repalce_image;
        CheckBox checkBox = (CheckBox) ViewBindings.findChildViewById(view, R.id.local_repalce_image);
        if (checkBox != null) {
            i = R.id.local_repalce_imageView;
            ImageView imageView = (ImageView) ViewBindings.findChildViewById(view, R.id.local_repalce_imageView);
            if (imageView != null) {
                return new RepalceListItemBinding(frameLayout, frameLayout, checkBox, imageView);
            }
        }
        throw new NullPointerException("Missing required view with ID: ".concat(view.getResources().getResourceName(i)));
    }
}
