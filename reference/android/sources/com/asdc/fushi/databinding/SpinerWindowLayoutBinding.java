package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ScrollView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.asdc.fushi.R;
import com.asdc.fushi.widget.spinner.MyListView;

/* loaded from: classes.dex */
public final class SpinerWindowLayoutBinding implements ViewBinding {
    public final MyListView listview;
    private final ScrollView rootView;

    private SpinerWindowLayoutBinding(ScrollView scrollView, MyListView myListView) {
        this.rootView = scrollView;
        this.listview = myListView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public ScrollView getRoot() {
        return this.rootView;
    }

    public static SpinerWindowLayoutBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, null, false);
    }

    public static SpinerWindowLayoutBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        View inflate = layoutInflater.inflate(R.layout.spiner_window_layout, viewGroup, false);
        if (z) {
            viewGroup.addView(inflate);
        }
        return bind(inflate);
    }

    public static SpinerWindowLayoutBinding bind(View view) {
        MyListView myListView = (MyListView) ViewBindings.findChildViewById(view, R.id.listview);
        if (myListView != null) {
            return new SpinerWindowLayoutBinding((ScrollView) view, myListView);
        }
        throw new NullPointerException("Missing required view with ID: ".concat(view.getResources().getResourceName(R.id.listview)));
    }
}
