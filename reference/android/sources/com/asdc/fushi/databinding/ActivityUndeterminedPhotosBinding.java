package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;
import com.asdc.fushi.widget.CustomTextView;

/* loaded from: classes.dex */
public abstract class ActivityUndeterminedPhotosBinding extends ViewDataBinding {
    public final ImageView add;
    public final RelativeLayout functionSelection;
    public final CustomTextView meiji;
    public final ImageView meijiExplainImage;
    public final Button photoEdit;
    public final TextView printCopies;
    public final LinearLayout printCopiesLayout;
    public final ImageView reduce;
    public final CustomTextView selectAll;
    public final GridView undeterminedPhotoList;
    public final ActivityTopBinding undeterminedPhotosTop;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityUndeterminedPhotosBinding(Object obj, View view, int i, ImageView imageView, RelativeLayout relativeLayout, CustomTextView customTextView, ImageView imageView2, Button button, TextView textView, LinearLayout linearLayout, ImageView imageView3, CustomTextView customTextView2, GridView gridView, ActivityTopBinding activityTopBinding) {
        super(obj, view, i);
        this.add = imageView;
        this.functionSelection = relativeLayout;
        this.meiji = customTextView;
        this.meijiExplainImage = imageView2;
        this.photoEdit = button;
        this.printCopies = textView;
        this.printCopiesLayout = linearLayout;
        this.reduce = imageView3;
        this.selectAll = customTextView2;
        this.undeterminedPhotoList = gridView;
        this.undeterminedPhotosTop = activityTopBinding;
    }

    public static ActivityUndeterminedPhotosBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityUndeterminedPhotosBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityUndeterminedPhotosBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_undetermined_photos, viewGroup, z, obj);
    }

    public static ActivityUndeterminedPhotosBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityUndeterminedPhotosBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityUndeterminedPhotosBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_undetermined_photos, null, false, obj);
    }

    public static ActivityUndeterminedPhotosBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityUndeterminedPhotosBinding bind(View view, Object obj) {
        return (ActivityUndeterminedPhotosBinding) bind(obj, view, R.layout.activity_undetermined_photos);
    }
}
