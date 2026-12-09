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
public abstract class ActivityDialogUndeterminedphotosLayoutBinding extends ViewDataBinding {
    public final CheckBox checkbox;
    public final LinearLayout dialogBut;
    public final LinearLayout dialogMsg;
    public final Button dialogPrintComfirm;
    public final TextView dialogTitle;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityDialogUndeterminedphotosLayoutBinding(Object obj, View view, int i, CheckBox checkBox, LinearLayout linearLayout, LinearLayout linearLayout2, Button button, TextView textView) {
        super(obj, view, i);
        this.checkbox = checkBox;
        this.dialogBut = linearLayout;
        this.dialogMsg = linearLayout2;
        this.dialogPrintComfirm = button;
        this.dialogTitle = textView;
    }

    public static ActivityDialogUndeterminedphotosLayoutBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityDialogUndeterminedphotosLayoutBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityDialogUndeterminedphotosLayoutBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_dialog_undeterminedphotos_layout, viewGroup, z, obj);
    }

    public static ActivityDialogUndeterminedphotosLayoutBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityDialogUndeterminedphotosLayoutBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityDialogUndeterminedphotosLayoutBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_dialog_undeterminedphotos_layout, null, false, obj);
    }

    public static ActivityDialogUndeterminedphotosLayoutBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityDialogUndeterminedphotosLayoutBinding bind(View view, Object obj) {
        return (ActivityDialogUndeterminedphotosLayoutBinding) bind(obj, view, R.layout.activity_dialog_undeterminedphotos_layout);
    }
}
