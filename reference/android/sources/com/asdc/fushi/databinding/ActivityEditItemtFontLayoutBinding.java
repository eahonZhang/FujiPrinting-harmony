package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public abstract class ActivityEditItemtFontLayoutBinding extends ViewDataBinding {
    public final TextView editText;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityEditItemtFontLayoutBinding(Object obj, View view, int i, TextView textView) {
        super(obj, view, i);
        this.editText = textView;
    }

    public static ActivityEditItemtFontLayoutBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityEditItemtFontLayoutBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityEditItemtFontLayoutBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_edit_itemt_font_layout, viewGroup, z, obj);
    }

    public static ActivityEditItemtFontLayoutBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityEditItemtFontLayoutBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityEditItemtFontLayoutBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_edit_itemt_font_layout, null, false, obj);
    }

    public static ActivityEditItemtFontLayoutBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityEditItemtFontLayoutBinding bind(View view, Object obj) {
        return (ActivityEditItemtFontLayoutBinding) bind(obj, view, R.layout.activity_edit_itemt_font_layout);
    }
}
