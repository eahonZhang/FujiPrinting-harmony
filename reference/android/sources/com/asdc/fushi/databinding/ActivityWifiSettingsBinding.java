package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public abstract class ActivityWifiSettingsBinding extends ViewDataBinding {
    public final Button nfcConfirm;
    public final EditText nfcPsd;
    public final TextView nfcPsdLabel;
    public final TextView nfcPwdTip;
    public final EditText nfcSsidText;
    public final TextView nfcSsidTextLabel;
    public final Button wifiSettingPrinterConfirm;
    public final EditText wifiSettingPrinterPwd;
    public final TextView wifiSettingPrinterPwdLabel;
    public final TextView wifiSettingPrinterPwdTip;
    public final EditText wifiSettingPrinterSsid;
    public final TextView wifiSettingPrinterSsidLabel;
    public final LinearLayout wifiSettingsEdit;
    public final RelativeLayout wifiSettingsEditNfc;
    public final RelativeLayout wifiSettingsEditWifi;
    public final ActivityTopBinding wifiSettingsTop;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityWifiSettingsBinding(Object obj, View view, int i, Button button, EditText editText, TextView textView, TextView textView2, EditText editText2, TextView textView3, Button button2, EditText editText3, TextView textView4, TextView textView5, EditText editText4, TextView textView6, LinearLayout linearLayout, RelativeLayout relativeLayout, RelativeLayout relativeLayout2, ActivityTopBinding activityTopBinding) {
        super(obj, view, i);
        this.nfcConfirm = button;
        this.nfcPsd = editText;
        this.nfcPsdLabel = textView;
        this.nfcPwdTip = textView2;
        this.nfcSsidText = editText2;
        this.nfcSsidTextLabel = textView3;
        this.wifiSettingPrinterConfirm = button2;
        this.wifiSettingPrinterPwd = editText3;
        this.wifiSettingPrinterPwdLabel = textView4;
        this.wifiSettingPrinterPwdTip = textView5;
        this.wifiSettingPrinterSsid = editText4;
        this.wifiSettingPrinterSsidLabel = textView6;
        this.wifiSettingsEdit = linearLayout;
        this.wifiSettingsEditNfc = relativeLayout;
        this.wifiSettingsEditWifi = relativeLayout2;
        this.wifiSettingsTop = activityTopBinding;
    }

    public static ActivityWifiSettingsBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityWifiSettingsBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityWifiSettingsBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_wifi_settings, viewGroup, z, obj);
    }

    public static ActivityWifiSettingsBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityWifiSettingsBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityWifiSettingsBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_wifi_settings, null, false, obj);
    }

    public static ActivityWifiSettingsBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityWifiSettingsBinding bind(View view, Object obj) {
        return (ActivityWifiSettingsBinding) bind(obj, view, R.layout.activity_wifi_settings);
    }
}
