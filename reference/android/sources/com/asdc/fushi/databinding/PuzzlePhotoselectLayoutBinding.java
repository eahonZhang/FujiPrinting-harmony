package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public abstract class PuzzlePhotoselectLayoutBinding extends ViewDataBinding {
    public final GridView puzzleRecycle;
    public final ActivityTopBinding puzzleTopView;

    /* JADX INFO: Access modifiers changed from: protected */
    public PuzzlePhotoselectLayoutBinding(Object obj, View view, int i, GridView gridView, ActivityTopBinding activityTopBinding) {
        super(obj, view, i);
        this.puzzleRecycle = gridView;
        this.puzzleTopView = activityTopBinding;
    }

    public static PuzzlePhotoselectLayoutBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static PuzzlePhotoselectLayoutBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (PuzzlePhotoselectLayoutBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.puzzle_photoselect_layout, viewGroup, z, obj);
    }

    public static PuzzlePhotoselectLayoutBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static PuzzlePhotoselectLayoutBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (PuzzlePhotoselectLayoutBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.puzzle_photoselect_layout, null, false, obj);
    }

    public static PuzzlePhotoselectLayoutBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static PuzzlePhotoselectLayoutBinding bind(View view, Object obj) {
        return (PuzzlePhotoselectLayoutBinding) bind(obj, view, R.layout.puzzle_photoselect_layout);
    }
}
