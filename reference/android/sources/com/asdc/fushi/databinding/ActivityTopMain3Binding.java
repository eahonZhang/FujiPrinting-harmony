package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public abstract class ActivityTopMain3Binding extends ViewDataBinding {
    public final RelativeLayout topBackLayout;
    public final TextView topBackText;
    public final ImageView topLog;
    public final ImageView topSetting;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityTopMain3Binding(Object obj, View view, int i, RelativeLayout relativeLayout, TextView textView, ImageView imageView, ImageView imageView2) {
        super(obj, view, i);
        this.topBackLayout = relativeLayout;
        this.topBackText = textView;
        this.topLog = imageView;
        this.topSetting = imageView2;
    }

    public static ActivityTopMain3Binding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityTopMain3Binding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityTopMain3Binding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_top_main3, viewGroup, z, obj);
    }

    public static ActivityTopMain3Binding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityTopMain3Binding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityTopMain3Binding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_top_main3, null, false, obj);
    }

    public static ActivityTopMain3Binding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityTopMain3Binding bind(View view, Object obj) {
        return (ActivityTopMain3Binding) bind(obj, view, R.layout.activity_top_main3);
    }
}
