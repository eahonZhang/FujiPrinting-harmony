package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public final class DocumentItemListBinding implements ViewBinding {
    public final ImageView cocumentItemImage;
    private final RelativeLayout rootView;
    public final ImageView uncheck;

    private DocumentItemListBinding(RelativeLayout relativeLayout, ImageView imageView, ImageView imageView2) {
        this.rootView = relativeLayout;
        this.cocumentItemImage = imageView;
        this.uncheck = imageView2;
    }

    @Override // androidx.viewbinding.ViewBinding
    public RelativeLayout getRoot() {
        return this.rootView;
    }

    public static DocumentItemListBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, null, false);
    }

    public static DocumentItemListBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        View inflate = layoutInflater.inflate(R.layout.document_item_list, viewGroup, false);
        if (z) {
            viewGroup.addView(inflate);
        }
        return bind(inflate);
    }

    public static DocumentItemListBinding bind(View view) {
        int i = R.id.cocument_item_image;
        ImageView imageView = (ImageView) ViewBindings.findChildViewById(view, R.id.cocument_item_image);
        if (imageView != null) {
            i = R.id.uncheck;
            ImageView imageView2 = (ImageView) ViewBindings.findChildViewById(view, R.id.uncheck);
            if (imageView2 != null) {
                return new DocumentItemListBinding((RelativeLayout) view, imageView, imageView2);
            }
        }
        throw new NullPointerException("Missing required view with ID: ".concat(view.getResources().getResourceName(i)));
    }
}
