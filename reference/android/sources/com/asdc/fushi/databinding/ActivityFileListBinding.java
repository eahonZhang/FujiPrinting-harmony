package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import androidx.recyclerview.widget.RecyclerView;
import com.asdc.fushi.R;
import com.asdc.fushi.widget.CustomTextView;

/* loaded from: classes.dex */
public abstract class ActivityFileListBinding extends ViewDataBinding {
    public final ImageView camera;
    public final LinearLayout cameraSd;
    public final RecyclerView fileList;
    public final ActivityTopBinding fileListTopTitle;
    public final ImageView memoryCard;
    public final LinearLayout memoryCardLayout;
    public final LinearLayout picProgress;
    public final ImageView progressBar;
    public final CustomTextView topFileList;
    public final LinearLayout topListLayout;
    public final CustomTextView topTimeList;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityFileListBinding(Object obj, View view, int i, ImageView imageView, LinearLayout linearLayout, RecyclerView recyclerView, ActivityTopBinding activityTopBinding, ImageView imageView2, LinearLayout linearLayout2, LinearLayout linearLayout3, ImageView imageView3, CustomTextView customTextView, LinearLayout linearLayout4, CustomTextView customTextView2) {
        super(obj, view, i);
        this.camera = imageView;
        this.cameraSd = linearLayout;
        this.fileList = recyclerView;
        this.fileListTopTitle = activityTopBinding;
        this.memoryCard = imageView2;
        this.memoryCardLayout = linearLayout2;
        this.picProgress = linearLayout3;
        this.progressBar = imageView3;
        this.topFileList = customTextView;
        this.topListLayout = linearLayout4;
        this.topTimeList = customTextView2;
    }

    public static ActivityFileListBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityFileListBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityFileListBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_file_list, viewGroup, z, obj);
    }

    public static ActivityFileListBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityFileListBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityFileListBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_file_list, null, false, obj);
    }

    public static ActivityFileListBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityFileListBinding bind(View view, Object obj) {
        return (ActivityFileListBinding) bind(obj, view, R.layout.activity_file_list);
    }
}
