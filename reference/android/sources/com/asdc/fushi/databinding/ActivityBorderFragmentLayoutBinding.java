package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public abstract class ActivityBorderFragmentLayoutBinding extends ViewDataBinding {
    public final ListView borderList;
    public final ListView borderTypeList;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityBorderFragmentLayoutBinding(Object obj, View view, int i, ListView listView, ListView listView2) {
        super(obj, view, i);
        this.borderList = listView;
        this.borderTypeList = listView2;
    }

    public static ActivityBorderFragmentLayoutBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityBorderFragmentLayoutBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityBorderFragmentLayoutBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_border_fragment_layout, viewGroup, z, obj);
    }

    public static ActivityBorderFragmentLayoutBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityBorderFragmentLayoutBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityBorderFragmentLayoutBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_border_fragment_layout, null, false, obj);
    }

    public static ActivityBorderFragmentLayoutBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityBorderFragmentLayoutBinding bind(View view, Object obj) {
        return (ActivityBorderFragmentLayoutBinding) bind(obj, view, R.layout.activity_border_fragment_layout);
    }
}
