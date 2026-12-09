package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public abstract class ActivityEditItemtColorLayoutBinding extends ViewDataBinding {
    public final ImageView editImage;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityEditItemtColorLayoutBinding(Object obj, View view, int i, ImageView imageView) {
        super(obj, view, i);
        this.editImage = imageView;
    }

    public static ActivityEditItemtColorLayoutBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityEditItemtColorLayoutBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityEditItemtColorLayoutBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_edit_itemt_color_layout, viewGroup, z, obj);
    }

    public static ActivityEditItemtColorLayoutBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityEditItemtColorLayoutBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityEditItemtColorLayoutBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_edit_itemt_color_layout, null, false, obj);
    }

    public static ActivityEditItemtColorLayoutBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityEditItemtColorLayoutBinding bind(View view, Object obj) {
        return (ActivityEditItemtColorLayoutBinding) bind(obj, view, R.layout.activity_edit_itemt_color_layout);
    }
}
