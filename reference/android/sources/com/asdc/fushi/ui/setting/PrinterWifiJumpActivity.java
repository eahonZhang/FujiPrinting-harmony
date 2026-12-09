package com.asdc.fushi.ui.setting;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import androidx.databinding.DataBindingUtil;
import com.asdc.fushi.R;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.databinding.ActivityMobileSettingBinding;
import com.asdc.fushi.utils.ToastUtil;

/* loaded from: classes.dex */
public class PrinterWifiJumpActivity extends BaseActivity implements View.OnClickListener {
    ActivityMobileSettingBinding binding;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.binding = (ActivityMobileSettingBinding) DataBindingUtil.setContentView(this, R.layout.activity_mobile_setting);
        initView();
    }

    private void initView() {
        this.binding.mobileDeviceTop.topTitle.setText(R.string.switch_printer);
        this.binding.mobileDeviceTop.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.setting.PrinterWifiJumpActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                PrinterWifiJumpActivity.this.mBackClick(view);
            }
        });
        this.binding.layoutMobileDeviceWifi.setOnClickListener(this);
        this.binding.layoutMobileDeviceNfc.setOnClickListener(this);
        this.binding.layoutMobileDeviceNfc.setVisibility(8);
        this.binding.layoutDivide.setVisibility(8);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.layout_mobile_device_nfc /* 2131296572 */:
                PackageManager packageManager = getPackageManager();
                if (packageManager.hasSystemFeature("android.hardware.nfc")) {
                    startActivity(new Intent("android.settings.NFC_SETTINGS"));
                    return;
                } else {
                    if (packageManager.hasSystemFeature("android.hardware.nfc")) {
                        return;
                    }
                    ToastUtil.showToast(this, getResources().getString(R.string.toast22));
                    return;
                }
            case R.id.layout_mobile_device_wifi /* 2131296573 */:
                startActivity(new Intent("android.settings.WIFI_SETTINGS"));
                finish();
                return;
            default:
                return;
        }
    }

    public void mBackClick(View view) {
        finish();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
    }
}
