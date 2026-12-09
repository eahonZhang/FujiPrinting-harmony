package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public abstract class ActivityTopMain2Binding extends ViewDataBinding {
    public final ImageView topHelp;
    public final ImageView topLog;
    public final ImageView topSetting;
    public final TextView topTitle;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityTopMain2Binding(Object obj, View view, int i, ImageView imageView, ImageView imageView2, ImageView imageView3, TextView textView) {
        super(obj, view, i);
        this.topHelp = imageView;
        this.topLog = imageView2;
        this.topSetting = imageView3;
        this.topTitle = textView;
    }

    public static ActivityTopMain2Binding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityTopMain2Binding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityTopMain2Binding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_top_main2, viewGroup, z, obj);
    }

    public static ActivityTopMain2Binding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityTopMain2Binding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityTopMain2Binding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_top_main2, null, false, obj);
    }

    public static ActivityTopMain2Binding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityTopMain2Binding bind(View view, Object obj) {
        return (ActivityTopMain2Binding) bind(obj, view, R.layout.activity_top_main2);
    }
}
