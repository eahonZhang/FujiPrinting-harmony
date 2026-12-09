package com.asdc.fushi.databinding;

import android.util.SparseIntArray;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.databinding.DataBindingComponent;
import androidx.databinding.ViewDataBinding;
import androidx.lifecycle.LifecycleOwner;
import com.asdc.fushi.R;
import com.asdc.fushi.widget.switchbutton.SwitchButton;

/* loaded from: classes.dex */
public class ActivityAutoPoweroffSettingBindingImpl extends ActivityAutoPoweroffSettingBinding {
    private static final ViewDataBinding.IncludedLayouts sIncludes;
    private static final SparseIntArray sViewsWithIds;
    private long mDirtyFlags;
    private final LinearLayout mboundView0;

    @Override // androidx.databinding.ViewDataBinding
    public boolean setVariable(int i, Object obj) {
        return true;
    }

    static {
        ViewDataBinding.IncludedLayouts includedLayouts = new ViewDataBinding.IncludedLayouts(15);
        sIncludes = includedLayouts;
        includedLayouts.setIncludes(0, new String[]{"activity_top"}, new int[]{1}, new int[]{R.layout.activity_top});
        SparseIntArray sparseIntArray = new SparseIntArray();
        sViewsWithIds = sparseIntArray;
        sparseIntArray.put(R.id.auto_power_off_layout, 2);
        sparseIntArray.put(R.id.auto_power_off, 3);
        sparseIntArray.put(R.id.auto_power_off_switch, 4);
        sparseIntArray.put(R.id.auto_power_off_time, 5);
        sparseIntArray.put(R.id.layout_twenty_minute, 6);
        sparseIntArray.put(R.id.twenty_minute, 7);
        sparseIntArray.put(R.id.twenty_minute_switch, 8);
        sparseIntArray.put(R.id.layout_sixty_minute, 9);
        sparseIntArray.put(R.id.sixty_minute, 10);
        sparseIntArray.put(R.id.sixty_minute_switch, 11);
        sparseIntArray.put(R.id.disconnect_text, 12);
        sparseIntArray.put(R.id.auto_power_off_confim_layout, 13);
        sparseIntArray.put(R.id.auto_power_off_confirm, 14);
    }

    public ActivityAutoPoweroffSettingBindingImpl(DataBindingComponent dataBindingComponent, View view) {
        this(dataBindingComponent, view, mapBindings(dataBindingComponent, view, 15, sIncludes, sViewsWithIds));
    }

    private ActivityAutoPoweroffSettingBindingImpl(DataBindingComponent dataBindingComponent, View view, Object[] objArr) {
        super(dataBindingComponent, view, 1, (TextView) objArr[3], (LinearLayout) objArr[13], (Button) objArr[14], (RelativeLayout) objArr[2], (SwitchButton) objArr[4], (LinearLayout) objArr[5], (TextView) objArr[12], (RelativeLayout) objArr[9], (RelativeLayout) objArr[6], (ActivityTopBinding) objArr[1], (TextView) objArr[10], (SwitchButton) objArr[11], (TextView) objArr[7], (SwitchButton) objArr[8]);
        this.mDirtyFlags = -1L;
        LinearLayout linearLayout = (LinearLayout) objArr[0];
        this.mboundView0 = linearLayout;
        linearLayout.setTag(null);
        setContainedBinding(this.mobileDeviceTop);
        setRootTag(view);
        invalidateAll();
    }

    @Override // androidx.databinding.ViewDataBinding
    public void invalidateAll() {
        synchronized (this) {
            this.mDirtyFlags = 2L;
        }
        this.mobileDeviceTop.invalidateAll();
        requestRebind();
    }

    @Override // androidx.databinding.ViewDataBinding
    public boolean hasPendingBindings() {
        synchronized (this) {
            if (this.mDirtyFlags != 0) {
                return true;
            }
            return this.mobileDeviceTop.hasPendingBindings();
        }
    }

    @Override // androidx.databinding.ViewDataBinding
    public void setLifecycleOwner(LifecycleOwner lifecycleOwner) {
        super.setLifecycleOwner(lifecycleOwner);
        this.mobileDeviceTop.setLifecycleOwner(lifecycleOwner);
    }

    @Override // androidx.databinding.ViewDataBinding
    protected boolean onFieldChange(int i, Object obj, int i2) {
        if (i != 0) {
            return false;
        }
        return onChangeMobileDeviceTop((ActivityTopBinding) obj, i2);
    }

    private boolean onChangeMobileDeviceTop(ActivityTopBinding activityTopBinding, int i) {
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
        executeBindingsOn(this.mobileDeviceTop);
    }
}
