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

/* loaded from: classes.dex */
public class FragmentMainBindingImpl extends FragmentMainBinding {
    private static final ViewDataBinding.IncludedLayouts sIncludes;
    private static final SparseIntArray sViewsWithIds;
    private long mDirtyFlags;
    private final RelativeLayout mboundView0;

    @Override // androidx.databinding.ViewDataBinding
    public boolean setVariable(int i, Object obj) {
        return true;
    }

    static {
        ViewDataBinding.IncludedLayouts includedLayouts = new ViewDataBinding.IncludedLayouts(22);
        sIncludes = includedLayouts;
        includedLayouts.setIncludes(0, new String[]{"activity_top_main2"}, new int[]{1}, new int[]{R.layout.activity_top_main2});
        SparseIntArray sparseIntArray = new SparseIntArray();
        sViewsWithIds = sparseIntArray;
        sparseIntArray.put(R.id.main_fragment_layout, 2);
        sparseIntArray.put(R.id.rapid_printing, 3);
        sparseIntArray.put(R.id.general_printing, 4);
        sparseIntArray.put(R.id.document_printing, 5);
        sparseIntArray.put(R.id.stencil_printing, 6);
        sparseIntArray.put(R.id.layout_bottom, 7);
        sparseIntArray.put(R.id.printer_state, 8);
        sparseIntArray.put(R.id.printer_state_tip, 9);
        sparseIntArray.put(R.id.printer_state_image, 10);
        sparseIntArray.put(R.id.main_help_layout, 11);
        sparseIntArray.put(R.id.main_help_rapid_img, 12);
        sparseIntArray.put(R.id.main_help_rapid_title, 13);
        sparseIntArray.put(R.id.main_help_rapid_text, 14);
        sparseIntArray.put(R.id.main_help_general_img, 15);
        sparseIntArray.put(R.id.main_help_general_title, 16);
        sparseIntArray.put(R.id.main_help_stencil_img, 17);
        sparseIntArray.put(R.id.main_help_stencil_title, 18);
        sparseIntArray.put(R.id.main_help_stencil_text, 19);
        sparseIntArray.put(R.id.main_help_document_img, 20);
        sparseIntArray.put(R.id.main_help_document_title, 21);
    }

    public FragmentMainBindingImpl(DataBindingComponent dataBindingComponent, View view) {
        this(dataBindingComponent, view, mapBindings(dataBindingComponent, view, 22, sIncludes, sViewsWithIds));
    }

    private FragmentMainBindingImpl(DataBindingComponent dataBindingComponent, View view, Object[] objArr) {
        super(dataBindingComponent, view, 1, (LinearLayout) objArr[5], (LinearLayout) objArr[4], (RelativeLayout) objArr[7], (RelativeLayout) objArr[2], (ImageView) objArr[20], (TextView) objArr[21], (ImageView) objArr[15], (TextView) objArr[16], (LinearLayout) objArr[11], (ImageView) objArr[12], (TextView) objArr[14], (TextView) objArr[13], (ImageView) objArr[17], (TextView) objArr[19], (TextView) objArr[18], (ActivityTopMain2Binding) objArr[1], (TextView) objArr[8], (ImageView) objArr[10], (TextView) objArr[9], (LinearLayout) objArr[3], (LinearLayout) objArr[6]);
        this.mDirtyFlags = -1L;
        setContainedBinding(this.mainTop);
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
        this.mainTop.invalidateAll();
        requestRebind();
    }

    @Override // androidx.databinding.ViewDataBinding
    public boolean hasPendingBindings() {
        synchronized (this) {
            if (this.mDirtyFlags != 0) {
                return true;
            }
            return this.mainTop.hasPendingBindings();
        }
    }

    @Override // androidx.databinding.ViewDataBinding
    public void setLifecycleOwner(LifecycleOwner lifecycleOwner) {
        super.setLifecycleOwner(lifecycleOwner);
        this.mainTop.setLifecycleOwner(lifecycleOwner);
    }

    @Override // androidx.databinding.ViewDataBinding
    protected boolean onFieldChange(int i, Object obj, int i2) {
        if (i != 0) {
            return false;
        }
        return onChangeMainTop((ActivityTopMain2Binding) obj, i2);
    }

    private boolean onChangeMainTop(ActivityTopMain2Binding activityTopMain2Binding, int i) {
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
        executeBindingsOn(this.mainTop);
    }
}
