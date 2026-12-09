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
public final class PuzzleselectItemsLayoutBinding implements ViewBinding {
    public final ImageView puzzleItemImg;
    public final TextView puzzleItemTv;
    private final LinearLayout rootView;

    private PuzzleselectItemsLayoutBinding(LinearLayout linearLayout, ImageView imageView, TextView textView) {
        this.rootView = linearLayout;
        this.puzzleItemImg = imageView;
        this.puzzleItemTv = textView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static PuzzleselectItemsLayoutBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, null, false);
    }

    public static PuzzleselectItemsLayoutBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        View inflate = layoutInflater.inflate(R.layout.puzzleselect_items_layout, viewGroup, false);
        if (z) {
            viewGroup.addView(inflate);
        }
        return bind(inflate);
    }

    public static PuzzleselectItemsLayoutBinding bind(View view) {
        int i = R.id.puzzle_item_img;
        ImageView imageView = (ImageView) ViewBindings.findChildViewById(view, R.id.puzzle_item_img);
        if (imageView != null) {
            i = R.id.puzzle_item_tv;
            TextView textView = (TextView) ViewBindings.findChildViewById(view, R.id.puzzle_item_tv);
            if (textView != null) {
                return new PuzzleselectItemsLayoutBinding((LinearLayout) view, imageView, textView);
            }
        }
        throw new NullPointerException("Missing required view with ID: ".concat(view.getResources().getResourceName(i)));
    }
}
