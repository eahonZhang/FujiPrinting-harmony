package com.asdc.fushi.databinding;

import android.util.SparseIntArray;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.databinding.DataBindingComponent;
import androidx.databinding.ViewDataBinding;
import androidx.lifecycle.LifecycleOwner;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public class ActivityWifiSettingsBindingImpl extends ActivityWifiSettingsBinding {
    private static final ViewDataBinding.IncludedLayouts sIncludes;
    private static final SparseIntArray sViewsWithIds;
    private long mDirtyFlags;
    private final LinearLayout mboundView0;

    @Override // androidx.databinding.ViewDataBinding
    public boolean setVariable(int i, Object obj) {
        return true;
    }

    static {
        ViewDataBinding.IncludedLayouts includedLayouts = new ViewDataBinding.IncludedLayouts(17);
        sIncludes = includedLayouts;
        includedLayouts.setIncludes(0, new String[]{"activity_top"}, new int[]{1}, new int[]{R.layout.activity_top});
        SparseIntArray sparseIntArray = new SparseIntArray();
        sViewsWithIds = sparseIntArray;
        sparseIntArray.put(R.id.wifi_settings_edit, 2);
        sparseIntArray.put(R.id.wifi_settings_edit_wifi, 3);
        sparseIntArray.put(R.id.wifi_setting_printer_ssid_label, 4);
        sparseIntArray.put(R.id.wifi_setting_printer_ssid, 5);
        sparseIntArray.put(R.id.wifi_setting_printer_pwd_label, 6);
        sparseIntArray.put(R.id.wifi_setting_printer_pwd, 7);
        sparseIntArray.put(R.id.wifi_setting_printer_pwd_tip, 8);
        sparseIntArray.put(R.id.wifi_setting_printer_confirm, 9);
        sparseIntArray.put(R.id.wifi_settings_edit_nfc, 10);
        sparseIntArray.put(R.id.nfc_ssid_text_label, 11);
        sparseIntArray.put(R.id.nfc_ssid_text, 12);
        sparseIntArray.put(R.id.nfc_psd_label, 13);
        sparseIntArray.put(R.id.nfc_psd, 14);
        sparseIntArray.put(R.id.nfc_pwd_tip, 15);
        sparseIntArray.put(R.id.nfc_confirm, 16);
    }

    public ActivityWifiSettingsBindingImpl(DataBindingComponent dataBindingComponent, View view) {
        this(dataBindingComponent, view, mapBindings(dataBindingComponent, view, 17, sIncludes, sViewsWithIds));
    }

    private ActivityWifiSettingsBindingImpl(DataBindingComponent dataBindingComponent, View view, Object[] objArr) {
        super(dataBindingComponent, view, 1, (Button) objArr[16], (EditText) objArr[14], (TextView) objArr[13], (TextView) objArr[15], (EditText) objArr[12], (TextView) objArr[11], (Button) objArr[9], (EditText) objArr[7], (TextView) objArr[6], (TextView) objArr[8], (EditText) objArr[5], (TextView) objArr[4], (LinearLayout) objArr[2], (RelativeLayout) objArr[10], (RelativeLayout) objArr[3], (ActivityTopBinding) objArr[1]);
        this.mDirtyFlags = -1L;
        LinearLayout linearLayout = (LinearLayout) objArr[0];
        this.mboundView0 = linearLayout;
        linearLayout.setTag(null);
        setContainedBinding(this.wifiSettingsTop);
        setRootTag(view);
        invalidateAll();
    }

    @Override // androidx.databinding.ViewDataBinding
    public void invalidateAll() {
        synchronized (this) {
            this.mDirtyFlags = 2L;
        }
        this.wifiSettingsTop.invalidateAll();
        requestRebind();
    }

    @Override // androidx.databinding.ViewDataBinding
    public boolean hasPendingBindings() {
        synchronized (this) {
            if (this.mDirtyFlags != 0) {
                return true;
            }
            return this.wifiSettingsTop.hasPendingBindings();
        }
    }

    @Override // androidx.databinding.ViewDataBinding
    public void setLifecycleOwner(LifecycleOwner lifecycleOwner) {
        super.setLifecycleOwner(lifecycleOwner);
        this.wifiSettingsTop.setLifecycleOwner(lifecycleOwner);
    }

    @Override // androidx.databinding.ViewDataBinding
    protected boolean onFieldChange(int i, Object obj, int i2) {
        if (i != 0) {
            return false;
        }
        return onChangeWifiSettingsTop((ActivityTopBinding) obj, i2);
    }

    private boolean onChangeWifiSettingsTop(ActivityTopBinding activityTopBinding, int i) {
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
        executeBindingsOn(this.wifiSettingsTop);
    }
}
