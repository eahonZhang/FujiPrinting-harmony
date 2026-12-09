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
public abstract class ActivityTopBinding extends ViewDataBinding {
    public final ImageView topLeft;
    public final ImageView topLog;
    public final TextView topNext;
    public final TextView topTitle;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityTopBinding(Object obj, View view, int i, ImageView imageView, ImageView imageView2, TextView textView, TextView textView2) {
        super(obj, view, i);
        this.topLeft = imageView;
        this.topLog = imageView2;
        this.topNext = textView;
        this.topTitle = textView2;
    }

    public static ActivityTopBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityTopBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityTopBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_top, viewGroup, z, obj);
    }

    public static ActivityTopBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityTopBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityTopBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_top, null, false, obj);
    }

    public static ActivityTopBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityTopBinding bind(View view, Object obj) {
        return (ActivityTopBinding) bind(obj, view, R.layout.activity_top);
    }
}
