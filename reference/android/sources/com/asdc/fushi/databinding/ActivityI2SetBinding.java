package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;
import com.asdc.fushi.widget.switchbutton.SwitchButton;

/* loaded from: classes.dex */
public abstract class ActivityI2SetBinding extends ViewDataBinding {
    public final LinearLayout addDateLayout;
    public final ActivityTopBinding addDateTop;
    public final SwitchButton meiji;
    public final TextView undeterminedPhotosTopText;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityI2SetBinding(Object obj, View view, int i, LinearLayout linearLayout, ActivityTopBinding activityTopBinding, SwitchButton switchButton, TextView textView) {
        super(obj, view, i);
        this.addDateLayout = linearLayout;
        this.addDateTop = activityTopBinding;
        this.meiji = switchButton;
        this.undeterminedPhotosTopText = textView;
    }

    public static ActivityI2SetBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityI2SetBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityI2SetBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_i2_set, viewGroup, z, obj);
    }

    public static ActivityI2SetBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityI2SetBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityI2SetBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_i2_set, null, false, obj);
    }

    public static ActivityI2SetBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityI2SetBinding bind(View view, Object obj) {
        return (ActivityI2SetBinding) bind(obj, view, R.layout.activity_i2_set);
    }
}
