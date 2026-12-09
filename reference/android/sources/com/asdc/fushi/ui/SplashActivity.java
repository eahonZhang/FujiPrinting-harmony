package com.asdc.fushi.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebSettings;
import androidx.databinding.DataBindingUtil;
import com.asdc.fushi.R;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.contans.FunctionConstant;
import com.asdc.fushi.databinding.ActivitySplashBinding;
import com.asdc.fushi.utils.APKVersionCodeUtils;
import com.asdc.fushi.utils.AppLanguageUtils;
import com.asdc.fushi.utils.ShareDataLocal;

/* loaded from: classes.dex */
public class SplashActivity extends BaseActivity implements View.OnClickListener {
    private static final int sleepTime = 1000;
    ActivitySplashBinding binding;
    private View view;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if ((getIntent().getFlags() & 4194304) != 0) {
            finish();
            return;
        }
        requestWindowFeature(1);
        if (getActionBar() != null) {
            getActionBar().hide();
        }
        WindowManager.LayoutParams attributes = getWindow().getAttributes();
        attributes.flags = 67108864 | attributes.flags;
        getWindow().setAttributes(attributes);
        this.binding = (ActivitySplashBinding) DataBindingUtil.setContentView(this, R.layout.activity_splash);
        this.view = findViewById(R.id.splash_include);
        new Handler().postDelayed(new Runnable() { // from class: com.asdc.fushi.ui.SplashActivity.1
            @Override // java.lang.Runnable
            public void run() {
                if (ShareDataLocal.getInstance(SplashActivity.this.getApplicationContext()).getUserAgreed()) {
                    if (ShareDataLocal.getInstance(SplashActivity.this.getApplicationContext()).getPrinterType() == 0) {
                        FunctionConstant.currentPrinter = 2;
                        ShareDataLocal.getInstance(SplashActivity.this.getApplicationContext()).setPrinterType(2);
                    }
                    SplashActivity.this.pageTurn();
                    return;
                }
                Intent intent = new Intent();
                intent.setClass(SplashActivity.this, StartActivity.class);
                SplashActivity.this.startActivity(intent);
                SplashActivity.this.finish();
            }
        }, 1000L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void pageTurn() {
        Intent intent = new Intent();
        intent.setClass(this, MainActivity.class);
        intent.addFlags(268435456);
        startActivity(intent);
        finish();
        overridePendingTransition(R.anim.page_in_from_right, R.anim.page_out_to_left);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        ShareDataLocal.getInstance(this).setUserExperience(view.getId() == R.id.splash_true);
        ShareDataLocal.getInstance(this).setUserAgreed(true);
        ShareDataLocal.getInstance(this).setAPKVersionCode(APKVersionCodeUtils.getVersionCode(this));
        pageTurn();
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

    private void initView() {
        String str;
        String appLanguage = AppLanguageUtils.getAppLanguage(getApplicationContext());
        if (AppLanguageUtils.Language_SimplifiedChinese.equals(appLanguage)) {
            str = "file:///android_asset/INFO_PRINGO/service_cn.html";
        } else {
            str = AppLanguageUtils.Language_TraditionalChinese.equals(appLanguage) ? "file:///android_asset/INFO_PRINGO/service_tw.html" : "file:///android_asset/INFO_PRINGO/service_en.html";
        }
        this.binding.splashInclude.splashWebview.loadUrl(str);
        WebSettings settings = this.binding.splashInclude.splashWebview.getSettings();
        settings.setAllowFileAccess(false);
        settings.setAllowUniversalAccessFromFileURLs(false);
        settings.setSavePassword(false);
        settings.setJavaScriptEnabled(false);
    }
}
