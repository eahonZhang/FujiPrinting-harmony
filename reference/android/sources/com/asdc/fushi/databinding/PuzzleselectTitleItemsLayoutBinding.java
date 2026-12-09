package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.asdc.fushi.R;
import com.asdc.fushi.widget.MyGridview;

/* loaded from: classes.dex */
public final class PuzzleselectTitleItemsLayoutBinding implements ViewBinding {
    public final TextView puzzleTitleItemTv;
    public final MyGridview puzzleTitleItemTvList;
    private final LinearLayout rootView;

    private PuzzleselectTitleItemsLayoutBinding(LinearLayout linearLayout, TextView textView, MyGridview myGridview) {
        this.rootView = linearLayout;
        this.puzzleTitleItemTv = textView;
        this.puzzleTitleItemTvList = myGridview;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static PuzzleselectTitleItemsLayoutBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, null, false);
    }

    public static PuzzleselectTitleItemsLayoutBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        View inflate = layoutInflater.inflate(R.layout.puzzleselect_title_items_layout, viewGroup, false);
        if (z) {
            viewGroup.addView(inflate);
        }
        return bind(inflate);
    }

    public static PuzzleselectTitleItemsLayoutBinding bind(View view) {
        int i = R.id.puzzle_title_item_tv;
        TextView textView = (TextView) ViewBindings.findChildViewById(view, R.id.puzzle_title_item_tv);
        if (textView != null) {
            i = R.id.puzzle_title_item_tv_list;
            MyGridview myGridview = (MyGridview) ViewBindings.findChildViewById(view, R.id.puzzle_title_item_tv_list);
            if (myGridview != null) {
                return new PuzzleselectTitleItemsLayoutBinding((LinearLayout) view, textView, myGridview);
            }
        }
        throw new NullPointerException("Missing required view with ID: ".concat(view.getResources().getResourceName(i)));
    }
}
