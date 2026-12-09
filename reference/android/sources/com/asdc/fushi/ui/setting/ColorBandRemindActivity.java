package com.asdc.fushi.ui.setting;

import android.os.Bundle;
import android.view.View;
import android.widget.CompoundButton;
import androidx.databinding.DataBindingUtil;
import com.asdc.fushi.R;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.contans.FunctionConstant;
import com.asdc.fushi.databinding.ActivitySaveNumberPicturesBinding;
import com.asdc.fushi.ui.MainActivity;
import com.asdc.fushi.utils.AppLanguageUtils;
import com.asdc.fushi.utils.ShareDataLocal;
import com.asdc.fushi.utils.ToastUtil;

/* loaded from: classes.dex */
public class ColorBandRemindActivity extends BaseActivity {
    ActivitySaveNumberPicturesBinding binding;
    private int colorBandNumber;
    private boolean isEnglish = false;
    private ShareDataLocal local;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.binding = (ActivitySaveNumberPicturesBinding) DataBindingUtil.setContentView(this, R.layout.activity_save_number_pictures);
        this.local = ShareDataLocal.getInstance(this);
        initViews();
    }

    private void initViews() {
        this.binding.saveNumberTopLayout.topTitle.setText(R.string.ribbon_reminding_title);
        this.binding.saveNumberTopLayout.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.setting.ColorBandRemindActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ColorBandRemindActivity.this.mBackClick(view);
            }
        });
        if (FunctionConstant.currentPrinter == 1) {
            this.colorBandNumber = 60;
        } else {
            this.colorBandNumber = 40;
        }
        if (this.local.getColorBandRemine()) {
            this.binding.isSavePictureNumButton.setChecked(true);
        } else {
            this.binding.isSavePictureNumButton.setChecked(false);
        }
        this.binding.printerNumber.setText(MainActivity.serialNumber);
        this.isEnglish = AppLanguageUtils.isAppLanguageEnglish(this);
        int printedPhotosNumber = this.local.getPrintedPhotosNumber();
        String string = getResources().getString(R.string.sheet);
        if (this.isEnglish && printedPhotosNumber > 1) {
            string = "sheets";
        }
        this.binding.alreadyPrinted.setText(printedPhotosNumber + string);
        String string2 = (!this.isEnglish || this.colorBandNumber - printedPhotosNumber <= 1) ? getResources().getString(R.string.sheet) : "sheets";
        this.binding.leftoverPrinted.setText((this.colorBandNumber - printedPhotosNumber) + string2);
        if (this.colorBandNumber - printedPhotosNumber <= 10) {
            this.binding.leftoverPrintedRemind.setVisibility(0);
        } else {
            this.binding.leftoverPrintedRemind.setVisibility(8);
        }
        if (this.binding.isSavePictureNumButton.isChecked()) {
            this.binding.isGone.setVisibility(0);
        } else {
            this.binding.isGone.setVisibility(8);
        }
        this.binding.isSavePictureNumButton.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.asdc.fushi.ui.setting.ColorBandRemindActivity.1
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                if (z) {
                    ColorBandRemindActivity.this.local.setColorBandRemine(true);
                    ColorBandRemindActivity.this.binding.isGone.setVisibility(0);
                } else {
                    ColorBandRemindActivity.this.local.setColorBandRemine(false);
                    ColorBandRemindActivity.this.binding.isGone.setVisibility(8);
                }
            }
        });
        this.binding.returnToZero.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.setting.ColorBandRemindActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ColorBandRemindActivity.this.local.setPrintedPhotosNumber(0);
                String string3 = ColorBandRemindActivity.this.getResources().getString(R.string.sheet);
                ColorBandRemindActivity.this.binding.alreadyPrinted.setText("0" + string3);
                if (ColorBandRemindActivity.this.isEnglish) {
                    string3 = "sheets";
                }
                ColorBandRemindActivity.this.binding.leftoverPrinted.setText(ColorBandRemindActivity.this.colorBandNumber + string3);
                ColorBandRemindActivity colorBandRemindActivity = ColorBandRemindActivity.this;
                ToastUtil.showToast(colorBandRemindActivity, colorBandRemindActivity.getResources().getString(R.string.resetting_success));
            }
        });
    }

    public void mBackClick(View view) {
        finish();
    }
}
