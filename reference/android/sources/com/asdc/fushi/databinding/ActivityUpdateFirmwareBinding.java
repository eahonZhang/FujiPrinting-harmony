package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public abstract class ActivityUpdateFirmwareBinding extends ViewDataBinding {
    public final TextView firmwareText;
    public final ActivityTopBinding firmwareUpdateTitle;
    public final TextView productNameText;
    public final ImageView progressBar;
    public final TextView progressText;
    public final TextView serialNumText;
    public final Button updateButton;
    public final LinearLayout updateMessage;
    public final TextView updateMessageText;
    public final LinearLayout updateProgress;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityUpdateFirmwareBinding(Object obj, View view, int i, TextView textView, ActivityTopBinding activityTopBinding, TextView textView2, ImageView imageView, TextView textView3, TextView textView4, Button button, LinearLayout linearLayout, TextView textView5, LinearLayout linearLayout2) {
        super(obj, view, i);
        this.firmwareText = textView;
        this.firmwareUpdateTitle = activityTopBinding;
        this.productNameText = textView2;
        this.progressBar = imageView;
        this.progressText = textView3;
        this.serialNumText = textView4;
        this.updateButton = button;
        this.updateMessage = linearLayout;
        this.updateMessageText = textView5;
        this.updateProgress = linearLayout2;
    }

    public static ActivityUpdateFirmwareBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityUpdateFirmwareBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityUpdateFirmwareBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_update_firmware, viewGroup, z, obj);
    }

    public static ActivityUpdateFirmwareBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityUpdateFirmwareBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityUpdateFirmwareBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_update_firmware, null, false, obj);
    }

    public static ActivityUpdateFirmwareBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityUpdateFirmwareBinding bind(View view, Object obj) {
        return (ActivityUpdateFirmwareBinding) bind(obj, view, R.layout.activity_update_firmware);
    }
}
