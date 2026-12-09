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
public class FragmentMainNew3BindingImpl extends FragmentMainNew3Binding {
    private static final ViewDataBinding.IncludedLayouts sIncludes;
    private static final SparseIntArray sViewsWithIds;
    private long mDirtyFlags;
    private final RelativeLayout mboundView0;

    @Override // androidx.databinding.ViewDataBinding
    public boolean setVariable(int i, Object obj) {
        return true;
    }

    static {
        ViewDataBinding.IncludedLayouts includedLayouts = new ViewDataBinding.IncludedLayouts(33);
        sIncludes = includedLayouts;
        includedLayouts.setIncludes(0, new String[]{"activity_top_main3"}, new int[]{1}, new int[]{R.layout.activity_top_main3});
        SparseIntArray sparseIntArray = new SparseIntArray();
        sViewsWithIds = sparseIntArray;
        sparseIntArray.put(R.id.layout_paper_size, 2);
        sparseIntArray.put(R.id.txt_paper_size_tip, 3);
        sparseIntArray.put(R.id.txt_paper_size_3, 4);
        sparseIntArray.put(R.id.txt_paper_size_6, 5);
        sparseIntArray.put(R.id.main_fragment_layout, 6);
        sparseIntArray.put(R.id.printing_layout, 7);
        sparseIntArray.put(R.id.general_printing, 8);
        sparseIntArray.put(R.id.puzzle_printing, 9);
        sparseIntArray.put(R.id.textView7, 10);
        sparseIntArray.put(R.id.printing_layouts, 11);
        sparseIntArray.put(R.id.document_printing, 12);
        sparseIntArray.put(R.id.stencil_printing, 13);
        sparseIntArray.put(R.id.layout_printer_state, 14);
        sparseIntArray.put(R.id.printer_state_image, 15);
        sparseIntArray.put(R.id.printer_state, 16);
        sparseIntArray.put(R.id.printer_state_tip, 17);
        sparseIntArray.put(R.id.layout_bottom, 18);
        sparseIntArray.put(R.id.logo_princiao, 19);
        sparseIntArray.put(R.id.main_help_layout, 20);
        sparseIntArray.put(R.id.main_help_general_img, 21);
        sparseIntArray.put(R.id.main_help_general_title, 22);
        sparseIntArray.put(R.id.main_help_puzzle_img, 23);
        sparseIntArray.put(R.id.main_help_puzzle_title, 24);
        sparseIntArray.put(R.id.main_help_rapid_img, 25);
        sparseIntArray.put(R.id.main_help_rapid_title, 26);
        sparseIntArray.put(R.id.main_help_rapid_text, 27);
        sparseIntArray.put(R.id.main_help_stencil_img, 28);
        sparseIntArray.put(R.id.main_help_stencil_title, 29);
        sparseIntArray.put(R.id.main_help_stencil_text, 30);
        sparseIntArray.put(R.id.main_help_document_img, 31);
        sparseIntArray.put(R.id.main_help_document_title, 32);
    }

    public FragmentMainNew3BindingImpl(DataBindingComponent dataBindingComponent, View view) {
        this(dataBindingComponent, view, mapBindings(dataBindingComponent, view, 33, sIncludes, sViewsWithIds));
    }

    private FragmentMainNew3BindingImpl(DataBindingComponent dataBindingComponent, View view, Object[] objArr) {
        super(dataBindingComponent, view, 1, (LinearLayout) objArr[12], (LinearLayout) objArr[8], (RelativeLayout) objArr[18], (RelativeLayout) objArr[2], (LinearLayout) objArr[14], (ImageView) objArr[19], (LinearLayout) objArr[6], (LinearLayout) objArr[31], (TextView) objArr[32], (LinearLayout) objArr[21], (TextView) objArr[22], (LinearLayout) objArr[20], (LinearLayout) objArr[23], (TextView) objArr[24], (LinearLayout) objArr[25], (TextView) objArr[27], (TextView) objArr[26], (LinearLayout) objArr[28], (TextView) objArr[30], (TextView) objArr[29], (ActivityTopMain3Binding) objArr[1], (TextView) objArr[16], (ImageView) objArr[15], (TextView) objArr[17], (LinearLayout) objArr[7], (LinearLayout) objArr[11], (LinearLayout) objArr[9], (LinearLayout) objArr[13], (TextView) objArr[10], (TextView) objArr[4], (TextView) objArr[5], (TextView) objArr[3]);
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
        return onChangeMainTop((ActivityTopMain3Binding) obj, i2);
    }

    private boolean onChangeMainTop(ActivityTopMain3Binding activityTopMain3Binding, int i) {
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
