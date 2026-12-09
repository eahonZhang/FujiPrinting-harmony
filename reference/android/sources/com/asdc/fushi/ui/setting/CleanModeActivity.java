package com.asdc.fushi.ui.setting;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.Toast;
import androidx.databinding.DataBindingUtil;
import com.asdc.fushi.R;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.databinding.ActivityCleanModeBinding;
import com.asdc.fushi.print.hiti.ErrorCheck;
import com.asdc.fushi.print.hiti.PHPrinterManager;
import com.asdc.fushi.ui.MainActivity;
import com.hiti.printerprotocol.printercommand.BasicCommand;
import com.hiti.printerprotocol.printercommand.ICommand;
import com.hiti.printerprotocol.printercommand.Job;

/* loaded from: classes.dex */
public class CleanModeActivity extends BaseActivity {
    ActivityCleanModeBinding binding;
    private CleanCallBack cleanCallBack;
    private int currentProgresValue;
    private String errMessage;
    private PHPrinterManager mPHPrinterManager;
    View progress;
    private int state;
    int step = 1;
    private boolean isCheckSuccess = true;
    private int PROGRESS_TIMER = 300;
    private String TAG = "CleanModeActivity";
    private boolean isCleanFinished = true;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.binding = (ActivityCleanModeBinding) DataBindingUtil.setContentView(this, R.layout.activity_clean_mode);
        this.mPHPrinterManager = PHPrinterManager.getInstance(this);
        initView();
    }

    private void initView() {
        this.binding.cleanModeTop.topTitle.setText(R.string.clean_mode);
        this.binding.cleanModeTop.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.setting.CleanModeActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                CleanModeActivity.this.mBackClick(view);
            }
        });
        this.progress = findViewById(R.id.clean_bar);
        this.binding.next.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.setting.CleanModeActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                CleanModeActivity.this.CleanStep();
            }
        });
        this.binding.previous.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.setting.CleanModeActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                CleanModeActivity.this.PreviousStep();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        Log.d(this.TAG, "on destroy");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void CleanStep() {
        int i = this.step;
        if (i == 1) {
            this.step = 2;
            this.binding.cleanStep1.setVisibility(8);
            this.binding.cleanStep2.setVisibility(0);
            this.binding.cleanStep3.setVisibility(8);
            this.binding.cleanStep4.setVisibility(8);
            this.binding.previous.setVisibility(0);
            return;
        }
        if (i == 2) {
            this.step = 3;
            this.binding.cleanStep1.setVisibility(8);
            this.binding.cleanStep2.setVisibility(8);
            this.binding.cleanStep3.setVisibility(0);
            this.binding.cleanStep4.setVisibility(8);
            this.binding.previous.setVisibility(0);
            return;
        }
        if (i == 3) {
            this.step = 4;
            this.binding.cleanStep1.setVisibility(8);
            this.binding.cleanStep2.setVisibility(8);
            this.binding.cleanStep3.setVisibility(8);
            this.binding.cleanStep4.setVisibility(0);
            this.binding.cleanText.setText(getString(R.string.clean_processing));
            this.binding.previous.setVisibility(0);
            this.binding.cleanText.setText("");
            return;
        }
        this.isCleanFinished = false;
        this.step = 5;
        this.cleanCallBack = new CleanCallBack();
        this.binding.next.setEnabled(false);
        this.binding.cleanText.setText(getString(R.string.clean_processing));
        this.binding.cleanText.setTextColor(getResources().getColor(R.color.black));
        this.binding.step4Process.setVisibility(0);
        this.mPHPrinterManager.restart();
        this.mPHPrinterManager.cleanPrinter(false, this.cleanCallBack);
        this.progress.startAnimation(AnimationUtils.loadAnimation(this, R.anim.rotate_loading));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void PreviousStep() {
        int i = this.step;
        if (i == 2) {
            this.step = 1;
            this.binding.cleanStep1.setVisibility(0);
            this.binding.cleanStep2.setVisibility(8);
            this.binding.cleanStep3.setVisibility(8);
            this.binding.cleanStep4.setVisibility(8);
            this.binding.previous.setVisibility(8);
            return;
        }
        if (i == 3) {
            this.step = 2;
            this.binding.cleanStep1.setVisibility(8);
            this.binding.cleanStep2.setVisibility(0);
            this.binding.cleanStep3.setVisibility(8);
            this.binding.cleanStep4.setVisibility(8);
            this.binding.previous.setVisibility(0);
            return;
        }
        if (i == 4 || i == 5) {
            this.step = 3;
            this.binding.cleanStep1.setVisibility(8);
            this.binding.cleanStep2.setVisibility(8);
            this.binding.cleanStep3.setVisibility(0);
            this.binding.cleanStep4.setVisibility(8);
            this.binding.previous.setVisibility(0);
            this.binding.next.setText(R.string.next_step);
            this.binding.cleanText.setText("");
        }
    }

    public void mBackClick(View view) {
        if (this.isCleanFinished) {
            Intent intent = new Intent(this, (Class<?>) MainActivity.class);
            intent.addFlags(268435456);
            startActivity(intent);
            finish();
        }
    }

    @Override // androidx.appcompat.app.AppCompatActivity, android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int i, KeyEvent keyEvent) {
        if (i != 4 || !this.isCleanFinished) {
            return false;
        }
        Intent intent = new Intent(this, (Class<?>) MainActivity.class);
        intent.addFlags(268435456);
        startActivity(intent);
        finish();
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public class CleanCallBack implements ICommand.IPrinter {
        @Override // com.hiti.printerprotocol.printercommand.ICommand.IBasic
        public void onCheckSdCardPlugged(Job job, String str) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onEjectPaperJamDone() {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onGetInfoResult(BasicCommand.InfoType infoType, String str) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onGetOriginalImageFinished(Job job) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onGetPrinterStatusFinished(ICommand.JobStatus jobStatus, int i, String str) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onGetUnCleanNumber(int i) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onSendPhotoFinished(int i, ICommand.Error error) {
        }

        private CleanCallBack() {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IBasic
        public void onErrorResponse(ICommand.Error error, String str) {
            String message = ErrorCheck.getMessage(CleanModeActivity.this, str);
            if (message.contains("NEED_COVER_OPEN_FOR_CLEAN_MODE")) {
                message = CleanModeActivity.this.getResources().getString(R.string.CLEAN_ERROR_COVER_NOT_OPEN);
            }
            if (message.equals("")) {
                CleanModeActivity.this.mPHPrinterManager.stopCommand();
                return;
            }
            CleanModeActivity.this.binding.cleanText.setText(message + "\n" + CleanModeActivity.this.getString(R.string.click_ok_retry));
            CleanModeActivity.this.binding.cleanText.setTextColor(CleanModeActivity.this.getResources().getColor(R.color.abnormal));
            CleanModeActivity.this.isCheckSuccess = false;
            CleanModeActivity.this.isCleanFinished = true;
            CleanModeActivity.this.binding.next.setText(R.string.determine);
            CleanModeActivity.this.binding.next.setEnabled(true);
            CleanModeActivity.this.progress.clearAnimation();
            CleanModeActivity.this.binding.cleanBar.setVisibility(4);
            CleanModeActivity.this.mPHPrinterManager.recovery();
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IBasic
        public void onShowWaitingDialog(boolean z) {
            Log.d(CleanModeActivity.this.TAG, "onShowWaitingDialog" + z);
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onRecoveryFinished(Job job) {
            CleanModeActivity.this.mPHPrinterManager.stopCommand();
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onCleanDone() {
            CleanModeActivity.this.isCleanFinished = true;
            CleanModeActivity.this.isCheckSuccess = true;
            Log.d("******************", "onCeanDone");
            CleanModeActivity.this.progress.clearAnimation();
            CleanModeActivity.this.binding.cleanBar.setVisibility(4);
            CleanModeActivity.this.binding.cleanText.setText(R.string.complete);
            Toast.makeText(CleanModeActivity.this, R.string.toast44, 0).show();
            CleanModeActivity.this.mPHPrinterManager.stopCommand();
            CleanModeActivity.this.mBackClick(null);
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
