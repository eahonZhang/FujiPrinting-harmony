package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public abstract class ActivityAddPrinterBinding extends ViewDataBinding {
    public final ActivityTopBinding addPrinterTop;
    public final LinearLayout currentWifi;
    public final TextView currentWifiName;
    public final TextView currentWifiTitle;
    public final ImageView progressBar;
    public final LinearLayout progressLayout;
    public final TextView progressText;
    public final ListView wifiList;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityAddPrinterBinding(Object obj, View view, int i, ActivityTopBinding activityTopBinding, LinearLayout linearLayout, TextView textView, TextView textView2, ImageView imageView, LinearLayout linearLayout2, TextView textView3, ListView listView) {
        super(obj, view, i);
        this.addPrinterTop = activityTopBinding;
        this.currentWifi = linearLayout;
        this.currentWifiName = textView;
        this.currentWifiTitle = textView2;
        this.progressBar = imageView;
        this.progressLayout = linearLayout2;
        this.progressText = textView3;
        this.wifiList = listView;
    }

    public static ActivityAddPrinterBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityAddPrinterBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityAddPrinterBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_add_printer, viewGroup, z, obj);
    }

    public static ActivityAddPrinterBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityAddPrinterBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityAddPrinterBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_add_printer, null, false, obj);
    }

    public static ActivityAddPrinterBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityAddPrinterBinding bind(View view, Object obj) {
        return (ActivityAddPrinterBinding) bind(obj, view, R.layout.activity_add_printer);
    }
}
