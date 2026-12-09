package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public final class ActivityIndexGalleryItemBinding implements ViewBinding {
    public final ImageView idIndexGalleryItemImage;
    public final TextView idIndexGalleryItemText;
    private final RelativeLayout rootView;

    private ActivityIndexGalleryItemBinding(RelativeLayout relativeLayout, ImageView imageView, TextView textView) {
        this.rootView = relativeLayout;
        this.idIndexGalleryItemImage = imageView;
        this.idIndexGalleryItemText = textView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public RelativeLayout getRoot() {
        return this.rootView;
    }

    public static ActivityIndexGalleryItemBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, null, false);
    }

    public static ActivityIndexGalleryItemBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        View inflate = layoutInflater.inflate(R.layout.activity_index_gallery_item, viewGroup, false);
        if (z) {
            viewGroup.addView(inflate);
        }
        return bind(inflate);
    }

    public static ActivityIndexGalleryItemBinding bind(View view) {
        int i = R.id.id_index_gallery_item_image;
        ImageView imageView = (ImageView) ViewBindings.findChildViewById(view, R.id.id_index_gallery_item_image);
        if (imageView != null) {
            i = R.id.id_index_gallery_item_text;
            TextView textView = (TextView) ViewBindings.findChildViewById(view, R.id.id_index_gallery_item_text);
            if (textView != null) {
                return new ActivityIndexGalleryItemBinding((RelativeLayout) view, imageView, textView);
            }
        }
        throw new NullPointerException("Missing required view with ID: ".concat(view.getResources().getResourceName(i)));
    }
}
