package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;
import com.asdc.fushi.widget.CustomViewPager;
import com.xinlan.imageeditlibrary.editimage.view.CropImageView;
import com.xinlan.imageeditlibrary.editimage.view.StickerView;
import com.xinlan.imageeditlibrary.editimage.view.imagezoom.ImageViewTouch;

/* loaded from: classes.dex */
public abstract class ActivityIdPhotoEditLayoutBinding extends ViewDataBinding {
    public final LinearLayout buttonBottom;
    public final CropImageView cropPanel;
    public final LinearLayout editCancelText;
    public final ImageViewTouch editCustomVp;
    public final RelativeLayout editImageLayout;
    public final ImageView editImageLeft;
    public final LinearLayout editImageRevoleTest;
    public final ImageView editImageRight;
    public final ActivityTopBinding editLayout;
    public final CustomViewPager editListVp;
    public final LinearLayout editSaveText;
    public final TextView editTextBian;
    public final TextView editTextLv;
    public final TextView editTextMoudle;
    public final TextView editTextPan;
    public final TextView editTextReplaceBack;
    public final RelativeLayout loaclEditBottom;
    public final StickerView stickerPanel;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityIdPhotoEditLayoutBinding(Object obj, View view, int i, LinearLayout linearLayout, CropImageView cropImageView, LinearLayout linearLayout2, ImageViewTouch imageViewTouch, RelativeLayout relativeLayout, ImageView imageView, LinearLayout linearLayout3, ImageView imageView2, ActivityTopBinding activityTopBinding, CustomViewPager customViewPager, LinearLayout linearLayout4, TextView textView, TextView textView2, TextView textView3, TextView textView4, TextView textView5, RelativeLayout relativeLayout2, StickerView stickerView) {
        super(obj, view, i);
        this.buttonBottom = linearLayout;
        this.cropPanel = cropImageView;
        this.editCancelText = linearLayout2;
        this.editCustomVp = imageViewTouch;
        this.editImageLayout = relativeLayout;
        this.editImageLeft = imageView;
        this.editImageRevoleTest = linearLayout3;
        this.editImageRight = imageView2;
        this.editLayout = activityTopBinding;
        this.editListVp = customViewPager;
        this.editSaveText = linearLayout4;
        this.editTextBian = textView;
        this.editTextLv = textView2;
        this.editTextMoudle = textView3;
        this.editTextPan = textView4;
        this.editTextReplaceBack = textView5;
        this.loaclEditBottom = relativeLayout2;
        this.stickerPanel = stickerView;
    }

    public static ActivityIdPhotoEditLayoutBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityIdPhotoEditLayoutBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityIdPhotoEditLayoutBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_id_photo_edit_layout, viewGroup, z, obj);
    }

    public static ActivityIdPhotoEditLayoutBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityIdPhotoEditLayoutBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityIdPhotoEditLayoutBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_id_photo_edit_layout, null, false, obj);
    }

    public static ActivityIdPhotoEditLayoutBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityIdPhotoEditLayoutBinding bind(View view, Object obj) {
        return (ActivityIdPhotoEditLayoutBinding) bind(obj, view, R.layout.activity_id_photo_edit_layout);
    }
}
