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
import com.xiaopo.flying.puzzle.SquarePuzzleView;

/* loaded from: classes.dex */
public abstract class ActivityLayoutPreviewBinding extends ViewDataBinding {
    public final LinearLayout documentEditLayout;
    public final TextView documentPreFang;
    public final TextView documentPreReplace;
    public final TextView documentPreSuo;
    public final TextView documentPreXuan;
    public final RecyclerView documentPreviewRecycle;
    public final ActivityTopBinding previewTop;
    public final SquarePuzzleView previewView;
    public final RelativeLayout previewViewLayout;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityLayoutPreviewBinding(Object obj, View view, int i, LinearLayout linearLayout, TextView textView, TextView textView2, TextView textView3, TextView textView4, RecyclerView recyclerView, ActivityTopBinding activityTopBinding, SquarePuzzleView squarePuzzleView, RelativeLayout relativeLayout) {
        super(obj, view, i);
        this.documentEditLayout = linearLayout;
        this.documentPreFang = textView;
        this.documentPreReplace = textView2;
        this.documentPreSuo = textView3;
        this.documentPreXuan = textView4;
        this.documentPreviewRecycle = recyclerView;
        this.previewTop = activityTopBinding;
        this.previewView = squarePuzzleView;
        this.previewViewLayout = relativeLayout;
    }

    public static ActivityLayoutPreviewBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityLayoutPreviewBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityLayoutPreviewBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_layout_preview, viewGroup, z, obj);
    }

    public static ActivityLayoutPreviewBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityLayoutPreviewBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityLayoutPreviewBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_layout_preview, null, false, obj);
    }

    public static ActivityLayoutPreviewBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityLayoutPreviewBinding bind(View view, Object obj) {
        return (ActivityLayoutPreviewBinding) bind(obj, view, R.layout.activity_layout_preview);
    }
}
