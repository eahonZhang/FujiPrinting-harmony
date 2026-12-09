package com.asdc.fushi.databinding;

import android.util.SparseIntArray;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.databinding.DataBindingComponent;
import androidx.databinding.ViewDataBinding;
import androidx.lifecycle.LifecycleOwner;
import com.asdc.fushi.R;
import com.asdc.fushi.widget.CustomViewPager;
import com.xinlan.imageeditlibrary.editimage.view.CropImageView;
import com.xinlan.imageeditlibrary.editimage.view.StickerView;
import com.xinlan.imageeditlibrary.editimage.view.imagezoom.ImageViewTouch;

/* loaded from: classes.dex */
public class ActivityIdPhotoEditLayoutBindingImpl extends ActivityIdPhotoEditLayoutBinding {
    private static final ViewDataBinding.IncludedLayouts sIncludes;
    private static final SparseIntArray sViewsWithIds;
    private long mDirtyFlags;
    private final RelativeLayout mboundView0;

    @Override // androidx.databinding.ViewDataBinding
    public boolean setVariable(int i, Object obj) {
        return true;
    }

    static {
        ViewDataBinding.IncludedLayouts includedLayouts = new ViewDataBinding.IncludedLayouts(19);
        sIncludes = includedLayouts;
        includedLayouts.setIncludes(0, new String[]{"activity_top"}, new int[]{1}, new int[]{R.layout.activity_top});
        SparseIntArray sparseIntArray = new SparseIntArray();
        sViewsWithIds = sparseIntArray;
        sparseIntArray.put(R.id.edit_image_layout, 2);
        sparseIntArray.put(R.id.edit_cancel_text, 3);
        sparseIntArray.put(R.id.edit_image_left, 4);
        sparseIntArray.put(R.id.edit_Custom_vp, 5);
        sparseIntArray.put(R.id.sticker_panel, 6);
        sparseIntArray.put(R.id.crop_panel, 7);
        sparseIntArray.put(R.id.edit_image_right, 8);
        sparseIntArray.put(R.id.edit_image_revoleTest, 9);
        sparseIntArray.put(R.id.edit_save_text, 10);
        sparseIntArray.put(R.id.loacl_edit_bottom, 11);
        sparseIntArray.put(R.id.edit_list_vp, 12);
        sparseIntArray.put(R.id.button_bottom, 13);
        sparseIntArray.put(R.id.edit_text_lv, 14);
        sparseIntArray.put(R.id.edit_text_bian, 15);
        sparseIntArray.put(R.id.edit_text_pan, 16);
        sparseIntArray.put(R.id.edit_text_moudle, 17);
        sparseIntArray.put(R.id.edit_text_replace_back, 18);
    }

    public ActivityIdPhotoEditLayoutBindingImpl(DataBindingComponent dataBindingComponent, View view) {
        this(dataBindingComponent, view, mapBindings(dataBindingComponent, view, 19, sIncludes, sViewsWithIds));
    }

    private ActivityIdPhotoEditLayoutBindingImpl(DataBindingComponent dataBindingComponent, View view, Object[] objArr) {
        super(dataBindingComponent, view, 1, (LinearLayout) objArr[13], (CropImageView) objArr[7], (LinearLayout) objArr[3], (ImageViewTouch) objArr[5], (RelativeLayout) objArr[2], (ImageView) objArr[4], (LinearLayout) objArr[9], (ImageView) objArr[8], (ActivityTopBinding) objArr[1], (CustomViewPager) objArr[12], (LinearLayout) objArr[10], (TextView) objArr[15], (TextView) objArr[14], (TextView) objArr[17], (TextView) objArr[16], (TextView) objArr[18], (RelativeLayout) objArr[11], (StickerView) objArr[6]);
        this.mDirtyFlags = -1L;
        setContainedBinding(this.editLayout);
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
        this.editLayout.invalidateAll();
        requestRebind();
    }

    @Override // androidx.databinding.ViewDataBinding
    public boolean hasPendingBindings() {
        synchronized (this) {
            if (this.mDirtyFlags != 0) {
                return true;
            }
            return this.editLayout.hasPendingBindings();
        }
    }

    @Override // androidx.databinding.ViewDataBinding
    public void setLifecycleOwner(LifecycleOwner lifecycleOwner) {
        super.setLifecycleOwner(lifecycleOwner);
        this.editLayout.setLifecycleOwner(lifecycleOwner);
    }

    @Override // androidx.databinding.ViewDataBinding
    protected boolean onFieldChange(int i, Object obj, int i2) {
        if (i != 0) {
            return false;
        }
        return onChangeEditLayout((ActivityTopBinding) obj, i2);
    }

    private boolean onChangeEditLayout(ActivityTopBinding activityTopBinding, int i) {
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
        executeBindingsOn(this.editLayout);
    }
}
