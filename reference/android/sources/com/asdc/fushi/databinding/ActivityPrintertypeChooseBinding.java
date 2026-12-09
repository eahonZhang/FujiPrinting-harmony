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
import androidx.viewpager2.widget.ViewPager2;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public abstract class ActivityPrintertypeChooseBinding extends ViewDataBinding {
    public final ImageView imageviewFirstTip;
    public final ImageView imageviewSecondTip;
    public final LinearLayout layoutTips;
    public final ImageView topBack;
    public final RelativeLayout topBackLayout;
    public final TextView topBackText;
    public final ImageView topLog;
    public final TextView tvSelectTip;
    public final TextView tvSelectTip2;
    public final ViewPager2 viewPager;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityPrintertypeChooseBinding(Object obj, View view, int i, ImageView imageView, ImageView imageView2, LinearLayout linearLayout, ImageView imageView3, RelativeLayout relativeLayout, TextView textView, ImageView imageView4, TextView textView2, TextView textView3, ViewPager2 viewPager2) {
        super(obj, view, i);
        this.imageviewFirstTip = imageView;
        this.imageviewSecondTip = imageView2;
        this.layoutTips = linearLayout;
        this.topBack = imageView3;
        this.topBackLayout = relativeLayout;
        this.topBackText = textView;
        this.topLog = imageView4;
        this.tvSelectTip = textView2;
        this.tvSelectTip2 = textView3;
        this.viewPager = viewPager2;
    }

    public static ActivityPrintertypeChooseBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityPrintertypeChooseBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityPrintertypeChooseBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_printertype_choose, viewGroup, z, obj);
    }

    public static ActivityPrintertypeChooseBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityPrintertypeChooseBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityPrintertypeChooseBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_printertype_choose, null, false, obj);
    }

    public static ActivityPrintertypeChooseBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityPrintertypeChooseBinding bind(View view, Object obj) {
        return (ActivityPrintertypeChooseBinding) bind(obj, view, R.layout.activity_printertype_choose);
    }
}
