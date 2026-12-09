package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public abstract class ActivityPrinterBinding extends ViewDataBinding {
    public final Button btAddPrinter;
    public final LinearLayout layoutAddPrinter;
    public final ListView listPrinter;
    public final ActivityTopBinding printerTop;
    public final ImageView progressBar;
    public final LinearLayout progressLayout;
    public final TextView progressText;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityPrinterBinding(Object obj, View view, int i, Button button, LinearLayout linearLayout, ListView listView, ActivityTopBinding activityTopBinding, ImageView imageView, LinearLayout linearLayout2, TextView textView) {
        super(obj, view, i);
        this.btAddPrinter = button;
        this.layoutAddPrinter = linearLayout;
        this.listPrinter = listView;
        this.printerTop = activityTopBinding;
        this.progressBar = imageView;
        this.progressLayout = linearLayout2;
        this.progressText = textView;
    }

    public static ActivityPrinterBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityPrinterBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityPrinterBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_printer, viewGroup, z, obj);
    }

    public static ActivityPrinterBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityPrinterBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityPrinterBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_printer, null, false, obj);
    }

    public static ActivityPrinterBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityPrinterBinding bind(View view, Object obj) {
        return (ActivityPrinterBinding) bind(obj, view, R.layout.activity_printer);
    }
}
