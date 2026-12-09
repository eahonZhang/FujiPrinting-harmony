package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import androidx.recyclerview.widget.RecyclerView;
import com.asdc.fushi.R;
import com.xiaopo.flying.puzzle.PuzzleView;

/* loaded from: classes.dex */
public abstract class ActivityLayoutIdPhotoPreviewBinding extends ViewDataBinding {
    public final LinearLayout documentEditLayout;
    public final TextView documentPreFang;
    public final TextView documentPreReplace;
    public final TextView documentPreSuo;
    public final TextView documentPreXuan;
    public final RecyclerView documentPreviewRecycle;
    public final ActivityTopBinding previewTop;
    public final PuzzleView previewView;
    public final RelativeLayout previewViewLayout;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityLayoutIdPhotoPreviewBinding(Object obj, View view, int i, LinearLayout linearLayout, TextView textView, TextView textView2, TextView textView3, TextView textView4, RecyclerView recyclerView, ActivityTopBinding activityTopBinding, PuzzleView puzzleView, RelativeLayout relativeLayout) {
        super(obj, view, i);
        this.documentEditLayout = linearLayout;
        this.documentPreFang = textView;
        this.documentPreReplace = textView2;
        this.documentPreSuo = textView3;
        this.documentPreXuan = textView4;
        this.documentPreviewRecycle = recyclerView;
        this.previewTop = activityTopBinding;
        this.previewView = puzzleView;
        this.previewViewLayout = relativeLayout;
    }

    public static ActivityLayoutIdPhotoPreviewBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityLayoutIdPhotoPreviewBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityLayoutIdPhotoPreviewBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_layout_id_photo_preview, viewGroup, z, obj);
    }

    public static ActivityLayoutIdPhotoPreviewBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityLayoutIdPhotoPreviewBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityLayoutIdPhotoPreviewBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_layout_id_photo_preview, null, false, obj);
    }

    public static ActivityLayoutIdPhotoPreviewBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityLayoutIdPhotoPreviewBinding bind(View view, Object obj) {
        return (ActivityLayoutIdPhotoPreviewBinding) bind(obj, view, R.layout.activity_layout_id_photo_preview);
    }
}
