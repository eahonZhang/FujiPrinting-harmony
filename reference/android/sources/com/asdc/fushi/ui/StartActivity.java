package com.asdc.fushi.ui;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.databinding.DataBindingUtil;
import com.asdc.fushi.R;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.databinding.ActivityStartBinding;
import com.asdc.fushi.ui.setting.WebviewActivity;
import com.asdc.fushi.utils.APKVersionCodeUtils;
import com.asdc.fushi.utils.AppLanguageUtils;
import com.asdc.fushi.utils.MyProgressUtil;
import com.asdc.fushi.utils.ShareDataLocal;
import com.tencent.bugly.crashreport.CrashReport;
import io.netty.handler.codec.rtsp.RtspHeaders;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class StartActivity extends BaseActivity implements View.OnClickListener {
    private static final int sleepTime = 1000;
    ActivityStartBinding binding;
    private TextView txtPrivacy;
    private TextView txtService;
    private View view;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.binding = (ActivityStartBinding) DataBindingUtil.setContentView(this, R.layout.activity_start);
        this.view = findViewById(R.id.splash_include);
        initView();
        this.view.findViewById(R.id.splash_true).setOnClickListener(this);
        this.view.findViewById(R.id.splash_false).setOnClickListener(this);
        this.view.setVisibility(0);
        this.txtService = (TextView) this.view.findViewById(R.id.textview_service);
        this.txtPrivacy = (TextView) this.view.findViewById(R.id.textview_privacy);
        this.txtService.getPaint().setFlags(8);
        this.txtService.getPaint().setAntiAlias(true);
        this.txtService.setOnClickListener(this);
        this.txtPrivacy.getPaint().setFlags(8);
        this.txtPrivacy.getPaint().setAntiAlias(true);
        this.txtPrivacy.setOnClickListener(this);
        if (ShareDataLocal.getInstance(getApplicationContext()).getPrinterType() == 0) {
            showDialogFirstOpen();
        }
    }

    private void pageTurn() {
        Intent intent = new Intent();
        intent.setClass(this, MainActivity.class);
        intent.addFlags(268435456);
        startActivity(intent);
        finish();
        overridePendingTransition(R.anim.page_in_from_right, R.anim.page_out_to_left);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        boolean z;
        String str;
        if (view.getId() == R.id.textview_service) {
            String appLanguage = AppLanguageUtils.getAppLanguage(getApplicationContext());
            if (AppLanguageUtils.Language_SimplifiedChinese.equals(appLanguage)) {
                str = "file:///android_asset/INFO_PRINGO/service_cn.html";
            } else {
                str = AppLanguageUtils.Language_TraditionalChinese.equals(appLanguage) ? "file:///android_asset/INFO_PRINGO/service_tw.html" : "file:///android_asset/INFO_PRINGO/service_en.html";
            }
            this.binding.splashInclude.splashWebview.loadUrl(str);
            return;
        }
        if (view.getId() == R.id.textview_privacy) {
            this.binding.splashInclude.splashWebview.loadUrl("file:///android_asset/INFO_PRINGO/privacy.html");
            return;
        }
        if (view.getId() == R.id.splash_true) {
            initCrashAndPush();
            z = true;
        } else {
            z = false;
        }
        ShareDataLocal.getInstance(this).setUserExperience(z);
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
        this.binding.splashInclude.splashWebview.getSettings().setJavaScriptEnabled(false);
        this.binding.splashInclude.splashWebview.setWebViewClient(new WebViewClient() { // from class: com.asdc.fushi.ui.StartActivity.1
            @Override // android.webkit.WebViewClient
            public boolean shouldOverrideUrlLoading(WebView webView, String str2) {
                webView.loadUrl(str2);
                return true;
            }
        });
        this.binding.splashInclude.splashWebview.setWebChromeClient(new WebChromeClient() { // from class: com.asdc.fushi.ui.StartActivity.2
            @Override // android.webkit.WebChromeClient
            public void onProgressChanged(WebView webView, int i) {
                if (i == 100) {
                    MyProgressUtil.hideProgress();
                }
            }
        });
    }

    private void showDialogFirstOpen() {
        final Dialog dialog = new Dialog(this, R.style.weight_dailog_transparent);
        dialog.setCancelable(false);
        dialog.requestWindowFeature(1);
        dialog.setContentView(R.layout.app_first_open_dialog);
        WindowManager windowManager = dialog.getWindow().getWindowManager();
        DisplayMetrics displayMetrics = new DisplayMetrics();
        windowManager.getDefaultDisplay().getMetrics(displayMetrics);
        LinearLayout linearLayout = (LinearLayout) dialog.findViewById(R.id.weight_dialog_confirm_layout);
        ViewGroup.LayoutParams layoutParams = linearLayout.getLayoutParams();
        layoutParams.width = displayMetrics.widthPixels;
        layoutParams.height = displayMetrics.heightPixels;
        linearLayout.setLayoutParams(layoutParams);
        TextView textView = (TextView) dialog.findViewById(R.id.weight_dialog_message);
        String string = getResources().getString(R.string.protect_dialog_content);
        textView.setText(string);
        SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder();
        spannableStringBuilder.append((CharSequence) string);
        ArrayList arrayList = new ArrayList();
        for (int i = 0; i < string.length(); i++) {
            char charAt = string.charAt(i);
            if (charAt == 12298 || charAt == 12299) {
                arrayList.add(Integer.valueOf(i));
            }
        }
        if (arrayList.size() > 2) {
            spannableStringBuilder.setSpan(new ClickableSpan() { // from class: com.asdc.fushi.ui.StartActivity.3
                @Override // android.text.style.ClickableSpan
                public void onClick(View view) {
                    Intent intent = new Intent(StartActivity.this, (Class<?>) WebviewActivity.class);
                    intent.putExtra("title", StartActivity.this.getString(R.string.privacy));
                    intent.putExtra(RtspHeaders.Values.URL, "file:///android_asset/INFO_PRINGO/privacy.html");
                    StartActivity.this.startActivity(intent);
                }

                @Override // android.text.style.ClickableSpan, android.text.style.CharacterStyle
                public void updateDrawState(TextPaint textPaint) {
                    super.updateDrawState(textPaint);
                    textPaint.setColor(-16776961);
                    textPaint.setUnderlineText(false);
                }
            }, arrayList.get(0).intValue(), arrayList.get(1).intValue(), 0);
        }
        setSpannerString(spannableStringBuilder, arrayList, 2, 3, "", "file:///android_asset/INFO_PRINGO/appendix1.html");
        setSpannerString(spannableStringBuilder, arrayList, 4, 5, "", "file:///android_asset/INFO_PRINGO/appendix3.html");
        setSpannerString(spannableStringBuilder, arrayList, 6, 7, "", "file:///android_asset/INFO_PRINGO/appendix4.html");
        textView.setMovementMethod(LinkMovementMethod.getInstance());
        textView.setText(spannableStringBuilder, TextView.BufferType.SPANNABLE);
        TextView textView2 = (TextView) dialog.findViewById(R.id.bottom_left);
        textView2.setText(getText(R.string.disagree));
        textView2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.StartActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
                StartActivity.this.finish();
            }
        });
        TextView textView3 = (TextView) dialog.findViewById(R.id.bottom_right);
        textView3.setText(getText(R.string.agree));
        textView3.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.StartActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ShareDataLocal.getInstance(StartActivity.this).setUserAgreed(true);
                ShareDataLocal.getInstance(StartActivity.this).setAPKVersionCode(APKVersionCodeUtils.getVersionCode(StartActivity.this));
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    private void setSpannerString(SpannableStringBuilder spannableStringBuilder, List<Integer> list, int i, int i2, final String str, final String str2) {
        if (list.size() > 4) {
            spannableStringBuilder.setSpan(new ClickableSpan() { // from class: com.asdc.fushi.ui.StartActivity.6
                @Override // android.text.style.ClickableSpan
                public void onClick(View view) {
                    Intent intent = new Intent(StartActivity.this, (Class<?>) WebviewActivity.class);
                    intent.putExtra("title", str);
                    intent.putExtra(RtspHeaders.Values.URL, str2);
                    StartActivity.this.startActivity(intent);
                }

                @Override // android.text.style.ClickableSpan, android.text.style.CharacterStyle
                public void updateDrawState(TextPaint textPaint) {
                    super.updateDrawState(textPaint);
                    textPaint.setColor(-16776961);
                    textPaint.setUnderlineText(false);
                }
            }, list.get(i).intValue(), list.get(i2).intValue(), 0);
        }
    }

    private void initCrashAndPush() {
        CrashReport.initCrashReport(getApplicationContext(), "37186d42dd", false);
    }
}
