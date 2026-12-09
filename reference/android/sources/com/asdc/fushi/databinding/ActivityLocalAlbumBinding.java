package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import androidx.recyclerview.widget.RecyclerView;
import com.asdc.fushi.R;
import com.asdc.fushi.widget.CustomTextView;

/* loaded from: classes.dex */
public abstract class ActivityLocalAlbumBinding extends ViewDataBinding {
    public final ImageView camera;
    public final LinearLayout cameraSd;
    public final RecyclerView localAlbumList;
    public final ActivityTopBinding localAlbumTop;
    public final ImageView memoryCard;
    public final LinearLayout memoryCardLayout;
    public final LinearLayout picProgress;
    public final ProgressBar progressBar;
    public final CustomTextView topFileList;
    public final LinearLayout topListLayout;
    public final TextView topTimeList;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityLocalAlbumBinding(Object obj, View view, int i, ImageView imageView, LinearLayout linearLayout, RecyclerView recyclerView, ActivityTopBinding activityTopBinding, ImageView imageView2, LinearLayout linearLayout2, LinearLayout linearLayout3, ProgressBar progressBar, CustomTextView customTextView, LinearLayout linearLayout4, TextView textView) {
        super(obj, view, i);
        this.camera = imageView;
        this.cameraSd = linearLayout;
        this.localAlbumList = recyclerView;
        this.localAlbumTop = activityTopBinding;
        this.memoryCard = imageView2;
        this.memoryCardLayout = linearLayout2;
        this.picProgress = linearLayout3;
        this.progressBar = progressBar;
        this.topFileList = customTextView;
        this.topListLayout = linearLayout4;
        this.topTimeList = textView;
    }

    public static ActivityLocalAlbumBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityLocalAlbumBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityLocalAlbumBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_local_album, viewGroup, z, obj);
    }

    public static ActivityLocalAlbumBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityLocalAlbumBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityLocalAlbumBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_local_album, null, false, obj);
    }

    public static ActivityLocalAlbumBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityLocalAlbumBinding bind(View view, Object obj) {
        return (ActivityLocalAlbumBinding) bind(obj, view, R.layout.activity_local_album);
    }
}
