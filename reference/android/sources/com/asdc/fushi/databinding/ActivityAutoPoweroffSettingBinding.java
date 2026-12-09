package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;
import com.asdc.fushi.widget.switchbutton.SwitchButton;

/* loaded from: classes.dex */
public abstract class ActivityAutoPoweroffSettingBinding extends ViewDataBinding {
    public final TextView autoPowerOff;
    public final LinearLayout autoPowerOffConfimLayout;
    public final Button autoPowerOffConfirm;
    public final RelativeLayout autoPowerOffLayout;
    public final SwitchButton autoPowerOffSwitch;
    public final LinearLayout autoPowerOffTime;
    public final TextView disconnectText;
    public final RelativeLayout layoutSixtyMinute;
    public final RelativeLayout layoutTwentyMinute;
    public final ActivityTopBinding mobileDeviceTop;
    public final TextView sixtyMinute;
    public final SwitchButton sixtyMinuteSwitch;
    public final TextView twentyMinute;
    public final SwitchButton twentyMinuteSwitch;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityAutoPoweroffSettingBinding(Object obj, View view, int i, TextView textView, LinearLayout linearLayout, Button button, RelativeLayout relativeLayout, SwitchButton switchButton, LinearLayout linearLayout2, TextView textView2, RelativeLayout relativeLayout2, RelativeLayout relativeLayout3, ActivityTopBinding activityTopBinding, TextView textView3, SwitchButton switchButton2, TextView textView4, SwitchButton switchButton3) {
        super(obj, view, i);
        this.autoPowerOff = textView;
        this.autoPowerOffConfimLayout = linearLayout;
        this.autoPowerOffConfirm = button;
        this.autoPowerOffLayout = relativeLayout;
        this.autoPowerOffSwitch = switchButton;
        this.autoPowerOffTime = linearLayout2;
        this.disconnectText = textView2;
        this.layoutSixtyMinute = relativeLayout2;
        this.layoutTwentyMinute = relativeLayout3;
        this.mobileDeviceTop = activityTopBinding;
        this.sixtyMinute = textView3;
        this.sixtyMinuteSwitch = switchButton2;
        this.twentyMinute = textView4;
        this.twentyMinuteSwitch = switchButton3;
    }

    public static ActivityAutoPoweroffSettingBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityAutoPoweroffSettingBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityAutoPoweroffSettingBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_auto_poweroff_setting, viewGroup, z, obj);
    }

    public static ActivityAutoPoweroffSettingBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityAutoPoweroffSettingBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityAutoPoweroffSettingBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_auto_poweroff_setting, null, false, obj);
    }

    public static ActivityAutoPoweroffSettingBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityAutoPoweroffSettingBinding bind(View view, Object obj) {
        return (ActivityAutoPoweroffSettingBinding) bind(obj, view, R.layout.activity_auto_poweroff_setting);
    }
}
