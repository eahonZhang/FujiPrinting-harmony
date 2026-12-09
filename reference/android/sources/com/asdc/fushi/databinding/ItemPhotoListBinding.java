package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public final class ItemPhotoListBinding implements ViewBinding {
    public final CheckBox checkboxImage;
    public final ImageView photoImage;
    private final RelativeLayout rootView;

    private ItemPhotoListBinding(RelativeLayout relativeLayout, CheckBox checkBox, ImageView imageView) {
        this.rootView = relativeLayout;
        this.checkboxImage = checkBox;
        this.photoImage = imageView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public RelativeLayout getRoot() {
        return this.rootView;
    }

    public static ItemPhotoListBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, null, false);
    }

    public static ItemPhotoListBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        View inflate = layoutInflater.inflate(R.layout.item_photo_list, viewGroup, false);
        if (z) {
            viewGroup.addView(inflate);
        }
        return bind(inflate);
    }

    public static ItemPhotoListBinding bind(View view) {
        int i = R.id.checkbox_image;
        CheckBox checkBox = (CheckBox) ViewBindings.findChildViewById(view, R.id.checkbox_image);
        if (checkBox != null) {
            i = R.id.photo_image;
            ImageView imageView = (ImageView) ViewBindings.findChildViewById(view, R.id.photo_image);
            if (imageView != null) {
                return new ItemPhotoListBinding((RelativeLayout) view, checkBox, imageView);
            }
        }
        throw new NullPointerException("Missing required view with ID: ".concat(view.getResources().getResourceName(i)));
    }
}
