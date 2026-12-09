package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridView;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public abstract class ActivityDocumentLayoutBinding extends ViewDataBinding {
    public final ImageView btPreview;
    public final ImageView btPrint;
    public final HorizontalScrollView documentScrollViewLayout;
    public final TextView documentText;
    public final ActivityTopBinding documentTopLayout;
    public final TextView formatSelection1;
    public final TextView formatSelection2;
    public final LinearLayout formatSelection3;
    public final LinearLayout previewOrPrint;
    public final GridView selectedPictures;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityDocumentLayoutBinding(Object obj, View view, int i, ImageView imageView, ImageView imageView2, HorizontalScrollView horizontalScrollView, TextView textView, ActivityTopBinding activityTopBinding, TextView textView2, TextView textView3, LinearLayout linearLayout, LinearLayout linearLayout2, GridView gridView) {
        super(obj, view, i);
        this.btPreview = imageView;
        this.btPrint = imageView2;
        this.documentScrollViewLayout = horizontalScrollView;
        this.documentText = textView;
        this.documentTopLayout = activityTopBinding;
        this.formatSelection1 = textView2;
        this.formatSelection2 = textView3;
        this.formatSelection3 = linearLayout;
        this.previewOrPrint = linearLayout2;
        this.selectedPictures = gridView;
    }

    public static ActivityDocumentLayoutBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityDocumentLayoutBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityDocumentLayoutBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_document_layout, viewGroup, z, obj);
    }

    public static ActivityDocumentLayoutBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityDocumentLayoutBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityDocumentLayoutBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_document_layout, null, false, obj);
    }

    public static ActivityDocumentLayoutBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityDocumentLayoutBinding bind(View view, Object obj) {
        return (ActivityDocumentLayoutBinding) bind(obj, view, R.layout.activity_document_layout);
    }
}
