package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public abstract class ActivityTopOldBinding extends ViewDataBinding {
    public final ImageView topBack;
    public final RelativeLayout topBackLayout;
    public final TextView topBackText;
    public final TextView topFileList;
    public final LinearLayout topListLayout;
    public final ImageView topLog;
    public final TextView topNext;
    public final TextView topTimeList;
    public final TextView topTitle;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityTopOldBinding(Object obj, View view, int i, ImageView imageView, RelativeLayout relativeLayout, TextView textView, TextView textView2, LinearLayout linearLayout, ImageView imageView2, TextView textView3, TextView textView4, TextView textView5) {
        super(obj, view, i);
        this.topBack = imageView;
        this.topBackLayout = relativeLayout;
        this.topBackText = textView;
        this.topFileList = textView2;
        this.topListLayout = linearLayout;
        this.topLog = imageView2;
        this.topNext = textView3;
        this.topTimeList = textView4;
        this.topTitle = textView5;
    }

    public static ActivityTopOldBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityTopOldBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityTopOldBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_top_old, viewGroup, z, obj);
    }

    public static ActivityTopOldBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityTopOldBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityTopOldBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_top_old, null, false, obj);
    }

    public static ActivityTopOldBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityTopOldBinding bind(View view, Object obj) {
        return (ActivityTopOldBinding) bind(obj, view, R.layout.activity_top_old);
    }
}
