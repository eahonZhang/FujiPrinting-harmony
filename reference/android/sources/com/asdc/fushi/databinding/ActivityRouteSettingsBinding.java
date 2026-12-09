package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;
import com.asdc.fushi.widget.switchbutton.SwitchButton;

/* loaded from: classes.dex */
public abstract class ActivityRouteSettingsBinding extends ViewDataBinding {
    public final LinearLayout inputBoxLayout;
    public final RelativeLayout layoutRouteSetting;
    public final ImageView progressBar;
    public final LinearLayout progressLayout;
    public final SwitchButton routeSetting;
    public final ActivityTopBinding routeTop;
    public final Button save;
    public final EditText wifiPwdEdit;
    public final RelativeLayout wifiSettings;
    public final EditText wifiSsidEdit;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityRouteSettingsBinding(Object obj, View view, int i, LinearLayout linearLayout, RelativeLayout relativeLayout, ImageView imageView, LinearLayout linearLayout2, SwitchButton switchButton, ActivityTopBinding activityTopBinding, Button button, EditText editText, RelativeLayout relativeLayout2, EditText editText2) {
        super(obj, view, i);
        this.inputBoxLayout = linearLayout;
        this.layoutRouteSetting = relativeLayout;
        this.progressBar = imageView;
        this.progressLayout = linearLayout2;
        this.routeSetting = switchButton;
        this.routeTop = activityTopBinding;
        this.save = button;
        this.wifiPwdEdit = editText;
        this.wifiSettings = relativeLayout2;
        this.wifiSsidEdit = editText2;
    }

    public static ActivityRouteSettingsBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityRouteSettingsBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityRouteSettingsBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_route_settings, viewGroup, z, obj);
    }

    public static ActivityRouteSettingsBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityRouteSettingsBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityRouteSettingsBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_route_settings, null, false, obj);
    }

    public static ActivityRouteSettingsBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityRouteSettingsBinding bind(View view, Object obj) {
        return (ActivityRouteSettingsBinding) bind(obj, view, R.layout.activity_route_settings);
    }
}
