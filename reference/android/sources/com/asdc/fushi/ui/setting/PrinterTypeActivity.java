package com.asdc.fushi.ui.setting;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.ViewGroup;
import androidx.databinding.DataBindingUtil;
import androidx.viewpager2.widget.ViewPager2;
import com.asdc.fushi.R;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.contans.FunctionConstant;
import com.asdc.fushi.databinding.ActivityPrintertypeChooseBinding;
import com.asdc.fushi.print.hannto.PSPrinterManager;
import com.asdc.fushi.print.hiti.PHPrinterManager;
import com.asdc.fushi.ui.adapter.PrinterTypeViewPagerAdapter;
import com.asdc.fushi.utils.ShareDataLocal;
import com.asdc.fushi.utils.ToastUtil;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class PrinterTypeActivity extends BaseActivity implements PrinterTypeViewPagerAdapter.PrinterTypeListener {
    ActivityPrintertypeChooseBinding binding;
    private Drawable drawableOff;
    private Drawable drawableOn;
    private long lastClick = 0;
    private ShareDataLocal local;
    private int oldPrintType;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        getWindow().setStatusBarColor(getResources().getColor(R.color.white));
        getWindow().getDecorView().setSystemUiVisibility(8192);
        this.binding = (ActivityPrintertypeChooseBinding) DataBindingUtil.setContentView(this, R.layout.activity_printertype_choose);
        ShareDataLocal shareDataLocal = ShareDataLocal.getInstance(this);
        this.local = shareDataLocal;
        this.oldPrintType = shareDataLocal.getPrinterType();
        initView();
    }

    private void initView() {
        this.binding.topBack.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.setting.PrinterTypeActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                PrinterTypeActivity.this.mBackClick(view);
            }
        });
        Drawable drawable = getResources().getDrawable(R.drawable.color_000000);
        this.drawableOn = drawable;
        drawable.setBounds(0, 0, drawable.getMinimumWidth(), this.drawableOn.getMinimumHeight());
        Drawable drawable2 = getResources().getDrawable(R.drawable.color_9fa0a0);
        this.drawableOff = drawable2;
        drawable2.setBounds(0, 0, drawable2.getMinimumWidth(), this.drawableOff.getMinimumHeight());
        View inflate = getLayoutInflater().inflate(R.layout.activity_printertype_choose_view1, (ViewGroup) null);
        View inflate2 = getLayoutInflater().inflate(R.layout.activity_printertype_choose_view2, (ViewGroup) null);
        ArrayList arrayList = new ArrayList();
        arrayList.add(inflate);
        arrayList.add(inflate2);
        this.binding.viewPager.setAdapter(new PrinterTypeViewPagerAdapter(arrayList, this));
        this.binding.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() { // from class: com.asdc.fushi.ui.setting.PrinterTypeActivity.1
            @Override // androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback
            public void onPageScrolled(int i, float f, int i2) {
                super.onPageScrolled(i, f, i2);
            }

            @Override // androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback
            public void onPageSelected(int i) {
                super.onPageSelected(i);
                if (i == 0) {
                    PrinterTypeActivity.this.binding.imageviewFirstTip.setImageDrawable(PrinterTypeActivity.this.drawableOn);
                    PrinterTypeActivity.this.binding.imageviewSecondTip.setImageDrawable(PrinterTypeActivity.this.drawableOff);
                } else {
                    PrinterTypeActivity.this.binding.imageviewFirstTip.setImageDrawable(PrinterTypeActivity.this.drawableOff);
                    PrinterTypeActivity.this.binding.imageviewSecondTip.setImageDrawable(PrinterTypeActivity.this.drawableOn);
                }
            }

            @Override // androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback
            public void onPageScrollStateChanged(int i) {
                super.onPageScrollStateChanged(i);
            }
        });
    }

    @Override // com.asdc.fushi.base.BaseActivity
    public boolean isFastClick() {
        long currentTimeMillis = System.currentTimeMillis();
        if (currentTimeMillis - this.lastClick < 3000) {
            return true;
        }
        this.lastClick = currentTimeMillis;
        return false;
    }

    @Override // com.asdc.fushi.ui.adapter.PrinterTypeViewPagerAdapter.PrinterTypeListener
    public void onPrinterSelect(int i) {
        if (isFastClick()) {
            return;
        }
        if (i == 1) {
            ToastUtil.showToast(this, getString(R.string.printer_selected) + getString(R.string.printer_first_info) + getString(R.string.printer));
            if (this.oldPrintType != 1) {
                PSPrinterManager.getInstance().isConnecting = false;
                FunctionConstant.currentPrinter = 1;
                this.local.setPrinterType(1);
                setResult(-1);
            }
            new Handler().postDelayed(new Runnable() { // from class: com.asdc.fushi.ui.setting.PrinterTypeActivity.2
                @Override // java.lang.Runnable
                public void run() {
                    PrinterTypeActivity.this.finish();
                }
            }, 1500L);
            return;
        }
        if (i == 2) {
            ToastUtil.showToast(this, getString(R.string.printer_selected) + getString(R.string.printer_second_info) + getString(R.string.printer));
            int i2 = this.oldPrintType;
            if (i2 == 1) {
                PHPrinterManager.getInstance(this).stopCommand();
                PHPrinterManager.getInstance(this).stopScan();
                PHPrinterManager.getInstance(this).isConnecting = false;
            } else if (i2 == 21) {
                PSPrinterManager.getInstance().isConnecting = false;
            }
            FunctionConstant.currentPrinter = 2;
            this.local.setPrinterType(2);
            setResult(-1);
            new Handler().postDelayed(new Runnable() { // from class: com.asdc.fushi.ui.setting.PrinterTypeActivity.3
                @Override // java.lang.Runnable
                public void run() {
                    PrinterTypeActivity.this.finish();
                }
            }, 1500L);
            return;
        }
        if (i != 21) {
            return;
        }
        ToastUtil.showToast(this, getString(R.string.printer_selected) + getString(R.string.printer_second_pro_info) + getString(R.string.printer));
        int i3 = this.oldPrintType;
        if (i3 == 1) {
            PHPrinterManager.getInstance(this).stopCommand();
            PHPrinterManager.getInstance(this).stopScan();
            PHPrinterManager.getInstance(this).isConnecting = false;
        } else if (i3 == 2) {
            PSPrinterManager.getInstance().isConnecting = false;
        }
        FunctionConstant.currentPrinter = 21;
        this.local.setPrinterType(21);
        setResult(-1);
        new Handler().postDelayed(new Runnable() { // from class: com.asdc.fushi.ui.setting.PrinterTypeActivity.4
            @Override // java.lang.Runnable
            public void run() {
                PrinterTypeActivity.this.finish();
            }
        }, 1500L);
    }

    @Override // com.asdc.fushi.ui.adapter.PrinterTypeViewPagerAdapter.PrinterTypeListener
    public void onPageSelected(int i) {
        this.binding.viewPager.setCurrentItem(i);
        if (i == 0) {
            this.binding.imageviewFirstTip.setImageDrawable(this.drawableOn);
            this.binding.imageviewSecondTip.setImageDrawable(this.drawableOff);
        } else {
            this.binding.imageviewFirstTip.setImageDrawable(this.drawableOff);
            this.binding.imageviewSecondTip.setImageDrawable(this.drawableOn);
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
