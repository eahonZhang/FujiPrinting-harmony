package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import androidx.recyclerview.widget.RecyclerView;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public abstract class ActivityFilterFragmentLayoutBinding extends ViewDataBinding {
    public final RecyclerView filterRecycle;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityFilterFragmentLayoutBinding(Object obj, View view, int i, RecyclerView recyclerView) {
        super(obj, view, i);
        this.filterRecycle = recyclerView;
    }

    public static ActivityFilterFragmentLayoutBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityFilterFragmentLayoutBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityFilterFragmentLayoutBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_filter_fragment_layout, viewGroup, z, obj);
    }

    public static ActivityFilterFragmentLayoutBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityFilterFragmentLayoutBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityFilterFragmentLayoutBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_filter_fragment_layout, null, false, obj);
    }

    public static ActivityFilterFragmentLayoutBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityFilterFragmentLayoutBinding bind(View view, Object obj) {
        return (ActivityFilterFragmentLayoutBinding) bind(obj, view, R.layout.activity_filter_fragment_layout);
    }
}
