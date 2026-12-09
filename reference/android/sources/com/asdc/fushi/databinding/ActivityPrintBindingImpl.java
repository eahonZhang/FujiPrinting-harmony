package com.asdc.fushi.databinding;

import android.util.SparseIntArray;
import android.view.View;
import android.widget.Button;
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
import com.asdc.fushi.widget.CustomTextView;
import com.asdc.fushi.widget.switchbutton.SwitchButton;

/* loaded from: classes.dex */
public class ActivityPrintBindingImpl extends ActivityPrintBinding {
    private static final ViewDataBinding.IncludedLayouts sIncludes;
    private static final SparseIntArray sViewsWithIds;
    private long mDirtyFlags;

    @Override // androidx.databinding.ViewDataBinding
    public boolean setVariable(int i, Object obj) {
        return true;
    }

    static {
        ViewDataBinding.IncludedLayouts includedLayouts = new ViewDataBinding.IncludedLayouts(32);
        sIncludes = includedLayouts;
        includedLayouts.setIncludes(0, new String[]{"activity_top_print"}, new int[]{1}, new int[]{R.layout.activity_top_print});
        SparseIntArray sparseIntArray = new SparseIntArray();
        sViewsWithIds = sparseIntArray;
        sparseIntArray.put(R.id.add_date_layout, 2);
        sparseIntArray.put(R.id.add_date_button, 3);
        sparseIntArray.put(R.id.scrollView_layout, 4);
        sparseIntArray.put(R.id.print_list, 5);
        sparseIntArray.put(R.id.scrollView_layout_divide, 6);
        sparseIntArray.put(R.id.tv_pager_size, 7);
        sparseIntArray.put(R.id.layout_photo_surface, 8);
        sparseIntArray.put(R.id.photo_surface, 9);
        sparseIntArray.put(R.id.smooth, 10);
        sparseIntArray.put(R.id.suede, 11);
        sparseIntArray.put(R.id.layout_photo_quality, 12);
        sparseIntArray.put(R.id.photo_quality, 13);
        sparseIntArray.put(R.id.normal, 14);
        sparseIntArray.put(R.id.fine, 15);
        sparseIntArray.put(R.id.fine_quality_explain_image, 16);
        sparseIntArray.put(R.id.quick_print_settings, 17);
        sparseIntArray.put(R.id.print_sheets_text, 18);
        sparseIntArray.put(R.id.reduce, 19);
        sparseIntArray.put(R.id.print_copies_text, 20);
        sparseIntArray.put(R.id.add, 21);
        sparseIntArray.put(R.id.general_files, 22);
        sparseIntArray.put(R.id.total_files, 23);
        sparseIntArray.put(R.id.total_sheets, 24);
        sparseIntArray.put(R.id.print_state, 25);
        sparseIntArray.put(R.id.send_sheets, 26);
        sparseIntArray.put(R.id.progress_layout, 27);
        sparseIntArray.put(R.id.progress_bar, 28);
        sparseIntArray.put(R.id.is_save_picture_layout, 29);
        sparseIntArray.put(R.id.is_save_picture_button, 30);
        sparseIntArray.put(R.id.print, 31);
    }

    public ActivityPrintBindingImpl(DataBindingComponent dataBindingComponent, View view) {
        this(dataBindingComponent, view, mapBindings(dataBindingComponent, view, 32, sIncludes, sViewsWithIds));
    }

    private ActivityPrintBindingImpl(DataBindingComponent dataBindingComponent, View view, Object[] objArr) {
        super(dataBindingComponent, view, 1, (ImageView) objArr[21], (CustomTextView) objArr[3], (LinearLayout) objArr[2], (RadioButton) objArr[15], (ImageView) objArr[16], (LinearLayout) objArr[22], (SwitchButton) objArr[30], (LinearLayout) objArr[29], (LinearLayout) objArr[12], (LinearLayout) objArr[8], (LinearLayout) objArr[0], (RadioButton) objArr[14], (LinearLayout) objArr[13], (RadioGroup) objArr[9], (Button) objArr[31], (TextView) objArr[20], (GridView) objArr[5], (TextView) objArr[18], (TextView) objArr[25], (ActivityTopPrintBinding) objArr[1], (ImageView) objArr[28], (LinearLayout) objArr[27], (LinearLayout) objArr[17], (ImageView) objArr[19], (HorizontalScrollView) objArr[4], (View) objArr[6], (TextView) objArr[26], (RadioButton) objArr[10], (RadioButton) objArr[11], (TextView) objArr[23], (TextView) objArr[24], (TextView) objArr[7]);
        this.mDirtyFlags = -1L;
        this.mainView.setTag(null);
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
        return onChangePrintTop((ActivityTopPrintBinding) obj, i2);
    }

    private boolean onChangePrintTop(ActivityTopPrintBinding activityTopPrintBinding, int i) {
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
