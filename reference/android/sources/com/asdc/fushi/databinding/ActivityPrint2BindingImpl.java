package com.asdc.fushi.databinding;

import android.util.SparseIntArray;
import android.view.View;
import android.widget.GridView;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import androidx.databinding.DataBindingComponent;
import androidx.databinding.ViewDataBinding;
import androidx.lifecycle.LifecycleOwner;
import com.asdc.fushi.R;
import com.asdc.fushi.widget.switchbutton.SwitchButton;

/* loaded from: classes.dex */
public class ActivityPrint2BindingImpl extends ActivityPrint2Binding {
    private static final ViewDataBinding.IncludedLayouts sIncludes;
    private static final SparseIntArray sViewsWithIds;
    private long mDirtyFlags;
    private final LinearLayout mboundView0;

    @Override // androidx.databinding.ViewDataBinding
    public boolean setVariable(int i, Object obj) {
        return true;
    }

    static {
        ViewDataBinding.IncludedLayouts includedLayouts = new ViewDataBinding.IncludedLayouts(38);
        sIncludes = includedLayouts;
        includedLayouts.setIncludes(0, new String[]{"activity_top"}, new int[]{1}, new int[]{R.layout.activity_top});
        SparseIntArray sparseIntArray = new SparseIntArray();
        sViewsWithIds = sparseIntArray;
        sparseIntArray.put(R.id.scrollView_layout, 2);
        sparseIntArray.put(R.id.print_list, 3);
        sparseIntArray.put(R.id.add_date_layout, 4);
        sparseIntArray.put(R.id.add_date_button, 5);
        sparseIntArray.put(R.id.layout_photo_coloring, 6);
        sparseIntArray.put(R.id.photo_coloring, 7);
        sparseIntArray.put(R.id.scenery, 8);
        sparseIntArray.put(R.id.figure, 9);
        sparseIntArray.put(R.id.layout_photo_surface, 10);
        sparseIntArray.put(R.id.photo_surface, 11);
        sparseIntArray.put(R.id.smooth, 12);
        sparseIntArray.put(R.id.suede, 13);
        sparseIntArray.put(R.id.layout_photo_surface_split, 14);
        sparseIntArray.put(R.id.layout_photo_quality, 15);
        sparseIntArray.put(R.id.photo_quality, 16);
        sparseIntArray.put(R.id.normal, 17);
        sparseIntArray.put(R.id.fine, 18);
        sparseIntArray.put(R.id.fine_quality_explain_image, 19);
        sparseIntArray.put(R.id.layout_photo_quality_split, 20);
        sparseIntArray.put(R.id.quick_print_settings, 21);
        sparseIntArray.put(R.id.print_sheets_text, 22);
        sparseIntArray.put(R.id.reduce, 23);
        sparseIntArray.put(R.id.print_copies_text, 24);
        sparseIntArray.put(R.id.add, 25);
        sparseIntArray.put(R.id.general_files, 26);
        sparseIntArray.put(R.id.total_files, 27);
        sparseIntArray.put(R.id.total_sheets, 28);
        sparseIntArray.put(R.id.print_state, 29);
        sparseIntArray.put(R.id.send_sheets, 30);
        sparseIntArray.put(R.id.progress_layout, 31);
        sparseIntArray.put(R.id.progress_bar, 32);
        sparseIntArray.put(R.id.cancel, 33);
        sparseIntArray.put(R.id.print, 34);
        sparseIntArray.put(R.id.print_image, 35);
        sparseIntArray.put(R.id.is_save_picture_layout, 36);
        sparseIntArray.put(R.id.is_save_picture_button, 37);
    }

    public ActivityPrint2BindingImpl(DataBindingComponent dataBindingComponent, View view) {
        this(dataBindingComponent, view, mapBindings(dataBindingComponent, view, 38, sIncludes, sViewsWithIds));
    }

    private ActivityPrint2BindingImpl(DataBindingComponent dataBindingComponent, View view, Object[] objArr) {
        super(dataBindingComponent, view, 1, (ImageView) objArr[25], (SwitchButton) objArr[5], (LinearLayout) objArr[4], (ImageView) objArr[33], (RadioButton) objArr[9], (RadioButton) objArr[18], (ImageView) objArr[19], (LinearLayout) objArr[26], (SwitchButton) objArr[37], (LinearLayout) objArr[36], (LinearLayout) objArr[6], (LinearLayout) objArr[15], (View) objArr[20], (LinearLayout) objArr[10], (View) objArr[14], (RadioButton) objArr[17], (RadioGroup) objArr[7], (LinearLayout) objArr[16], (RadioGroup) objArr[11], (LinearLayout) objArr[34], (TextView) objArr[24], (ImageView) objArr[35], (GridView) objArr[3], (TextView) objArr[22], (TextView) objArr[29], (ActivityTopBinding) objArr[1], (ImageView) objArr[32], (LinearLayout) objArr[31], (LinearLayout) objArr[21], (ImageView) objArr[23], (RadioButton) objArr[8], (HorizontalScrollView) objArr[2], (TextView) objArr[30], (RadioButton) objArr[12], (RadioButton) objArr[13], (TextView) objArr[27], (TextView) objArr[28]);
        this.mDirtyFlags = -1L;
        LinearLayout linearLayout = (LinearLayout) objArr[0];
        this.mboundView0 = linearLayout;
        linearLayout.setTag(null);
        setContainedBinding(this.printTop);
        setRootTag(view);
        invalidateAll();
    }

    @Override // androidx.databinding.ViewDataBinding
    public void invalidateAll() {
        synchronized (this) {
            this.mDirtyFlags = 2L;
        }
        this.printTop.invalidateAll();
        requestRebind();
    }

    @Override // androidx.databinding.ViewDataBinding
    public boolean hasPendingBindings() {
        synchronized (this) {
            if (this.mDirtyFlags != 0) {
                return true;
            }
            return this.printTop.hasPendingBindings();
        }
    }

    @Override // androidx.databinding.ViewDataBinding
    public void setLifecycleOwner(LifecycleOwner lifecycleOwner) {
        super.setLifecycleOwner(lifecycleOwner);
        this.printTop.setLifecycleOwner(lifecycleOwner);
    }

    @Override // androidx.databinding.ViewDataBinding
    protected boolean onFieldChange(int i, Object obj, int i2) {
        if (i != 0) {
            return false;
        }
        return onChangePrintTop((ActivityTopBinding) obj, i2);
    }

    private boolean onChangePrintTop(ActivityTopBinding activityTopBinding, int i) {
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
        executeBindingsOn(this.printTop);
    }
}
