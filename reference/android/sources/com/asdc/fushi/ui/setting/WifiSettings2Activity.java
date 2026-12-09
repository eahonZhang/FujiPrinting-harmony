package com.asdc.fushi.ui.setting;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Toast;
import androidx.databinding.DataBindingUtil;
import com.asdc.fushi.R;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.databinding.ActivityWifiSettingsBinding;
import com.asdc.fushi.print.hannto.PSPrinterManager;
import com.asdc.fushi.ui.MainActivity;
import com.asdc.fushi.widget.MyProgressDialog;
import java.util.regex.Pattern;

/* loaded from: classes.dex */
public class WifiSettings2Activity extends BaseActivity implements View.OnClickListener {
    String TAG = "WifiSettingsActivity";
    ActivityWifiSettingsBinding binding;
    PSPrinterManager mPSPrinterManager;
    String ssidCache;
    MyProgressDialog wifiSettingDialog;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.binding = (ActivityWifiSettingsBinding) DataBindingUtil.setContentView(this, R.layout.activity_wifi_settings);
        this.ssidCache = getIntent().getStringExtra(MainActivity.ssidKey);
        initView();
    }

    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
    }

    private void initView() {
        this.binding.wifiSettingsTop.topTitle.setText(R.string.wifi_settings);
        this.binding.wifiSettingsTop.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.setting.WifiSettings2Activity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WifiSettings2Activity.this.mBackClick(view);
            }
        });
        this.binding.wifiSettingPrinterSsid.setText(this.ssidCache);
        this.binding.wifiSettingPrinterSsid.setEnabled(false);
        this.binding.wifiSettingPrinterPwdTip.setText(getString(R.string.this_password_accepts_only_8_32_characters));
        this.binding.wifiSettingPrinterConfirm.setOnClickListener(this);
        this.binding.wifiSettingsEditNfc.setVisibility(8);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (view.getId() == R.id.wifi_setting_printer_confirm && !isFastClick()) {
            String obj = this.binding.wifiSettingPrinterPwd.getText().toString();
            if (obj.length() < 8 || obj.length() > 32) {
                Toast.makeText(this, R.string.this_password_accepts_only_8_32_characters, 0).show();
                return;
            }
            if (!Pattern.matches("^[A-Za-z0-9]+$", obj)) {
                Toast.makeText(this, R.string.this_password_accepts_only_englist_or_number, 0).show();
            }
            this.binding.wifiSettingPrinterConfirm.setEnabled(false);
            this.binding.wifiSettingPrinterPwd.setEnabled(false);
            this.binding.wifiSettingPrinterSsid.setEnabled(false);
            PSPrinterManager pSPrinterManager = PSPrinterManager.getInstance();
            this.mPSPrinterManager = pSPrinterManager;
            if (pSPrinterManager.isConnecting) {
                new Handler().post(new Runnable() { // from class: com.asdc.fushi.ui.setting.WifiSettings2Activity.1
                    @Override // java.lang.Runnable
                    public void run() {
                        WifiSettings2Activity wifiSettings2Activity = WifiSettings2Activity.this;
                        wifiSettings2Activity.wifiSettingDialog = MyProgressDialog.createDialog(wifiSettings2Activity);
                        WifiSettings2Activity.this.wifiSettingDialog.setMessage(WifiSettings2Activity.this.getResources().getString(R.string.toast51));
                        WifiSettings2Activity.this.wifiSettingDialog.show();
                    }
                });
                this.mPSPrinterManager.setApPwd(obj, new PSPrinterManager.BaseRequestListener() { // from class: com.asdc.fushi.ui.setting.WifiSettings2Activity.2
                    @Override // com.asdc.fushi.print.hannto.PSPrinterManager.BaseRequestListener
                    public void onResponse(boolean z, String str) {
                        new Handler().post(new Runnable() { // from class: com.asdc.fushi.ui.setting.WifiSettings2Activity.2.1
                            @Override // java.lang.Runnable
                            public void run() {
                                WifiSettings2Activity.this.wifiSettingDialog.dismiss();
                            }
                        });
                        if (z) {
                            WifiSettings2Activity wifiSettings2Activity = WifiSettings2Activity.this;
                            Toast.makeText(wifiSettings2Activity, wifiSettings2Activity.getResources().getString(R.string.toast58), 0).show();
                            WifiSettings2Activity.this.startActivity(new Intent("android.settings.WIFI_SETTINGS"));
                            WifiSettings2Activity.this.finish();
                            return;
                        }
                        Toast.makeText(WifiSettings2Activity.this, R.string.toast50, 0).show();
                    }
                });
            } else {
                Toast.makeText(this, R.string.toast6, 0).show();
            }
        }
    }

    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
    }

    public void mBackClick(View view) {
        finish();
    }
}
