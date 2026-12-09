package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import androidx.viewpager2.widget.ViewPager2;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public abstract class DialogPrintertypeChooseBinding extends ViewDataBinding {
    public final ImageView imageviewFirstTip;
    public final ImageView imageviewSecondTip;
    public final LinearLayout layoutTips;
    public final ViewPager2 viewPager;

    /* JADX INFO: Access modifiers changed from: protected */
    public DialogPrintertypeChooseBinding(Object obj, View view, int i, ImageView imageView, ImageView imageView2, LinearLayout linearLayout, ViewPager2 viewPager2) {
        super(obj, view, i);
        this.imageviewFirstTip = imageView;
        this.imageviewSecondTip = imageView2;
        this.layoutTips = linearLayout;
        this.viewPager = viewPager2;
    }

    public static DialogPrintertypeChooseBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static DialogPrintertypeChooseBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (DialogPrintertypeChooseBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.dialog_printertype_choose, viewGroup, z, obj);
    }

    public static DialogPrintertypeChooseBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static DialogPrintertypeChooseBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (DialogPrintertypeChooseBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.dialog_printertype_choose, null, false, obj);
    }

    public static DialogPrintertypeChooseBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static DialogPrintertypeChooseBinding bind(View view, Object obj) {
        return (DialogPrintertypeChooseBinding) bind(obj, view, R.layout.dialog_printertype_choose);
    }
}
