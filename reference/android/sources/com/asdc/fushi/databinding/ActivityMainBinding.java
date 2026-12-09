package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import androidx.drawerlayout.widget.DrawerLayout;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public abstract class ActivityMainBinding extends ViewDataBinding {
    public final ImageView drawerImage;
    public final DrawerLayout drawerLayout;
    public final ActivityPrinterSettingsBinding drawerList;
    public final TextView drawerText;
    public final FrameLayout mainFragment;
    public final FragmentMainNew3Binding mainLayout;
    public final TextView printVersion;
    public final LinearLayout sideLayout;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityMainBinding(Object obj, View view, int i, ImageView imageView, DrawerLayout drawerLayout, ActivityPrinterSettingsBinding activityPrinterSettingsBinding, TextView textView, FrameLayout frameLayout, FragmentMainNew3Binding fragmentMainNew3Binding, TextView textView2, LinearLayout linearLayout) {
        super(obj, view, i);
        this.drawerImage = imageView;
        this.drawerLayout = drawerLayout;
        this.drawerList = activityPrinterSettingsBinding;
        this.drawerText = textView;
        this.mainFragment = frameLayout;
        this.mainLayout = fragmentMainNew3Binding;
        this.printVersion = textView2;
        this.sideLayout = linearLayout;
    }

    public static ActivityMainBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityMainBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityMainBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_main, viewGroup, z, obj);
    }

    public static ActivityMainBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityMainBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityMainBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_main, null, false, obj);
    }

    public static ActivityMainBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityMainBinding bind(View view, Object obj) {
        return (ActivityMainBinding) bind(obj, view, R.layout.activity_main);
    }
}
