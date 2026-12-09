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
public final class ItemPrintListBinding implements ViewBinding {
    public final TextView photoSheets;
    public final ImageView printImage;
    private final RelativeLayout rootView;
    public final ImageView uncheck;

    private ItemPrintListBinding(RelativeLayout relativeLayout, TextView textView, ImageView imageView, ImageView imageView2) {
        this.rootView = relativeLayout;
        this.photoSheets = textView;
        this.printImage = imageView;
        this.uncheck = imageView2;
    }

    @Override // androidx.viewbinding.ViewBinding
    public RelativeLayout getRoot() {
        return this.rootView;
    }

    public static ItemPrintListBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, null, false);
    }

    public static ItemPrintListBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        View inflate = layoutInflater.inflate(R.layout.item_print_list, viewGroup, false);
        if (z) {
            viewGroup.addView(inflate);
        }
        return bind(inflate);
    }

    public static ItemPrintListBinding bind(View view) {
        int i = R.id.photo_sheets;
        TextView textView = (TextView) ViewBindings.findChildViewById(view, R.id.photo_sheets);
        if (textView != null) {
            i = R.id.print_image;
            ImageView imageView = (ImageView) ViewBindings.findChildViewById(view, R.id.print_image);
            if (imageView != null) {
                i = R.id.uncheck;
                ImageView imageView2 = (ImageView) ViewBindings.findChildViewById(view, R.id.uncheck);
                if (imageView2 != null) {
                    return new ItemPrintListBinding((RelativeLayout) view, textView, imageView, imageView2);
                }
            }
        }
        throw new NullPointerException("Missing required view with ID: ".concat(view.getResources().getResourceName(i)));
    }
}
