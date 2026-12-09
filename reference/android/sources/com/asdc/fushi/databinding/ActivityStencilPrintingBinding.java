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
import androidx.recyclerview.widget.RecyclerView;
import com.asdc.fushi.R;
import com.asdc.fushi.widget.MyImageView;
import com.xinlan.imageeditlibrary.editimage.view.imagezoom.ImageViewTouch;

/* loaded from: classes.dex */
public abstract class ActivityStencilPrintingBinding extends ViewDataBinding {
    public final LinearLayout editCancelText;
    public final ImageView editImageLeft;
    public final ImageView editImageRight;
    public final LinearLayout editSaveText;
    public final LinearLayout editSwitchText;
    public final LinearLayout previewOrPrint;
    public final RelativeLayout stencilBottomLayout;
    public final ImageView stencilBtPreview;
    public final ImageView stencilBtPrint;
    public final ImageViewTouch stencilCustomVp;
    public final RecyclerView stencilPrintingList;
    public final ActivityTopBinding stencilPrintingTop;
    public final MyImageView stencilStickerPanel;
    public final TextView stencilText;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityStencilPrintingBinding(Object obj, View view, int i, LinearLayout linearLayout, ImageView imageView, ImageView imageView2, LinearLayout linearLayout2, LinearLayout linearLayout3, LinearLayout linearLayout4, RelativeLayout relativeLayout, ImageView imageView3, ImageView imageView4, ImageViewTouch imageViewTouch, RecyclerView recyclerView, ActivityTopBinding activityTopBinding, MyImageView myImageView, TextView textView) {
        super(obj, view, i);
        this.editCancelText = linearLayout;
        this.editImageLeft = imageView;
        this.editImageRight = imageView2;
        this.editSaveText = linearLayout2;
        this.editSwitchText = linearLayout3;
        this.previewOrPrint = linearLayout4;
        this.stencilBottomLayout = relativeLayout;
        this.stencilBtPreview = imageView3;
        this.stencilBtPrint = imageView4;
        this.stencilCustomVp = imageViewTouch;
        this.stencilPrintingList = recyclerView;
        this.stencilPrintingTop = activityTopBinding;
        this.stencilStickerPanel = myImageView;
        this.stencilText = textView;
    }

    public static ActivityStencilPrintingBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityStencilPrintingBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityStencilPrintingBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_stencil_printing, viewGroup, z, obj);
    }

    public static ActivityStencilPrintingBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityStencilPrintingBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityStencilPrintingBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_stencil_printing, null, false, obj);
    }

    public static ActivityStencilPrintingBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityStencilPrintingBinding bind(View view, Object obj) {
        return (ActivityStencilPrintingBinding) bind(obj, view, R.layout.activity_stencil_printing);
    }
}
