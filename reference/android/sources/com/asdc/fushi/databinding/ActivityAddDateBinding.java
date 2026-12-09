package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public abstract class ActivityAddDateBinding extends ViewDataBinding {
    public final LinearLayout addDateLayout;
    public final ActivityTopBinding addDateTop;
    public final EditText dateColor;
    public final EditText dateTypeText;
    public final EditText displayPosition;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityAddDateBinding(Object obj, View view, int i, LinearLayout linearLayout, ActivityTopBinding activityTopBinding, EditText editText, EditText editText2, EditText editText3) {
        super(obj, view, i);
        this.addDateLayout = linearLayout;
        this.addDateTop = activityTopBinding;
        this.dateColor = editText;
        this.dateTypeText = editText2;
        this.displayPosition = editText3;
    }

    public static ActivityAddDateBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityAddDateBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityAddDateBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_add_date, viewGroup, z, obj);
    }

    public static ActivityAddDateBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityAddDateBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityAddDateBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_add_date, null, false, obj);
    }

    public static ActivityAddDateBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityAddDateBinding bind(View view, Object obj) {
        return (ActivityAddDateBinding) bind(obj, view, R.layout.activity_add_date);
    }
}
