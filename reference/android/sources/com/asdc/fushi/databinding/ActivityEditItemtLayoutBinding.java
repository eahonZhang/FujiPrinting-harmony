package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public abstract class ActivityEditItemtLayoutBinding extends ViewDataBinding {
    public final ImageView editImage;
    public final TextView editText;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityEditItemtLayoutBinding(Object obj, View view, int i, ImageView imageView, TextView textView) {
        super(obj, view, i);
        this.editImage = imageView;
        this.editText = textView;
    }

    public static ActivityEditItemtLayoutBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityEditItemtLayoutBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityEditItemtLayoutBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_edit_itemt_layout, viewGroup, z, obj);
    }

    public static ActivityEditItemtLayoutBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityEditItemtLayoutBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityEditItemtLayoutBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_edit_itemt_layout, null, false, obj);
    }

    public static ActivityEditItemtLayoutBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityEditItemtLayoutBinding bind(View view, Object obj) {
        return (ActivityEditItemtLayoutBinding) bind(obj, view, R.layout.activity_edit_itemt_layout);
    }
}
