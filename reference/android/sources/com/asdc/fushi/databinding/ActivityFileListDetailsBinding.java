package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public abstract class ActivityFileListDetailsBinding extends ViewDataBinding {
    public final GridView fileListDetails;
    public final ActivityTopBinding fileListDetailsTop;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityFileListDetailsBinding(Object obj, View view, int i, GridView gridView, ActivityTopBinding activityTopBinding) {
        super(obj, view, i);
        this.fileListDetails = gridView;
        this.fileListDetailsTop = activityTopBinding;
    }

    public static ActivityFileListDetailsBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityFileListDetailsBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityFileListDetailsBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_file_list_details, viewGroup, z, obj);
    }

    public static ActivityFileListDetailsBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityFileListDetailsBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityFileListDetailsBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_file_list_details, null, false, obj);
    }

    public static ActivityFileListDetailsBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityFileListDetailsBinding bind(View view, Object obj) {
        return (ActivityFileListDetailsBinding) bind(obj, view, R.layout.activity_file_list_details);
    }
}
