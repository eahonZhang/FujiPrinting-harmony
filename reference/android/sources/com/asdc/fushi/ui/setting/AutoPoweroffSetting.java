package com.asdc.fushi.ui.setting;

import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.databinding.DataBindingUtil;
import com.asdc.fushi.R;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.databinding.ActivityAutoPoweroffSettingBinding;
import com.asdc.fushi.print.hiti.PHPrinterManager;
import com.hiti.printerprotocol.printercommand.ICommand;
import com.hiti.printerprotocol.printercommand.Job;
import com.hiti.printerprotocol.request.HitiPPR_SetAutoPowerOff;
import javax.jmdns.impl.constants.DNSConstants;

/* loaded from: classes.dex */
public class AutoPoweroffSetting extends BaseActivity {
    private String TAG = "AutoPoweroffSetting";
    private int autoPoweroffTime;
    private HitiPPR_SetAutoPowerOff.AUTO_POWER_OFF auto_power_off;
    private ActivityAutoPoweroffSettingBinding binding;
    private PHPrinterManager mPhPrinterManager;
    private PrinterSetting mPrinterSetting;
    private RadioGroupListen mRadioGroupListen;
    private SwitchButtonListen mSwitchButton;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.binding = (ActivityAutoPoweroffSettingBinding) DataBindingUtil.setContentView(this, R.layout.activity_auto_poweroff_setting);
        this.mPrinterSetting = new PrinterSetting();
        this.mPhPrinterManager = PHPrinterManager.getInstance(this);
        initView();
    }

    private void initView() {
        this.binding.mobileDeviceTop.topTitle.setText(R.string.auto_poweroff_settings);
        this.binding.mobileDeviceTop.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.setting.AutoPoweroffSetting$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AutoPoweroffSetting.this.mBackClick(view);
            }
        });
        this.mRadioGroupListen = new RadioGroupListen();
        this.mSwitchButton = new SwitchButtonListen();
        this.binding.autoPowerOffTime.setVisibility(4);
        this.binding.twentyMinuteSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.asdc.fushi.ui.setting.AutoPoweroffSetting.1
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                if (z) {
                    AutoPoweroffSetting.this.binding.sixtyMinuteSwitch.setChecked(false);
                    AutoPoweroffSetting.this.autoPoweroffTime = 20;
                }
            }
        });
        this.binding.sixtyMinuteSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.asdc.fushi.ui.setting.AutoPoweroffSetting.2
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                if (z) {
                    AutoPoweroffSetting.this.binding.twentyMinuteSwitch.setChecked(false);
                    AutoPoweroffSetting.this.autoPoweroffTime = 60;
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
        if (!this.mPhPrinterManager.isConnecting) {
            this.binding.autoPowerOffSwitch.setEnabled(false);
            this.binding.disconnectText.setVisibility(0);
            return;
        }
        this.binding.autoPowerOffSwitch.setEnabled(true);
        this.binding.disconnectText.setVisibility(4);
        int i = this.mPhPrinterManager.autoPowerOffTimer;
        if (i == 1200) {
            this.binding.autoPowerOffSwitch.setChecked(true);
            this.binding.twentyMinuteSwitch.setChecked(true);
            this.binding.autoPowerOffTime.setVisibility(0);
        } else {
            if (i == 3600) {
                this.binding.autoPowerOffSwitch.setChecked(true);
                this.binding.sixtyMinuteSwitch.setChecked(true);
                this.binding.autoPowerOffTime.setVisibility(0);
                return;
            }
            this.binding.autoPowerOffSwitch.setEnabled(true);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public class RadioGroupListen implements RadioGroup.OnCheckedChangeListener {
        private RadioGroupListen() {
        }

        @Override // android.widget.RadioGroup.OnCheckedChangeListener
        public void onCheckedChanged(RadioGroup radioGroup, int i) {
            if (i == R.id.sixty_minute) {
                AutoPoweroffSetting.this.auto_power_off = HitiPPR_SetAutoPowerOff.AUTO_POWER_OFF.OFF_60_MINUTES;
                AutoPoweroffSetting.this.binding.autoPowerOffConfimLayout.setVisibility(0);
                AutoPoweroffSetting.this.autoPoweroffTime = DNSConstants.DNS_TTL;
                return;
            }
            if (i != R.id.twenty_minute) {
                return;
            }
            AutoPoweroffSetting.this.auto_power_off = HitiPPR_SetAutoPowerOff.AUTO_POWER_OFF.OFF_20_MINUTES;
            AutoPoweroffSetting.this.binding.autoPowerOffConfimLayout.setVisibility(0);
            AutoPoweroffSetting.this.autoPoweroffTime = 1200;
        }
    }

    public void mBackClick(View view) {
        this.mPhPrinterManager.stopCommand();
        finish();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int i, KeyEvent keyEvent) {
        if (i != 4) {
            return false;
        }
        this.mPhPrinterManager.stopCommand();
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
            if (!AutoPoweroffSetting.this.mPhPrinterManager.isConnecting) {
                AutoPoweroffSetting.this.binding.autoPowerOffSwitch.setEnabled(false);
                Toast.makeText(AutoPoweroffSetting.this, R.string.toast42, 1).show();
            }
            if (z) {
                AutoPoweroffSetting.this.binding.autoPowerOffTime.setVisibility(0);
                return;
            }
            AutoPoweroffSetting.this.binding.autoPowerOffTime.setVisibility(4);
            AutoPoweroffSetting.this.auto_power_off = HitiPPR_SetAutoPowerOff.AUTO_POWER_OFF.OFF;
            AutoPoweroffSetting.this.binding.autoPowerOffConfimLayout.setVisibility(0);
            AutoPoweroffSetting.this.autoPoweroffTime = 0;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public class ConfimButtonListen implements View.OnClickListener {
        private ConfimButtonListen() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            AutoPoweroffSetting.this.mPhPrinterManager.setAutoPowerOffTime(AutoPoweroffSetting.this.auto_power_off, AutoPoweroffSetting.this.mPrinterSetting);
        }
    }

    /* loaded from: classes.dex */
    private class PrinterSetting implements ICommand.ISetting {
        @Override // com.hiti.printerprotocol.printercommand.ICommand.IBasic
        public void onCheckSdCardPlugged(Job job, String str) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IBasic
        public void onErrorResponse(ICommand.Error error, String str) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IBasic
        public void onShowWaitingDialog(boolean z) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.ISetting
        public void showUpdateFirmwareProgress(int i) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.ISetting
        public void updateFirmwareSentDone() {
        }

        private PrinterSetting() {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.ISetting
        public void getSettingInfo(String str, String str2, int i) {
            Log.d(AutoPoweroffSetting.this.TAG, "ssid: " + str + ", password: " + str2 + ", seconds: " + i);
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.ISetting
        public void setSecurityInfoDone(String str, String str2) {
            Log.d(AutoPoweroffSetting.this.TAG, "ssid: " + str + ", password: " + str2);
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.ISetting
        public void setWifiModeDone(String str, String str2) {
            Log.d(AutoPoweroffSetting.this.TAG, "ssid: " + str + ", password: " + str2);
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.ISetting
        public void setAutoPowerOffDone() {
            AutoPoweroffSetting.this.mPhPrinterManager.stopCommand();
            Log.d(AutoPoweroffSetting.this.TAG, "setAutoPowerOffDone");
            AutoPoweroffSetting.this.mPhPrinterManager.autoPowerOffTimer = AutoPoweroffSetting.this.autoPoweroffTime;
            Toast.makeText(AutoPoweroffSetting.this, R.string.toast43, 1).show();
            AutoPoweroffSetting.this.finish();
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
