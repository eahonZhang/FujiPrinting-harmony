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
public final class ItemFileListBinding implements ViewBinding {
    public final TextView fileTime;
    public final MyGridview photoList;
    private final LinearLayout rootView;

    private ItemFileListBinding(LinearLayout linearLayout, TextView textView, MyGridview myGridview) {
        this.rootView = linearLayout;
        this.fileTime = textView;
        this.photoList = myGridview;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static ItemFileListBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, null, false);
    }

    public static ItemFileListBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        View inflate = layoutInflater.inflate(R.layout.item_file_list, viewGroup, false);
        if (z) {
            viewGroup.addView(inflate);
        }
        return bind(inflate);
    }

    public static ItemFileListBinding bind(View view) {
        int i = R.id.file_time;
        TextView textView = (TextView) ViewBindings.findChildViewById(view, R.id.file_time);
        if (textView != null) {
            i = R.id.photo_list;
            MyGridview myGridview = (MyGridview) ViewBindings.findChildViewById(view, R.id.photo_list);
            if (myGridview != null) {
                return new ItemFileListBinding((LinearLayout) view, textView, myGridview);
            }
        }
        throw new NullPointerException("Missing required view with ID: ".concat(view.getResources().getResourceName(i)));
    }
}
