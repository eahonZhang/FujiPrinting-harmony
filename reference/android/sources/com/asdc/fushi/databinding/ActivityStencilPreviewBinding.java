package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public abstract class ActivityStencilPreviewBinding extends ViewDataBinding {
    public final ImageView editImageLeft;
    public final ImageView editImageRight;
    public final ImageView stencilPreviewImage;
    public final ActivityTopBinding stencilPreviewTop;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityStencilPreviewBinding(Object obj, View view, int i, ImageView imageView, ImageView imageView2, ImageView imageView3, ActivityTopBinding activityTopBinding) {
        super(obj, view, i);
        this.editImageLeft = imageView;
        this.editImageRight = imageView2;
        this.stencilPreviewImage = imageView3;
        this.stencilPreviewTop = activityTopBinding;
    }

    public static ActivityStencilPreviewBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityStencilPreviewBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityStencilPreviewBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_stencil_preview, viewGroup, z, obj);
    }

    public static ActivityStencilPreviewBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityStencilPreviewBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityStencilPreviewBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_stencil_preview, null, false, obj);
    }

    public static ActivityStencilPreviewBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityStencilPreviewBinding bind(View view, Object obj) {
        return (ActivityStencilPreviewBinding) bind(obj, view, R.layout.activity_stencil_preview);
    }
}
