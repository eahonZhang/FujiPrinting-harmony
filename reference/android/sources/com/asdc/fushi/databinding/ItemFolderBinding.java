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
public final class ItemFolderBinding implements ViewBinding {
    public final ImageView folderImage;
    public final TextView folderName;
    private final LinearLayout rootView;

    private ItemFolderBinding(LinearLayout linearLayout, ImageView imageView, TextView textView) {
        this.rootView = linearLayout;
        this.folderImage = imageView;
        this.folderName = textView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static ItemFolderBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, null, false);
    }

    public static ItemFolderBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        View inflate = layoutInflater.inflate(R.layout.item_folder, viewGroup, false);
        if (z) {
            viewGroup.addView(inflate);
        }
        return bind(inflate);
    }

    public static ItemFolderBinding bind(View view) {
        int i = R.id.folder_image;
        ImageView imageView = (ImageView) ViewBindings.findChildViewById(view, R.id.folder_image);
        if (imageView != null) {
            i = R.id.folder_name;
            TextView textView = (TextView) ViewBindings.findChildViewById(view, R.id.folder_name);
            if (textView != null) {
                return new ItemFolderBinding((LinearLayout) view, imageView, textView);
            }
        }
        throw new NullPointerException("Missing required view with ID: ".concat(view.getResources().getResourceName(i)));
    }
}
