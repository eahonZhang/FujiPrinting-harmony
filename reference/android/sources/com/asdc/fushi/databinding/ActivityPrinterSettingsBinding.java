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
import com.asdc.fushi.widget.switchbutton.SwitchButton;

/* loaded from: classes.dex */
public abstract class ActivityPrinterSettingsBinding extends ViewDataBinding {
    public final ImageView addDateSettingImg;
    public final RelativeLayout addDateSettingLayout;
    public final TextView addDateSettingText;
    public final ImageView aribbonRemindingLayoutImg;
    public final ImageView autoPowerOffImage;
    public final RelativeLayout autoPowerOffLayout;
    public final TextView autoPowerOffText;
    public final TextView cach;
    public final ImageView cleanModeImg;
    public final RelativeLayout cleanModeLayout;
    public final TextView cleanModeText;
    public final RelativeLayout clearCache;
    public final ImageView clearImage;
    public final TextView clearText;
    public final TextView companyName;
    public final ImageView helpImg;
    public final RelativeLayout helpLayout;
    public final TextView helpText;
    public final RelativeLayout i2Layout;
    public final SwitchButton i2Switch;
    public final ImageView ivUpdateImage;
    public final ImageView ivUpdateJ;
    public final ImageView mobileDeviceImg;
    public final RelativeLayout mobileDeviceLayout;
    public final TextView mobileDeviceText;
    public final LinearLayout printerSettingsBottom;
    public final TextView ribbonReminding;
    public final RelativeLayout ribbonRemindingLayout;
    public final ImageView routerSettingImg;
    public final RelativeLayout routerSettingLayout;
    public final TextView routerSettingText;
    public final ImageView switchPrinterImg;
    public final RelativeLayout switchPrinterLayout;
    public final TextView switchPrinterText;
    public final ImageView switchPrinterTypeImg;
    public final RelativeLayout switchPrinterTypeLayout;
    public final TextView switchPrinterTypeText;
    public final TextView textViewUpdate;
    public final TextView textViewUpdateRoll;
    public final TextView textviewAppendix1;
    public final TextView textviewAppendix3;
    public final TextView textviewServicePrivacy;
    public final TextView textviewServicePrivacyAbstract;
    public final ImageView updateImageRoll;
    public final ImageView updateJRoll;
    public final RelativeLayout updateLayout;
    public final RelativeLayout updateLayoutRoll;
    public final RelativeLayout userLayout;
    public final SwitchButton userSwitch;
    public final TextView versionText;
    public final ImageView wifiSettingImg;
    public final RelativeLayout wifiSettingLayout;
    public final TextView wifiSettingText;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityPrinterSettingsBinding(Object obj, View view, int i, ImageView imageView, RelativeLayout relativeLayout, TextView textView, ImageView imageView2, ImageView imageView3, RelativeLayout relativeLayout2, TextView textView2, TextView textView3, ImageView imageView4, RelativeLayout relativeLayout3, TextView textView4, RelativeLayout relativeLayout4, ImageView imageView5, TextView textView5, TextView textView6, ImageView imageView6, RelativeLayout relativeLayout5, TextView textView7, RelativeLayout relativeLayout6, SwitchButton switchButton, ImageView imageView7, ImageView imageView8, ImageView imageView9, RelativeLayout relativeLayout7, TextView textView8, LinearLayout linearLayout, TextView textView9, RelativeLayout relativeLayout8, ImageView imageView10, RelativeLayout relativeLayout9, TextView textView10, ImageView imageView11, RelativeLayout relativeLayout10, TextView textView11, ImageView imageView12, RelativeLayout relativeLayout11, TextView textView12, TextView textView13, TextView textView14, TextView textView15, TextView textView16, TextView textView17, TextView textView18, ImageView imageView13, ImageView imageView14, RelativeLayout relativeLayout12, RelativeLayout relativeLayout13, RelativeLayout relativeLayout14, SwitchButton switchButton2, TextView textView19, ImageView imageView15, RelativeLayout relativeLayout15, TextView textView20) {
        super(obj, view, i);
        this.addDateSettingImg = imageView;
        this.addDateSettingLayout = relativeLayout;
        this.addDateSettingText = textView;
        this.aribbonRemindingLayoutImg = imageView2;
        this.autoPowerOffImage = imageView3;
        this.autoPowerOffLayout = relativeLayout2;
        this.autoPowerOffText = textView2;
        this.cach = textView3;
        this.cleanModeImg = imageView4;
        this.cleanModeLayout = relativeLayout3;
        this.cleanModeText = textView4;
        this.clearCache = relativeLayout4;
        this.clearImage = imageView5;
        this.clearText = textView5;
        this.companyName = textView6;
        this.helpImg = imageView6;
        this.helpLayout = relativeLayout5;
        this.helpText = textView7;
        this.i2Layout = relativeLayout6;
        this.i2Switch = switchButton;
        this.ivUpdateImage = imageView7;
        this.ivUpdateJ = imageView8;
        this.mobileDeviceImg = imageView9;
        this.mobileDeviceLayout = relativeLayout7;
        this.mobileDeviceText = textView8;
        this.printerSettingsBottom = linearLayout;
        this.ribbonReminding = textView9;
        this.ribbonRemindingLayout = relativeLayout8;
        this.routerSettingImg = imageView10;
        this.routerSettingLayout = relativeLayout9;
        this.routerSettingText = textView10;
        this.switchPrinterImg = imageView11;
        this.switchPrinterLayout = relativeLayout10;
        this.switchPrinterText = textView11;
        this.switchPrinterTypeImg = imageView12;
        this.switchPrinterTypeLayout = relativeLayout11;
        this.switchPrinterTypeText = textView12;
        this.textViewUpdate = textView13;
        this.textViewUpdateRoll = textView14;
        this.textviewAppendix1 = textView15;
        this.textviewAppendix3 = textView16;
        this.textviewServicePrivacy = textView17;
        this.textviewServicePrivacyAbstract = textView18;
        this.updateImageRoll = imageView13;
        this.updateJRoll = imageView14;
        this.updateLayout = relativeLayout12;
        this.updateLayoutRoll = relativeLayout13;
        this.userLayout = relativeLayout14;
        this.userSwitch = switchButton2;
        this.versionText = textView19;
        this.wifiSettingImg = imageView15;
        this.wifiSettingLayout = relativeLayout15;
        this.wifiSettingText = textView20;
    }

    public static ActivityPrinterSettingsBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityPrinterSettingsBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityPrinterSettingsBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_printer_settings, viewGroup, z, obj);
    }

    public static ActivityPrinterSettingsBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityPrinterSettingsBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityPrinterSettingsBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_printer_settings, null, false, obj);
    }

    public static ActivityPrinterSettingsBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityPrinterSettingsBinding bind(View view, Object obj) {
        return (ActivityPrinterSettingsBinding) bind(obj, view, R.layout.activity_printer_settings);
    }
}
