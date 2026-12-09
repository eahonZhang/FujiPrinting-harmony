package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public abstract class LocalAlbumDetailBinding extends ViewDataBinding {
    public final GridView albumDetailGridview;
    public final ActivityTopBinding localAlbumDetailTop;
    public final LinearLayout picProgress;
    public final ImageView progressBar;
    public final TextView progressText;

    /* JADX INFO: Access modifiers changed from: protected */
    public LocalAlbumDetailBinding(Object obj, View view, int i, GridView gridView, ActivityTopBinding activityTopBinding, LinearLayout linearLayout, ImageView imageView, TextView textView) {
        super(obj, view, i);
        this.albumDetailGridview = gridView;
        this.localAlbumDetailTop = activityTopBinding;
        this.picProgress = linearLayout;
        this.progressBar = imageView;
        this.progressText = textView;
    }

    public static LocalAlbumDetailBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static LocalAlbumDetailBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (LocalAlbumDetailBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.local_album_detail, viewGroup, z, obj);
    }

    public static LocalAlbumDetailBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static LocalAlbumDetailBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (LocalAlbumDetailBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.local_album_detail, null, false, obj);
    }

    public static LocalAlbumDetailBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static LocalAlbumDetailBinding bind(View view, Object obj) {
        return (LocalAlbumDetailBinding) bind(obj, view, R.layout.local_album_detail);
    }
}
