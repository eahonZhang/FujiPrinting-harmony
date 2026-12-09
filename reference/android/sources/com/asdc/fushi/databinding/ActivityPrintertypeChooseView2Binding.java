package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public abstract class ActivityPrintertypeChooseView2Binding extends ViewDataBinding {
    public final ImageView imageviewArrowLeft;
    public final ImageView imageviewArrowRight;
    public final LinearLayout layoutFirstPrinter;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityPrintertypeChooseView2Binding(Object obj, View view, int i, ImageView imageView, ImageView imageView2, LinearLayout linearLayout) {
        super(obj, view, i);
        this.imageviewArrowLeft = imageView;
        this.imageviewArrowRight = imageView2;
        this.layoutFirstPrinter = linearLayout;
    }

    public static ActivityPrintertypeChooseView2Binding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityPrintertypeChooseView2Binding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityPrintertypeChooseView2Binding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_printertype_choose_view2, viewGroup, z, obj);
    }

    public static ActivityPrintertypeChooseView2Binding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityPrintertypeChooseView2Binding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityPrintertypeChooseView2Binding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_printertype_choose_view2, null, false, obj);
    }

    public static ActivityPrintertypeChooseView2Binding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityPrintertypeChooseView2Binding bind(View view, Object obj) {
        return (ActivityPrintertypeChooseView2Binding) bind(obj, view, R.layout.activity_printertype_choose_view2);
    }
}
