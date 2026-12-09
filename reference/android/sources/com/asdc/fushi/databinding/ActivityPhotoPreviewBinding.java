package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;
import com.asdc.fushi.widget.CustomTextView;

/* loaded from: classes.dex */
public abstract class ActivityPhotoPreviewBinding extends ViewDataBinding {
    public final ImageView meijiExplainImage;
    public final Button photoEdit;
    public final RelativeLayout photoPreViewEditLayout;
    public final ActivityTopBinding photoPreviewTop;
    public final ImageView preViewAdd;
    public final TextView preViewCopies;
    public final ImageView preViewJian;
    public final TextView preViewScoreText;
    public final ImageView previewImage;
    public final CustomTextView previewSwitch;
    public final LinearLayout printCopiesLayout;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityPhotoPreviewBinding(Object obj, View view, int i, ImageView imageView, Button button, RelativeLayout relativeLayout, ActivityTopBinding activityTopBinding, ImageView imageView2, TextView textView, ImageView imageView3, TextView textView2, ImageView imageView4, CustomTextView customTextView, LinearLayout linearLayout) {
        super(obj, view, i);
        this.meijiExplainImage = imageView;
        this.photoEdit = button;
        this.photoPreViewEditLayout = relativeLayout;
        this.photoPreviewTop = activityTopBinding;
        this.preViewAdd = imageView2;
        this.preViewCopies = textView;
        this.preViewJian = imageView3;
        this.preViewScoreText = textView2;
        this.previewImage = imageView4;
        this.previewSwitch = customTextView;
        this.printCopiesLayout = linearLayout;
    }

    public static ActivityPhotoPreviewBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityPhotoPreviewBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityPhotoPreviewBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_photo_preview, viewGroup, z, obj);
    }

    public static ActivityPhotoPreviewBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityPhotoPreviewBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityPhotoPreviewBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_photo_preview, null, false, obj);
    }

    public static ActivityPhotoPreviewBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityPhotoPreviewBinding bind(View view, Object obj) {
        return (ActivityPhotoPreviewBinding) bind(obj, view, R.layout.activity_photo_preview);
    }
}
