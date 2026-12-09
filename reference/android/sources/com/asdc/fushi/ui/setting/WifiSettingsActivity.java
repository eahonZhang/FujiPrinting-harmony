package com.asdc.fushi.ui.setting;

import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.Intent;
import android.nfc.NfcAdapter;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.databinding.DataBindingUtil;
import com.asdc.fushi.BuildConfig;
import com.asdc.fushi.R;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.databinding.ActivityWifiSettingsBinding;
import com.asdc.fushi.print.hiti.PHPrinterManager;
import com.asdc.fushi.ui.MainActivity;
import com.asdc.fushi.utils.MyProgressUtil;
import com.asdc.fushi.widget.MyProgressDialog;
import com.hiti.nfc.ByteUtility;
import com.hiti.nfc.Nfc;
import com.hiti.printerprotocol.printercommand.ICommand;
import com.hiti.printerprotocol.printercommand.Job;
import java.util.Timer;
import java.util.TimerTask;
import javax.jmdns.impl.constants.DNSConstants;

/* loaded from: classes.dex */
public class WifiSettingsActivity extends BaseActivity implements View.OnClickListener {
    Button bDialogBtn;
    ActivityWifiSettingsBinding binding;
    AlertDialog.Builder builder;
    NfcAdapter mAdapter;
    PendingIntent mPendingIntent;
    Nfc nfc;
    Handler nfcActivityHandler;
    PHPrinterManager phPrinterManager;
    String ssidCache;
    TextView tvWriteNfcMessage;
    MyProgressDialog wifiSettingDialog;
    Timer wifiSettingTimeout;
    AlertDialog writeTagDialog;
    String TAG = "WifiSettingsActivity";
    boolean writeTag = false;
    boolean isSsidEmpty = true;
    String printer = "p461";
    String pkg = BuildConfig.APPLICATION_ID;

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
        NfcAdapter defaultAdapter = NfcAdapter.getDefaultAdapter(this);
        this.mAdapter = defaultAdapter;
        if (defaultAdapter != null) {
            Intent intent = new Intent(this, getClass());
            intent.addFlags(536870912);
            intent.addFlags(1);
            if (Build.VERSION.SDK_INT >= 31) {
                this.mPendingIntent = PendingIntent.getActivity(this, 0, intent, 33554432);
            } else {
                this.mPendingIntent = PendingIntent.getActivity(this, 0, intent, 0);
            }
            Nfc.enableNdefExchangeMode(this.mAdapter, this, this.mPendingIntent);
            Intent intent2 = getIntent();
            if (intent2 != null && intent2.getAction() != null && (intent2.getAction().equals("android.nfc.action.NDEF_DISCOVERED") || intent2.getAction().equals("android.nfc.action.TECH_DISCOVERED") || intent2.getAction().equals("android.nfc.action.TAG_DISCOVERED"))) {
                this.nfc = Nfc.getNfcInstance(intent2);
                writeTagProcess();
            } else {
                this.nfc = null;
            }
        }
    }

    private void initView() {
        this.binding.wifiSettingsTop.topTitle.setText(R.string.wifi_settings);
        this.binding.wifiSettingsTop.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.setting.WifiSettingsActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WifiSettingsActivity.this.mBackClick(view);
            }
        });
        this.binding.wifiSettingPrinterSsid.setText(this.ssidCache);
        this.binding.nfcSsidText.setText(this.ssidCache);
        this.binding.wifiSettingPrinterConfirm.setOnClickListener(this);
        this.binding.nfcConfirm.setOnClickListener(this);
        this.binding.wifiSettingsEditNfc.setVisibility(0);
        this.nfcActivityHandler = new Handler() { // from class: com.asdc.fushi.ui.setting.WifiSettingsActivity.1
            @Override // android.os.Handler
            public void handleMessage(Message message) {
                int i = message.what;
                if (i == 3) {
                    WifiSettingsActivity.this.showNfcWriteDialog(3);
                } else {
                    if (i != 4) {
                        return;
                    }
                    WifiSettingsActivity.this.showNfcWriteDialog(4);
                }
            }
        };
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        int id2 = view.getId();
        if (id2 == R.id.dialogButton) {
            this.writeTagDialog.dismiss();
            this.writeTag = false;
            return;
        }
        if (id2 == R.id.nfc_confirm) {
            if (!this.binding.wifiSettingPrinterPwd.getText().toString().equals(this.binding.nfcPsd.getText().toString())) {
                Toast.makeText(this, R.string.password_inconsistent, 0).show();
                return;
            }
            this.writeTag = true;
            View inflate = LayoutInflater.from(this).inflate(R.layout.write_nfc_dialog, (ViewGroup) null);
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            this.builder = builder;
            builder.setView(inflate);
            this.writeTagDialog = this.builder.create();
            this.tvWriteNfcMessage = (TextView) inflate.findViewById(R.id.dialogTextMessage);
            Button button = (Button) inflate.findViewById(R.id.dialogButton);
            this.bDialogBtn = button;
            button.setOnClickListener(this);
            this.writeTagDialog.setCancelable(false);
            this.writeTagDialog.setCanceledOnTouchOutside(false);
            this.writeTagDialog.show();
            writeTagProcess();
            return;
        }
        if (id2 != R.id.wifi_setting_printer_confirm) {
            return;
        }
        String obj = this.binding.wifiSettingPrinterSsid.getText().toString();
        String obj2 = this.binding.wifiSettingPrinterPwd.getText().toString();
        if (obj2.length() != 5 && obj2.length() != 13 && obj2.length() != 0) {
            Toast.makeText(this, R.string.this_password_accepts_only_5_or_13_characters, 0).show();
            return;
        }
        this.binding.wifiSettingPrinterConfirm.setEnabled(false);
        this.binding.wifiSettingPrinterPwd.setEnabled(false);
        this.binding.wifiSettingPrinterSsid.setEnabled(false);
        PHPrinterManager pHPrinterManager = PHPrinterManager.getInstance(null);
        this.phPrinterManager = pHPrinterManager;
        if (pHPrinterManager.isConnecting) {
            if (!this.phPrinterManager.modifyPrinterSecurityInfo(obj, obj2, new WifiSettingCallback())) {
                Toast.makeText(this, R.string.toast50, 0).show();
                return;
            }
            Timer timer = new Timer();
            this.wifiSettingTimeout = timer;
            timer.schedule(new TimerTask() { // from class: com.asdc.fushi.ui.setting.WifiSettingsActivity.2
                @Override // java.util.TimerTask, java.lang.Runnable
                public void run() {
                    MyProgressUtil.hideProgress();
                }
            }, DNSConstants.CLOSE_TIMEOUT);
            new Handler().post(new Runnable() { // from class: com.asdc.fushi.ui.setting.WifiSettingsActivity.3
                @Override // java.lang.Runnable
                public void run() {
                    WifiSettingsActivity wifiSettingsActivity = WifiSettingsActivity.this;
                    wifiSettingsActivity.wifiSettingDialog = MyProgressDialog.createDialog(wifiSettingsActivity);
                    WifiSettingsActivity.this.wifiSettingDialog.setMessage(WifiSettingsActivity.this.getResources().getString(R.string.toast51));
                    WifiSettingsActivity.this.wifiSettingDialog.show();
                }
            });
            return;
        }
        Toast.makeText(this, R.string.toast6, 0).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showNfcWriteDialog(int i) {
        if (i == 3) {
            this.tvWriteNfcMessage.setText(getResources().getString(R.string.nfc_write_failed));
            this.tvWriteNfcMessage.append("\n" + getResources().getString(R.string.toast52));
            this.bDialogBtn.setVisibility(0);
            this.bDialogBtn.setText(getResources().getString(R.string.cancel));
            return;
        }
        if (i == 4) {
            this.tvWriteNfcMessage.setText(getResources().getString(R.string.nfc_write_success));
            this.bDialogBtn.setVisibility(0);
            this.bDialogBtn.setText(getResources().getString(R.string.confirm));
        } else {
            if (i != 5) {
                return;
            }
            this.tvWriteNfcMessage.setText(getResources().getString(R.string.nfc_is_writing));
            this.bDialogBtn.setVisibility(4);
        }
    }

    private void writeTagProcess() {
        if (this.writeTag) {
            if (this.nfc != null) {
                showNfcWriteDialog(5);
                String str = null;
                String obj = this.binding.nfcSsidText.getText().toString().equals("") ? null : this.binding.nfcSsidText.getText().toString();
                String obj2 = this.binding.nfcPsd.getText().toString().equals("") ? null : this.binding.nfcPsd.getText().toString();
                if (obj != null) {
                    StringBuilder sb = new StringBuilder(ByteUtility.Ascii2string(new byte[]{Integer.valueOf(obj.length()).byteValue()}));
                    sb.append(obj);
                    if (obj2 != null) {
                        sb.append(obj2);
                    }
                    str = sb.toString();
                }
                this.nfc.writeNFC(str, this.printer, this.pkg, this.nfcActivityHandler);
                return;
            }
            showNfcWriteDialog(3);
        }
    }

    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        NfcAdapter nfcAdapter = this.mAdapter;
        if (nfcAdapter != null) {
            nfcAdapter.disableForegroundDispatch(this);
        }
        super.onPause();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
    }

    public void mBackClick(View view) {
        finish();
    }

    /* loaded from: classes.dex */
    private class WifiSettingCallback implements ICommand.ISetting {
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
        public void setWifiModeDone(String str, String str2) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.ISetting
        public void showUpdateFirmwareProgress(int i) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.ISetting
        public void updateFirmwareSentDone() {
        }

        private WifiSettingCallback() {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.ISetting
        public void setSecurityInfoDone(String str, String str2) {
            WifiSettingsActivity.this.phPrinterManager.stopCommand();
            Toast.makeText(WifiSettingsActivity.this, WifiSettingsActivity.this.getResources().getString(R.string.toast53) + str2 + WifiSettingsActivity.this.getResources().getString(R.string.toast54), 0).show();
            Log.d(WifiSettingsActivity.this.TAG, "setSecurityInfoDone, s: " + str + ", s1" + str2);
            if (WifiSettingsActivity.this.wifiSettingDialog != null && WifiSettingsActivity.this.wifiSettingDialog.isShowing()) {
                new Handler().post(new Runnable() { // from class: com.asdc.fushi.ui.setting.WifiSettingsActivity.WifiSettingCallback.1
                    @Override // java.lang.Runnable
                    public void run() {
                        WifiSettingsActivity.this.wifiSettingDialog.dismiss();
                    }
                });
            }
            WifiSettingsActivity.this.wifiSettingTimeout.cancel();
            MyProgressUtil.hideProgress();
            WifiSettingsActivity.this.binding.nfcSsidText.setText(str2);
            WifiSettingsActivity.this.binding.nfcPsd.setText(WifiSettingsActivity.this.binding.wifiSettingPrinterPwd.getText().toString());
            WifiSettingsActivity.this.binding.nfcConfirm.setEnabled(true);
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IBasic
        public void onErrorResponse(ICommand.Error error, String str) {
            WifiSettingsActivity.this.phPrinterManager.stopCommand();
            Toast.makeText(WifiSettingsActivity.this, str, 0).show();
            Log.d(WifiSettingsActivity.this.TAG, "setWifiModeDone, error: " + error + ", s" + str);
            if (WifiSettingsActivity.this.wifiSettingDialog != null && WifiSettingsActivity.this.wifiSettingDialog.isShowing()) {
                new Handler().post(new Runnable() { // from class: com.asdc.fushi.ui.setting.WifiSettingsActivity.WifiSettingCallback.2
                    @Override // java.lang.Runnable
                    public void run() {
                        WifiSettingsActivity.this.wifiSettingDialog.dismiss();
                    }
                });
            }
            WifiSettingsActivity.this.binding.nfcConfirm.setEnabled(false);
        }
    }
}
