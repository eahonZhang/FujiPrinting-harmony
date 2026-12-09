package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public abstract class ActivityIdPhotoReplaceBackBinding extends ViewDataBinding {
    public final Button bluePhotoBut;
    public final ImageView idPhotoReImage;
    public final ActivityTopBinding idPhotoReTopLayout;
    public final Button originalPhotoBut;
    public final Button redPhotoBut;
    public final Button whitePhotoBut;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityIdPhotoReplaceBackBinding(Object obj, View view, int i, Button button, ImageView imageView, ActivityTopBinding activityTopBinding, Button button2, Button button3, Button button4) {
        super(obj, view, i);
        this.bluePhotoBut = button;
        this.idPhotoReImage = imageView;
        this.idPhotoReTopLayout = activityTopBinding;
        this.originalPhotoBut = button2;
        this.redPhotoBut = button3;
        this.whitePhotoBut = button4;
    }

    public static ActivityIdPhotoReplaceBackBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityIdPhotoReplaceBackBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityIdPhotoReplaceBackBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_id_photo_replace_back, viewGroup, z, obj);
    }

    public static ActivityIdPhotoReplaceBackBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityIdPhotoReplaceBackBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityIdPhotoReplaceBackBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_id_photo_replace_back, null, false, obj);
    }

    public static ActivityIdPhotoReplaceBackBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityIdPhotoReplaceBackBinding bind(View view, Object obj) {
        return (ActivityIdPhotoReplaceBackBinding) bind(obj, view, R.layout.activity_id_photo_replace_back);
    }
}
