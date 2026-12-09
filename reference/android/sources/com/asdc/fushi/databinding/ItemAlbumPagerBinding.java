package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.asdc.fushi.R;
import com.asdc.fushi.widget.MatrixImageView;

/* loaded from: classes.dex */
public final class ItemAlbumPagerBinding implements ViewBinding {
    public final TextView currentProcress;
    public final ImageView frescoImage;
    public final MatrixImageView image;
    public final ProgressBar loadingProcress;
    public final LinearLayout loadingView;
    private final FrameLayout rootView;

    private ItemAlbumPagerBinding(FrameLayout frameLayout, TextView textView, ImageView imageView, MatrixImageView matrixImageView, ProgressBar progressBar, LinearLayout linearLayout) {
        this.rootView = frameLayout;
        this.currentProcress = textView;
        this.frescoImage = imageView;
        this.image = matrixImageView;
        this.loadingProcress = progressBar;
        this.loadingView = linearLayout;
    }

    @Override // androidx.viewbinding.ViewBinding
    public FrameLayout getRoot() {
        return this.rootView;
    }

    public static ItemAlbumPagerBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, null, false);
    }

    public static ItemAlbumPagerBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        View inflate = layoutInflater.inflate(R.layout.item_album_pager, viewGroup, false);
        if (z) {
            viewGroup.addView(inflate);
        }
        return bind(inflate);
    }

    public static ItemAlbumPagerBinding bind(View view) {
        int i = R.id.current_procress;
        TextView textView = (TextView) ViewBindings.findChildViewById(view, R.id.current_procress);
        if (textView != null) {
            i = R.id.fresco_image;
            ImageView imageView = (ImageView) ViewBindings.findChildViewById(view, R.id.fresco_image);
            if (imageView != null) {
                i = R.id.image;
                MatrixImageView matrixImageView = (MatrixImageView) ViewBindings.findChildViewById(view, R.id.image);
                if (matrixImageView != null) {
                    i = R.id.loading_procress;
                    ProgressBar progressBar = (ProgressBar) ViewBindings.findChildViewById(view, R.id.loading_procress);
                    if (progressBar != null) {
                        i = R.id.loading_view;
                        LinearLayout linearLayout = (LinearLayout) ViewBindings.findChildViewById(view, R.id.loading_view);
                        if (linearLayout != null) {
                            return new ItemAlbumPagerBinding((FrameLayout) view, textView, imageView, matrixImageView, progressBar, linearLayout);
                        }
                    }
                }
            }
        }
        throw new NullPointerException("Missing required view with ID: ".concat(view.getResources().getResourceName(i)));
    }
}
