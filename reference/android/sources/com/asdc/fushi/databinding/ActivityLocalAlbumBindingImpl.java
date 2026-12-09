package com.asdc.fushi.databinding;

import android.util.SparseIntArray;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.databinding.DataBindingComponent;
import androidx.databinding.ViewDataBinding;
import androidx.lifecycle.LifecycleOwner;
import androidx.recyclerview.widget.RecyclerView;
import com.asdc.fushi.R;
import com.asdc.fushi.widget.CustomTextView;

/* loaded from: classes.dex */
public class ActivityLocalAlbumBindingImpl extends ActivityLocalAlbumBinding {
    private static final ViewDataBinding.IncludedLayouts sIncludes;
    private static final SparseIntArray sViewsWithIds;
    private long mDirtyFlags;
    private final RelativeLayout mboundView0;

    @Override // androidx.databinding.ViewDataBinding
    public boolean setVariable(int i, Object obj) {
        return true;
    }

    static {
        ViewDataBinding.IncludedLayouts includedLayouts = new ViewDataBinding.IncludedLayouts(12);
        sIncludes = includedLayouts;
        includedLayouts.setIncludes(0, new String[]{"activity_top"}, new int[]{1}, new int[]{R.layout.activity_top});
        SparseIntArray sparseIntArray = new SparseIntArray();
        sViewsWithIds = sparseIntArray;
        sparseIntArray.put(R.id.camera_sd, 2);
        sparseIntArray.put(R.id.camera, 3);
        sparseIntArray.put(R.id.memory_card_layout, 4);
        sparseIntArray.put(R.id.memory_card, 5);
        sparseIntArray.put(R.id.top_list_layout, 6);
        sparseIntArray.put(R.id.top_file_list, 7);
        sparseIntArray.put(R.id.top_time_list, 8);
        sparseIntArray.put(R.id.local_album_list, 9);
        sparseIntArray.put(R.id.pic_progress, 10);
        sparseIntArray.put(R.id.progress_bar, 11);
    }

    public ActivityLocalAlbumBindingImpl(DataBindingComponent dataBindingComponent, View view) {
        this(dataBindingComponent, view, mapBindings(dataBindingComponent, view, 12, sIncludes, sViewsWithIds));
    }

    private ActivityLocalAlbumBindingImpl(DataBindingComponent dataBindingComponent, View view, Object[] objArr) {
        super(dataBindingComponent, view, 1, (ImageView) objArr[3], (LinearLayout) objArr[2], (RecyclerView) objArr[9], (ActivityTopBinding) objArr[1], (ImageView) objArr[5], (LinearLayout) objArr[4], (LinearLayout) objArr[10], (ProgressBar) objArr[11], (CustomTextView) objArr[7], (LinearLayout) objArr[6], (TextView) objArr[8]);
        this.mDirtyFlags = -1L;
        setContainedBinding(this.localAlbumTop);
        RelativeLayout relativeLayout = (RelativeLayout) objArr[0];
        this.mboundView0 = relativeLayout;
        relativeLayout.setTag(null);
        setRootTag(view);
        invalidateAll();
    }

    @Override // androidx.databinding.ViewDataBinding
    public void invalidateAll() {
        synchronized (this) {
            this.mDirtyFlags = 2L;
        }
        this.localAlbumTop.invalidateAll();
        requestRebind();
    }

    @Override // androidx.databinding.ViewDataBinding
    public boolean hasPendingBindings() {
        synchronized (this) {
            if (this.mDirtyFlags != 0) {
                return true;
            }
            return this.localAlbumTop.hasPendingBindings();
        }
    }

    @Override // androidx.databinding.ViewDataBinding
    public void setLifecycleOwner(LifecycleOwner lifecycleOwner) {
        super.setLifecycleOwner(lifecycleOwner);
        this.localAlbumTop.setLifecycleOwner(lifecycleOwner);
    }

    @Override // androidx.databinding.ViewDataBinding
    protected boolean onFieldChange(int i, Object obj, int i2) {
        if (i != 0) {
            return false;
        }
        return onChangeLocalAlbumTop((ActivityTopBinding) obj, i2);
    }

    private boolean onChangeLocalAlbumTop(ActivityTopBinding activityTopBinding, int i) {
        if (i != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 1;
        }
        return true;
    }

    @Override // androidx.databinding.ViewDataBinding
    protected void executeBindings() {
        synchronized (this) {
            this.mDirtyFlags = 0L;
        }
        executeBindingsOn(this.localAlbumTop);
    }
}
