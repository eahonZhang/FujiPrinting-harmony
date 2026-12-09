package com.asdc.fushi.ui.setting;

import android.app.Dialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.view.GravityCompat;
import androidx.databinding.DataBindingUtil;
import com.asdc.fushi.R;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.databinding.ActivityRouteSettingsBinding;
import com.asdc.fushi.print.PrintWifiManager;
import com.asdc.fushi.print.hiti.PHPrinterManager;
import com.hiti.printerprotocol.printercommand.ICommand;
import com.hiti.printerprotocol.printercommand.Job;

/* loaded from: classes.dex */
public class RouteSettingsActivity extends BaseActivity implements View.OnClickListener {
    public static boolean isRouteModeUpdata = false;
    ActivityRouteSettingsBinding binding;
    private PHPrinterManager mPHPrinterManager;
    private RouteSettingCallback mRouteSettingCallback;
    private String wifiPWDCatch;
    private String wifiSSIDCatch;
    private String TAG = "RouteSettingsActivity";
    private String printerSSID = "";
    private String printerPWD = "";
    private String routeInfo = "route_info";

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.mPHPrinterManager = PHPrinterManager.getInstance(null);
        this.mRouteSettingCallback = new RouteSettingCallback();
        this.binding = (ActivityRouteSettingsBinding) DataBindingUtil.setContentView(this, R.layout.activity_route_settings);
        this.printerSSID = getIntent().getStringExtra("SSID");
        this.printerPWD = getIntent().getStringExtra("PWD");
        getHistoryRouterInfo();
        initView();
    }

    private void initView() {
        this.binding.routeTop.topTitle.setText(R.string.router_settings);
        this.binding.routeTop.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.setting.RouteSettingsActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                RouteSettingsActivity.this.mBackClick(view);
            }
        });
        this.binding.routeSetting.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.asdc.fushi.ui.setting.RouteSettingsActivity.1
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                if (z) {
                    RouteSettingsActivity.this.binding.wifiSsidEdit.setText(RouteSettingsActivity.this.wifiSSIDCatch);
                    RouteSettingsActivity.this.binding.wifiPwdEdit.setText(RouteSettingsActivity.this.wifiPWDCatch);
                    RouteSettingsActivity.this.binding.inputBoxLayout.setVisibility(0);
                    return;
                }
                RouteSettingsActivity.this.binding.inputBoxLayout.setVisibility(8);
            }
        });
        this.binding.save.setOnClickListener(this);
    }

    private void getHistoryRouterInfo() {
        SharedPreferences sharedPreferences = getApplicationContext().getSharedPreferences(this.routeInfo, 0);
        this.wifiSSIDCatch = sharedPreferences.getString("SSID", "");
        this.wifiPWDCatch = sharedPreferences.getString("PWD", "");
    }

    private void saveRouterInfo(String str, String str2) {
        SharedPreferences.Editor edit = getApplicationContext().getSharedPreferences(this.routeInfo, 0).edit();
        edit.putString("SSID", str);
        edit.putString("PWD", str2);
        edit.apply();
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (view.getId() != R.id.save) {
            return;
        }
        try {
            if (this.mPHPrinterManager.isConnecting) {
                this.binding.save.setEnabled(false);
                PrintWifiManager.getInstance(this).getConnectWifi();
                if (!this.binding.routeSetting.isChecked()) {
                    if (!this.mPHPrinterManager.closeInfraMode(this.mRouteSettingCallback, this.printerSSID, this.printerPWD)) {
                        this.binding.save.setEnabled(true);
                        Toast.makeText(this, R.string.toast45, 0).show();
                        this.mPHPrinterManager.stopCommand();
                    } else {
                        isRouteModeUpdata = false;
                        startAnimation();
                    }
                } else if (!this.mPHPrinterManager.openInfraMode(this.binding.wifiSsidEdit.getText().toString(), this.binding.wifiPwdEdit.getText().toString(), this.mRouteSettingCallback)) {
                    this.binding.save.setEnabled(true);
                    Toast.makeText(this, R.string.toast46, 0).show();
                    this.mPHPrinterManager.stopCommand();
                } else {
                    saveRouterInfo(this.binding.wifiSsidEdit.getText().toString(), this.binding.wifiPwdEdit.getText().toString());
                    isRouteModeUpdata = true;
                    startAnimation();
                }
            } else {
                Toast.makeText(this, R.string.toast47, 0).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doDisconnWhenModifyMode() {
        new Thread(new Runnable() { // from class: com.asdc.fushi.ui.setting.RouteSettingsActivity.2
            @Override // java.lang.Runnable
            public void run() {
                PrintWifiManager.getInstance(RouteSettingsActivity.this).disconnectWifi();
            }
        }).start();
    }

    public void mBackClick(View view) {
        finish();
    }

    private void startAnimation() {
        this.binding.progressLayout.setVisibility(0);
        this.binding.progressBar.startAnimation(AnimationUtils.loadAnimation(this, R.anim.rotate_loading));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void cancelAnimation() {
        this.binding.progressBar.clearAnimation();
        this.binding.progressLayout.setVisibility(8);
    }

    /* loaded from: classes.dex */
    private class RouteSettingCallback implements ICommand.ISetting {
        @Override // com.hiti.printerprotocol.printercommand.ICommand.ISetting
        public void getSettingInfo(String str, String str2, int i) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IBasic
        public void onCheckSdCardPlugged(Job job, String str) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IBasic
        public void onShowWaitingDialog(boolean z) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.ISetting
        public void setAutoPowerOffDone() {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.ISetting
        public void showUpdateFirmwareProgress(int i) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.ISetting
        public void updateFirmwareSentDone() {
        }

        private RouteSettingCallback() {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.ISetting
        public void setSecurityInfoDone(String str, String str2) {
            RouteSettingsActivity.this.doDisconnWhenModifyMode();
            RouteSettingsActivity.this.mPHPrinterManager.isConnecting = false;
            RouteSettingsActivity.this.cancelAnimation();
            Toast.makeText(RouteSettingsActivity.this, R.string.toast58, 0).show();
            Log.d(RouteSettingsActivity.this.TAG, "setSecurityInfoDone, s: " + str + ", s1" + str2);
            RouteSettingsActivity.this.mPHPrinterManager.stopCommand();
            RouteSettingsActivity.this.finish();
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.ISetting
        public void setWifiModeDone(String str, String str2) {
            RouteSettingsActivity.this.doDisconnWhenModifyMode();
            RouteSettingsActivity.this.mPHPrinterManager.isConnecting = false;
            RouteSettingsActivity.this.cancelAnimation();
            Log.d(RouteSettingsActivity.this.TAG, "setWifiModeDone, s: " + str + ", s1" + str2);
            RouteSettingsActivity.this.mPHPrinterManager.stopCommand();
            if (RouteSettingsActivity.isRouteModeUpdata) {
                RouteSettingsActivity.this.settingFinishedDialog();
            } else {
                Toast.makeText(RouteSettingsActivity.this, R.string.toast58, 0).show();
                RouteSettingsActivity.this.finish();
            }
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IBasic
        public void onErrorResponse(ICommand.Error error, String str) {
            RouteSettingsActivity.this.mPHPrinterManager.stopCommand();
            RouteSettingsActivity.this.cancelAnimation();
            Toast.makeText(RouteSettingsActivity.this, str, 0).show();
            Log.d(RouteSettingsActivity.this.TAG, "setWifiModeDone, error: " + error + ", s" + str);
            RouteSettingsActivity.this.binding.save.setEnabled(true);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void settingFinishedDialog() {
        final Dialog dialog = new Dialog(this, R.style.custom_alertDialog);
        View inflate = LayoutInflater.from(this).inflate(R.layout.activity_dialog_edit_layout, (ViewGroup) null);
        TextView textView = (TextView) inflate.findViewById(R.id.dialog_title);
        Button button = (Button) inflate.findViewById(R.id.dialog_comfirm);
        Button button2 = (Button) inflate.findViewById(R.id.dialog_cancle);
        Button button3 = (Button) inflate.findViewById(R.id.dialog_print_comfirm);
        button2.setVisibility(8);
        button.setVisibility(8);
        button3.setVisibility(0);
        dialog.setContentView(inflate);
        textView.setText(R.string.router_setting_completed);
        textView.setGravity(GravityCompat.START);
        button3.setText(R.string.understand_the_message);
        if (!isFinishing()) {
            dialog.show();
        }
        button3.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.setting.RouteSettingsActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
                RouteSettingsActivity.this.finish();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.setting.RouteSettingsActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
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
