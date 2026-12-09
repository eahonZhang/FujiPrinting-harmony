package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;
import com.asdc.fushi.widget.switchbutton.SwitchButton;

/* loaded from: classes.dex */
public abstract class ActivitySaveNumberPicturesBinding extends ViewDataBinding {
    public final TextView alreadyPrinted;
    public final LinearLayout isGone;
    public final SwitchButton isSavePictureNumButton;
    public final TextView leftoverPrinted;
    public final TextView leftoverPrintedRemind;
    public final TextView printerNumber;
    public final Button returnToZero;
    public final ActivityTopBinding saveNumberTopLayout;
    public final TextView textHint;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivitySaveNumberPicturesBinding(Object obj, View view, int i, TextView textView, LinearLayout linearLayout, SwitchButton switchButton, TextView textView2, TextView textView3, TextView textView4, Button button, ActivityTopBinding activityTopBinding, TextView textView5) {
        super(obj, view, i);
        this.alreadyPrinted = textView;
        this.isGone = linearLayout;
        this.isSavePictureNumButton = switchButton;
        this.leftoverPrinted = textView2;
        this.leftoverPrintedRemind = textView3;
        this.printerNumber = textView4;
        this.returnToZero = button;
        this.saveNumberTopLayout = activityTopBinding;
        this.textHint = textView5;
    }

    public static ActivitySaveNumberPicturesBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivitySaveNumberPicturesBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivitySaveNumberPicturesBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_save_number_pictures, viewGroup, z, obj);
    }

    public static ActivitySaveNumberPicturesBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivitySaveNumberPicturesBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivitySaveNumberPicturesBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_save_number_pictures, null, false, obj);
    }

    public static ActivitySaveNumberPicturesBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivitySaveNumberPicturesBinding bind(View view, Object obj) {
        return (ActivitySaveNumberPicturesBinding) bind(obj, view, R.layout.activity_save_number_pictures);
    }
}
