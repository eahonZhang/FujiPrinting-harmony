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
public class FragmentMainNew2BindingImpl extends FragmentMainNew2Binding {
    private static final ViewDataBinding.IncludedLayouts sIncludes;
    private static final SparseIntArray sViewsWithIds;
    private long mDirtyFlags;
    private final RelativeLayout mboundView0;

    @Override // androidx.databinding.ViewDataBinding
    public boolean setVariable(int i, Object obj) {
        return true;
    }

    static {
        ViewDataBinding.IncludedLayouts includedLayouts = new ViewDataBinding.IncludedLayouts(29);
        sIncludes = includedLayouts;
        includedLayouts.setIncludes(0, new String[]{"activity_top_main2"}, new int[]{1}, new int[]{R.layout.activity_top_main2});
        SparseIntArray sparseIntArray = new SparseIntArray();
        sViewsWithIds = sparseIntArray;
        sparseIntArray.put(R.id.main_fragment_layout, 2);
        sparseIntArray.put(R.id.printing_layout, 3);
        sparseIntArray.put(R.id.general_printing, 4);
        sparseIntArray.put(R.id.puzzle_printing, 5);
        sparseIntArray.put(R.id.imageView2, 6);
        sparseIntArray.put(R.id.textView7, 7);
        sparseIntArray.put(R.id.printing_layouts, 8);
        sparseIntArray.put(R.id.rapid_printing, 9);
        sparseIntArray.put(R.id.document_printing, 10);
        sparseIntArray.put(R.id.stencil_printing, 11);
        sparseIntArray.put(R.id.printer_state_image, 12);
        sparseIntArray.put(R.id.layout_bottom, 13);
        sparseIntArray.put(R.id.printer_state, 14);
        sparseIntArray.put(R.id.printer_state_tip, 15);
        sparseIntArray.put(R.id.main_help_layout, 16);
        sparseIntArray.put(R.id.main_help_general_img, 17);
        sparseIntArray.put(R.id.main_help_general_title, 18);
        sparseIntArray.put(R.id.main_help_puzzle_img, 19);
        sparseIntArray.put(R.id.main_help_puzzle_title, 20);
        sparseIntArray.put(R.id.main_help_rapid_img, 21);
        sparseIntArray.put(R.id.main_help_rapid_title, 22);
        sparseIntArray.put(R.id.main_help_rapid_text, 23);
        sparseIntArray.put(R.id.main_help_stencil_img, 24);
        sparseIntArray.put(R.id.main_help_stencil_title, 25);
        sparseIntArray.put(R.id.main_help_stencil_text, 26);
        sparseIntArray.put(R.id.main_help_document_img, 27);
        sparseIntArray.put(R.id.main_help_document_title, 28);
    }

    public FragmentMainNew2BindingImpl(DataBindingComponent dataBindingComponent, View view) {
        this(dataBindingComponent, view, mapBindings(dataBindingComponent, view, 29, sIncludes, sViewsWithIds));
    }

    private FragmentMainNew2BindingImpl(DataBindingComponent dataBindingComponent, View view, Object[] objArr) {
        super(dataBindingComponent, view, 1, (LinearLayout) objArr[10], (LinearLayout) objArr[4], (ImageView) objArr[6], (RelativeLayout) objArr[13], (LinearLayout) objArr[2], (LinearLayout) objArr[27], (TextView) objArr[28], (LinearLayout) objArr[17], (TextView) objArr[18], (LinearLayout) objArr[16], (LinearLayout) objArr[19], (TextView) objArr[20], (LinearLayout) objArr[21], (TextView) objArr[23], (TextView) objArr[22], (LinearLayout) objArr[24], (TextView) objArr[26], (TextView) objArr[25], (ActivityTopMain2Binding) objArr[1], (TextView) objArr[14], (ImageView) objArr[12], (TextView) objArr[15], (LinearLayout) objArr[3], (LinearLayout) objArr[8], (LinearLayout) objArr[5], (LinearLayout) objArr[9], (LinearLayout) objArr[11], (TextView) objArr[7]);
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
