package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public abstract class IncludeSplashWebBinding extends ViewDataBinding {
    public final LinearLayout linearLayout;
    public final TextView splashFalse;
    public final TextView splashTrue;
    public final WebView splashWebview;
    public final TextView textviewPrivacy;
    public final TextView textviewService;

    /* JADX INFO: Access modifiers changed from: protected */
    public IncludeSplashWebBinding(Object obj, View view, int i, LinearLayout linearLayout, TextView textView, TextView textView2, WebView webView, TextView textView3, TextView textView4) {
        super(obj, view, i);
        this.linearLayout = linearLayout;
        this.splashFalse = textView;
        this.splashTrue = textView2;
        this.splashWebview = webView;
        this.textviewPrivacy = textView3;
        this.textviewService = textView4;
    }

    public static IncludeSplashWebBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static IncludeSplashWebBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (IncludeSplashWebBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.include_splash_web, viewGroup, z, obj);
    }

    public static IncludeSplashWebBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static IncludeSplashWebBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (IncludeSplashWebBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.include_splash_web, null, false, obj);
    }

    public static IncludeSplashWebBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static IncludeSplashWebBinding bind(View view, Object obj) {
        return (IncludeSplashWebBinding) bind(obj, view, R.layout.include_splash_web);
    }
}
