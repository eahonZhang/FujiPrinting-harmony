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
public abstract class DialogPrintertypeChooseView1Binding extends ViewDataBinding {
    public final ImageView imageviewArrowLeft;
    public final ImageView imageviewArrowRight;
    public final ImageView iv2pro;
    public final LinearLayout layoutSecondPrinter;
    public final RelativeLayout layoutSecondProPrinter;
    public final LinearLayout layoutTips2;
    public final TextView tv2pro;

    /* JADX INFO: Access modifiers changed from: protected */
    public DialogPrintertypeChooseView1Binding(Object obj, View view, int i, ImageView imageView, ImageView imageView2, ImageView imageView3, LinearLayout linearLayout, RelativeLayout relativeLayout, LinearLayout linearLayout2, TextView textView) {
        super(obj, view, i);
        this.imageviewArrowLeft = imageView;
        this.imageviewArrowRight = imageView2;
        this.iv2pro = imageView3;
        this.layoutSecondPrinter = linearLayout;
        this.layoutSecondProPrinter = relativeLayout;
        this.layoutTips2 = linearLayout2;
        this.tv2pro = textView;
    }

    public static DialogPrintertypeChooseView1Binding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static DialogPrintertypeChooseView1Binding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (DialogPrintertypeChooseView1Binding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.dialog_printertype_choose_view1, viewGroup, z, obj);
    }

    public static DialogPrintertypeChooseView1Binding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static DialogPrintertypeChooseView1Binding inflate(LayoutInflater layoutInflater, Object obj) {
        return (DialogPrintertypeChooseView1Binding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.dialog_printertype_choose_view1, null, false, obj);
    }

    public static DialogPrintertypeChooseView1Binding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static DialogPrintertypeChooseView1Binding bind(View view, Object obj) {
        return (DialogPrintertypeChooseView1Binding) bind(obj, view, R.layout.dialog_printertype_choose_view1);
    }
}
