package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public final class ItemPhotoBinding implements ViewBinding {
    public final ImageView photo;
    public final CheckBox photoCheckboxImage;
    public final ImageView photoPixelSmall;
    public final TextView photoSheets;
    private final RelativeLayout rootView;

    private ItemPhotoBinding(RelativeLayout relativeLayout, ImageView imageView, CheckBox checkBox, ImageView imageView2, TextView textView) {
        this.rootView = relativeLayout;
        this.photo = imageView;
        this.photoCheckboxImage = checkBox;
        this.photoPixelSmall = imageView2;
        this.photoSheets = textView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public RelativeLayout getRoot() {
        return this.rootView;
    }

    public static ItemPhotoBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, null, false);
    }

    public static ItemPhotoBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        View inflate = layoutInflater.inflate(R.layout.item_photo, viewGroup, false);
        if (z) {
            viewGroup.addView(inflate);
        }
        return bind(inflate);
    }

    public static ItemPhotoBinding bind(View view) {
        int i = R.id.photo;
        ImageView imageView = (ImageView) ViewBindings.findChildViewById(view, R.id.photo);
        if (imageView != null) {
            i = R.id.photo_checkbox_image;
            CheckBox checkBox = (CheckBox) ViewBindings.findChildViewById(view, R.id.photo_checkbox_image);
            if (checkBox != null) {
                i = R.id.photo_pixel_small;
                ImageView imageView2 = (ImageView) ViewBindings.findChildViewById(view, R.id.photo_pixel_small);
                if (imageView2 != null) {
                    i = R.id.photo_sheets;
                    TextView textView = (TextView) ViewBindings.findChildViewById(view, R.id.photo_sheets);
                    if (textView != null) {
                        return new ItemPhotoBinding((RelativeLayout) view, imageView, checkBox, imageView2, textView);
                    }
                }
            }
        }
        throw new NullPointerException("Missing required view with ID: ".concat(view.getResources().getResourceName(i)));
    }
}
