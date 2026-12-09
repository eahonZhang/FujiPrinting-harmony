package com.asdc.fushi.ui.setting;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.Toast;
import androidx.databinding.DataBindingUtil;
import com.asdc.fushi.R;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.contans.FunctionConstant;
import com.asdc.fushi.databinding.ActivityAutoPoweroffSettingBinding;
import com.asdc.fushi.print.hannto.PSPrinterManager;
import com.asdc.fushi.print.hannto.model.PsPrinterSleepTime;
import com.asdc.fushi.utils.ShareDataLocal;

/* loaded from: classes.dex */
public class AutoPoweroffSetting2 extends BaseActivity {
    private int autoPoweroffTime;
    private ActivityAutoPoweroffSettingBinding binding;
    private ShareDataLocal local;
    private PSPrinterManager mPSPrinterManager;
    private SwitchButtonListen mSwitchButton;
    private String TAG = "AutoPoweroffSetting";
    private boolean isPowerOff = false;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.binding = (ActivityAutoPoweroffSettingBinding) DataBindingUtil.setContentView(this, R.layout.activity_auto_poweroff_setting);
        this.mPSPrinterManager = PSPrinterManager.getInstance();
        this.local = ShareDataLocal.getInstance(this);
        initView();
    }

    private void initView() {
        this.binding.mobileDeviceTop.topTitle.setText(R.string.auto_poweroff_settings);
        this.binding.mobileDeviceTop.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.setting.AutoPoweroffSetting2$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AutoPoweroffSetting2.this.mBackClick(view);
            }
        });
        this.mSwitchButton = new SwitchButtonListen();
        this.binding.autoPowerOffTime.setVisibility(4);
        this.binding.twentyMinuteSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.asdc.fushi.ui.setting.AutoPoweroffSetting2.1
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                if (z) {
                    AutoPoweroffSetting2.this.binding.sixtyMinuteSwitch.setChecked(false);
                    AutoPoweroffSetting2.this.autoPoweroffTime = 20;
                }
            }
        });
        this.binding.sixtyMinuteSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.asdc.fushi.ui.setting.AutoPoweroffSetting2.2
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                if (z) {
                    AutoPoweroffSetting2.this.binding.twentyMinuteSwitch.setChecked(false);
                    AutoPoweroffSetting2.this.autoPoweroffTime = 60;
                }
            }
        });
        this.binding.autoPowerOffSwitch.setOnCheckedChangeListener(this.mSwitchButton);
        this.binding.autoPowerOffConfirm.setOnClickListener(new ConfimButtonListen());
        this.binding.autoPowerOffConfimLayout.setVisibility(8);
        displayAutoPowerSetting();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStart() {
        super.onStart();
    }

    private void displayAutoPowerSetting() {
        if (!this.mPSPrinterManager.isConnecting) {
            this.binding.autoPowerOffSwitch.setEnabled(false);
            this.binding.disconnectText.setVisibility(0);
        } else {
            this.binding.autoPowerOffSwitch.setEnabled(true);
            this.binding.disconnectText.setVisibility(4);
            this.mPSPrinterManager.getSleepTime(new PSPrinterManager.SleepTimeRequestListener() { // from class: com.asdc.fushi.ui.setting.AutoPoweroffSetting2.3
                @Override // com.asdc.fushi.print.hannto.PSPrinterManager.SleepTimeRequestListener
                public void onResponse(boolean z, PsPrinterSleepTime psPrinterSleepTime) {
                    if (z) {
                        int off_interval = psPrinterSleepTime.getOff_interval();
                        if (off_interval != 0) {
                            if (off_interval != 20) {
                                if (off_interval != 60) {
                                    if (off_interval != 1200) {
                                        if (off_interval != 3600) {
                                            return;
                                        }
                                    }
                                }
                                AutoPoweroffSetting2.this.binding.autoPowerOffSwitch.setChecked(true);
                                AutoPoweroffSetting2.this.binding.sixtyMinuteSwitch.setChecked(true);
                                AutoPoweroffSetting2.this.binding.autoPowerOffTime.setVisibility(0);
                                AutoPoweroffSetting2.this.isPowerOff = false;
                                return;
                            }
                            AutoPoweroffSetting2.this.binding.autoPowerOffSwitch.setChecked(true);
                            AutoPoweroffSetting2.this.binding.twentyMinuteSwitch.setChecked(true);
                            AutoPoweroffSetting2.this.binding.autoPowerOffTime.setVisibility(0);
                            AutoPoweroffSetting2.this.isPowerOff = false;
                            return;
                        }
                        AutoPoweroffSetting2.this.binding.autoPowerOffSwitch.setEnabled(true);
                        AutoPoweroffSetting2.this.isPowerOff = true;
                    }
                }
            });
        }
    }

    public void mBackClick(View view) {
        finish();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int i, KeyEvent keyEvent) {
        if (i != 4) {
            return false;
        }
        finish();
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public class SwitchButtonListen implements CompoundButton.OnCheckedChangeListener {
        private SwitchButtonListen() {
        }

        @Override // android.widget.CompoundButton.OnCheckedChangeListener
        public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
            if (z) {
                AutoPoweroffSetting2.this.binding.autoPowerOffTime.setVisibility(0);
                AutoPoweroffSetting2.this.isPowerOff = false;
            } else {
                AutoPoweroffSetting2.this.binding.autoPowerOffTime.setVisibility(4);
                AutoPoweroffSetting2.this.binding.autoPowerOffConfimLayout.setVisibility(0);
                AutoPoweroffSetting2.this.isPowerOff = true;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public class ConfimButtonListen implements View.OnClickListener {
        private ConfimButtonListen() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            int i;
            if (AutoPoweroffSetting2.this.mPSPrinterManager.isConnecting) {
                if (AutoPoweroffSetting2.this.isPowerOff) {
                    i = 0;
                } else {
                    i = AutoPoweroffSetting2.this.autoPoweroffTime;
                    if (FunctionConstant.currentPrinter == 21) {
                        i *= 60;
                    }
                }
                AutoPoweroffSetting2.this.mPSPrinterManager.setSleepTime(i, new PSPrinterManager.BaseRequestListener() { // from class: com.asdc.fushi.ui.setting.AutoPoweroffSetting2.ConfimButtonListen.1
                    @Override // com.asdc.fushi.print.hannto.PSPrinterManager.BaseRequestListener
                    public void onResponse(boolean z, String str) {
                        if (z) {
                            Toast.makeText(AutoPoweroffSetting2.this, R.string.toast43, 1).show();
                            AutoPoweroffSetting2.this.finish();
                        } else {
                            Toast.makeText(AutoPoweroffSetting2.this, R.string.PRINTER_II_SETSLEEPTIME_FAILURE, 1).show();
                        }
                    }
                });
                return;
            }
            Toast.makeText(AutoPoweroffSetting2.this, R.string.toast42, 1).show();
        }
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
