package com.asdc.fushi.databinding;

import android.util.SparseIntArray;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.databinding.DataBindingComponent;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;
import com.asdc.fushi.widget.switchbutton.SwitchButton;

/* loaded from: classes.dex */
public class ActivityPrinterSettingsBindingImpl extends ActivityPrinterSettingsBinding {
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    private static final SparseIntArray sViewsWithIds;
    private long mDirtyFlags;
    private final RelativeLayout mboundView0;

    @Override // androidx.databinding.ViewDataBinding
    protected boolean onFieldChange(int i, Object obj, int i2) {
        return false;
    }

    @Override // androidx.databinding.ViewDataBinding
    public boolean setVariable(int i, Object obj) {
        return true;
    }

    static {
        SparseIntArray sparseIntArray = new SparseIntArray();
        sViewsWithIds = sparseIntArray;
        sparseIntArray.put(R.id.printer_settings_bottom, 1);
        sparseIntArray.put(R.id.version_text, 2);
        sparseIntArray.put(R.id.company_name, 3);
        sparseIntArray.put(R.id.textview_service_privacy, 4);
        sparseIntArray.put(R.id.textview_service_privacy_abstract, 5);
        sparseIntArray.put(R.id.textview_appendix1, 6);
        sparseIntArray.put(R.id.textview_appendix3, 7);
        sparseIntArray.put(R.id.switch_printer_type_layout, 8);
        sparseIntArray.put(R.id.switch_printer_type_text, 9);
        sparseIntArray.put(R.id.switch_printer_type_img, 10);
        sparseIntArray.put(R.id.switch_printer_layout, 11);
        sparseIntArray.put(R.id.switch_printer_text, 12);
        sparseIntArray.put(R.id.switch_printer_img, 13);
        sparseIntArray.put(R.id.wifi_setting_layout, 14);
        sparseIntArray.put(R.id.wifi_setting_text, 15);
        sparseIntArray.put(R.id.wifi_setting_img, 16);
        sparseIntArray.put(R.id.router_setting_layout, 17);
        sparseIntArray.put(R.id.router_setting_text, 18);
        sparseIntArray.put(R.id.router_setting_img, 19);
        sparseIntArray.put(R.id.auto_power_off_layout, 20);
        sparseIntArray.put(R.id.auto_power_off_text, 21);
        sparseIntArray.put(R.id.auto_power_off_image, 22);
        sparseIntArray.put(R.id.ribbon_reminding_layout, 23);
        sparseIntArray.put(R.id.ribbon_reminding, 24);
        sparseIntArray.put(R.id.aribbon_reminding_layout_img, 25);
        sparseIntArray.put(R.id.update_layout, 26);
        sparseIntArray.put(R.id.textView_update, 27);
        sparseIntArray.put(R.id.iv_update_image, 28);
        sparseIntArray.put(R.id.iv_update_j, 29);
        sparseIntArray.put(R.id.update_layout_roll, 30);
        sparseIntArray.put(R.id.textView_update_roll, 31);
        sparseIntArray.put(R.id.update_image_roll, 32);
        sparseIntArray.put(R.id.update_j_roll, 33);
        sparseIntArray.put(R.id.clean_mode_layout, 34);
        sparseIntArray.put(R.id.clean_mode_text, 35);
        sparseIntArray.put(R.id.clean_mode_img, 36);
        sparseIntArray.put(R.id.add_date_setting_layout, 37);
        sparseIntArray.put(R.id.add_date_setting_text, 38);
        sparseIntArray.put(R.id.add_date_setting_img, 39);
        sparseIntArray.put(R.id.i2_layout, 40);
        sparseIntArray.put(R.id.i2_switch, 41);
        sparseIntArray.put(R.id.help_layout, 42);
        sparseIntArray.put(R.id.help_text, 43);
        sparseIntArray.put(R.id.help_img, 44);
        sparseIntArray.put(R.id.clear_cache, 45);
        sparseIntArray.put(R.id.clear_text, 46);
        sparseIntArray.put(R.id.clear_image, 47);
        sparseIntArray.put(R.id.cach, 48);
        sparseIntArray.put(R.id.user_layout, 49);
        sparseIntArray.put(R.id.user_switch, 50);
        sparseIntArray.put(R.id.mobile_device_layout, 51);
        sparseIntArray.put(R.id.mobile_device_text, 52);
        sparseIntArray.put(R.id.mobile_device_img, 53);
    }

    public ActivityPrinterSettingsBindingImpl(DataBindingComponent dataBindingComponent, View view) {
        this(dataBindingComponent, view, mapBindings(dataBindingComponent, view, 54, sIncludes, sViewsWithIds));
    }

    private ActivityPrinterSettingsBindingImpl(DataBindingComponent dataBindingComponent, View view, Object[] objArr) {
        super(dataBindingComponent, view, 0, (ImageView) objArr[39], (RelativeLayout) objArr[37], (TextView) objArr[38], (ImageView) objArr[25], (ImageView) objArr[22], (RelativeLayout) objArr[20], (TextView) objArr[21], (TextView) objArr[48], (ImageView) objArr[36], (RelativeLayout) objArr[34], (TextView) objArr[35], (RelativeLayout) objArr[45], (ImageView) objArr[47], (TextView) objArr[46], (TextView) objArr[3], (ImageView) objArr[44], (RelativeLayout) objArr[42], (TextView) objArr[43], (RelativeLayout) objArr[40], (SwitchButton) objArr[41], (ImageView) objArr[28], (ImageView) objArr[29], (ImageView) objArr[53], (RelativeLayout) objArr[51], (TextView) objArr[52], (LinearLayout) objArr[1], (TextView) objArr[24], (RelativeLayout) objArr[23], (ImageView) objArr[19], (RelativeLayout) objArr[17], (TextView) objArr[18], (ImageView) objArr[13], (RelativeLayout) objArr[11], (TextView) objArr[12], (ImageView) objArr[10], (RelativeLayout) objArr[8], (TextView) objArr[9], (TextView) objArr[27], (TextView) objArr[31], (TextView) objArr[6], (TextView) objArr[7], (TextView) objArr[4], (TextView) objArr[5], (ImageView) objArr[32], (ImageView) objArr[33], (RelativeLayout) objArr[26], (RelativeLayout) objArr[30], (RelativeLayout) objArr[49], (SwitchButton) objArr[50], (TextView) objArr[2], (ImageView) objArr[16], (RelativeLayout) objArr[14], (TextView) objArr[15]);
        this.mDirtyFlags = -1L;
        RelativeLayout relativeLayout = (RelativeLayout) objArr[0];
        this.mboundView0 = relativeLayout;
        relativeLayout.setTag(null);
        setRootTag(view);
        invalidateAll();
    }

    @Override // androidx.databinding.ViewDataBinding
    public void invalidateAll() {
        synchronized (this) {
            this.mDirtyFlags = 1L;
        }
        requestRebind();
    }

    @Override // androidx.databinding.ViewDataBinding
    public boolean hasPendingBindings() {
        synchronized (this) {
            return this.mDirtyFlags != 0;
        }
    }

    @Override // androidx.databinding.ViewDataBinding
    protected void executeBindings() {
        synchronized (this) {
            this.mDirtyFlags = 0L;
        }
    }
}
