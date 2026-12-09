package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public abstract class ActivityPictureSelectionBinding extends ViewDataBinding {
    public final ImageView camera;
    public final ImageView memoryCard;
    public final ImageView mobileAlbum;
    public final ActivityTopBinding pictureSelectionTop;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityPictureSelectionBinding(Object obj, View view, int i, ImageView imageView, ImageView imageView2, ImageView imageView3, ActivityTopBinding activityTopBinding) {
        super(obj, view, i);
        this.camera = imageView;
        this.memoryCard = imageView2;
        this.mobileAlbum = imageView3;
        this.pictureSelectionTop = activityTopBinding;
    }

    public static ActivityPictureSelectionBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityPictureSelectionBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityPictureSelectionBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_picture_selection, viewGroup, z, obj);
    }

    public static ActivityPictureSelectionBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityPictureSelectionBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityPictureSelectionBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_picture_selection, null, false, obj);
    }

    public static ActivityPictureSelectionBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityPictureSelectionBinding bind(View view, Object obj) {
        return (ActivityPictureSelectionBinding) bind(obj, view, R.layout.activity_picture_selection);
    }
}
