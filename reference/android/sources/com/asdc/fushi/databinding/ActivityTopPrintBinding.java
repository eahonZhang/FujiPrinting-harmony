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
public abstract class ActivityTopPrintBinding extends ViewDataBinding {
    public final ImageView topLeft;
    public final ImageView topLog;
    public final ImageView topRight;
    public final TextView topTitle;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityTopPrintBinding(Object obj, View view, int i, ImageView imageView, ImageView imageView2, ImageView imageView3, TextView textView) {
        super(obj, view, i);
        this.topLeft = imageView;
        this.topLog = imageView2;
        this.topRight = imageView3;
        this.topTitle = textView;
    }

    public static ActivityTopPrintBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityTopPrintBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityTopPrintBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_top_print, viewGroup, z, obj);
    }

    public static ActivityTopPrintBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityTopPrintBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityTopPrintBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_top_print, null, false, obj);
    }

    public static ActivityTopPrintBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityTopPrintBinding bind(View view, Object obj) {
        return (ActivityTopPrintBinding) bind(obj, view, R.layout.activity_top_print);
    }
}
