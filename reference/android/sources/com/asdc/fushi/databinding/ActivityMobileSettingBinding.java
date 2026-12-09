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
public abstract class ActivityMobileSettingBinding extends ViewDataBinding {
    public final ImageView jumpImage;
    public final ImageView jumpNfc;
    public final View layoutDivide;
    public final LinearLayout layoutMobileDeviceNfc;
    public final LinearLayout layoutMobileDeviceWifi;
    public final ActivityTopBinding mobileDeviceTop;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityMobileSettingBinding(Object obj, View view, int i, ImageView imageView, ImageView imageView2, View view2, LinearLayout linearLayout, LinearLayout linearLayout2, ActivityTopBinding activityTopBinding) {
        super(obj, view, i);
        this.jumpImage = imageView;
        this.jumpNfc = imageView2;
        this.layoutDivide = view2;
        this.layoutMobileDeviceNfc = linearLayout;
        this.layoutMobileDeviceWifi = linearLayout2;
        this.mobileDeviceTop = activityTopBinding;
    }

    public static ActivityMobileSettingBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityMobileSettingBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityMobileSettingBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_mobile_setting, viewGroup, z, obj);
    }

    public static ActivityMobileSettingBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityMobileSettingBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityMobileSettingBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_mobile_setting, null, false, obj);
    }

    public static ActivityMobileSettingBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityMobileSettingBinding bind(View view, Object obj) {
        return (ActivityMobileSettingBinding) bind(obj, view, R.layout.activity_mobile_setting);
    }
}
