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
public final class ItemAlbumfolerBinding implements ViewBinding {
    public final ImageView albumItemLayout;
    public final ImageView imageView;
    public final LinearLayout layoutFolder;
    private final LinearLayout rootView;
    public final TextView textview;

    private ItemAlbumfolerBinding(LinearLayout linearLayout, ImageView imageView, ImageView imageView2, LinearLayout linearLayout2, TextView textView) {
        this.rootView = linearLayout;
        this.albumItemLayout = imageView;
        this.imageView = imageView2;
        this.layoutFolder = linearLayout2;
        this.textview = textView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static ItemAlbumfolerBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, null, false);
    }

    public static ItemAlbumfolerBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        View inflate = layoutInflater.inflate(R.layout.item_albumfoler, viewGroup, false);
        if (z) {
            viewGroup.addView(inflate);
        }
        return bind(inflate);
    }

    public static ItemAlbumfolerBinding bind(View view) {
        int i = R.id.album_item_layout;
        ImageView imageView = (ImageView) ViewBindings.findChildViewById(view, R.id.album_item_layout);
        if (imageView != null) {
            i = R.id.imageView;
            ImageView imageView2 = (ImageView) ViewBindings.findChildViewById(view, R.id.imageView);
            if (imageView2 != null) {
                LinearLayout linearLayout = (LinearLayout) view;
                i = R.id.textview;
                TextView textView = (TextView) ViewBindings.findChildViewById(view, R.id.textview);
                if (textView != null) {
                    return new ItemAlbumfolerBinding(linearLayout, imageView, imageView2, linearLayout, textView);
                }
            }
        }
        throw new NullPointerException("Missing required view with ID: ".concat(view.getResources().getResourceName(i)));
    }
}
