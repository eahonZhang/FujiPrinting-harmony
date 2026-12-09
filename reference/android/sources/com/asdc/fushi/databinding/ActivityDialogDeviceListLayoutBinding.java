package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public abstract class ActivityDialogDeviceListLayoutBinding extends ViewDataBinding {
    public final CheckBox checkbox;
    public final LinearLayout dialogBut;
    public final Button dialogCancle;
    public final Button dialogComfirm;
    public final LinearLayout dialogMsg;
    public final Button dialogPrintComfirm;
    public final TextView dialogTitle;
    public final View line;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityDialogDeviceListLayoutBinding(Object obj, View view, int i, CheckBox checkBox, LinearLayout linearLayout, Button button, Button button2, LinearLayout linearLayout2, Button button3, TextView textView, View view2) {
        super(obj, view, i);
        this.checkbox = checkBox;
        this.dialogBut = linearLayout;
        this.dialogCancle = button;
        this.dialogComfirm = button2;
        this.dialogMsg = linearLayout2;
        this.dialogPrintComfirm = button3;
        this.dialogTitle = textView;
        this.line = view2;
    }

    public static ActivityDialogDeviceListLayoutBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityDialogDeviceListLayoutBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityDialogDeviceListLayoutBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_dialog_device_list_layout, viewGroup, z, obj);
    }

    public static ActivityDialogDeviceListLayoutBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityDialogDeviceListLayoutBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityDialogDeviceListLayoutBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_dialog_device_list_layout, null, false, obj);
    }

    public static ActivityDialogDeviceListLayoutBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityDialogDeviceListLayoutBinding bind(View view, Object obj) {
        return (ActivityDialogDeviceListLayoutBinding) bind(obj, view, R.layout.activity_dialog_device_list_layout);
    }
}
