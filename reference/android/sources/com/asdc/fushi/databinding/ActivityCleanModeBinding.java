package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public abstract class ActivityCleanModeBinding extends ViewDataBinding {
    public final ImageView cleanBar;
    public final TextView cleanEndText;
    public final LinearLayout cleanModeBottom;
    public final ActivityTopBinding cleanModeTop;
    public final LinearLayout cleanStep1;
    public final LinearLayout cleanStep2;
    public final LinearLayout cleanStep3;
    public final LinearLayout cleanStep4;
    public final TextView cleanText;
    public final Button next;
    public final Button previous;
    public final LinearLayout step4Process;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityCleanModeBinding(Object obj, View view, int i, ImageView imageView, TextView textView, LinearLayout linearLayout, ActivityTopBinding activityTopBinding, LinearLayout linearLayout2, LinearLayout linearLayout3, LinearLayout linearLayout4, LinearLayout linearLayout5, TextView textView2, Button button, Button button2, LinearLayout linearLayout6) {
        super(obj, view, i);
        this.cleanBar = imageView;
        this.cleanEndText = textView;
        this.cleanModeBottom = linearLayout;
        this.cleanModeTop = activityTopBinding;
        this.cleanStep1 = linearLayout2;
        this.cleanStep2 = linearLayout3;
        this.cleanStep3 = linearLayout4;
        this.cleanStep4 = linearLayout5;
        this.cleanText = textView2;
        this.next = button;
        this.previous = button2;
        this.step4Process = linearLayout6;
    }

    public static ActivityCleanModeBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityCleanModeBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityCleanModeBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_clean_mode, viewGroup, z, obj);
    }

    public static ActivityCleanModeBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityCleanModeBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityCleanModeBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_clean_mode, null, false, obj);
    }

    public static ActivityCleanModeBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityCleanModeBinding bind(View view, Object obj) {
        return (ActivityCleanModeBinding) bind(obj, view, R.layout.activity_clean_mode);
    }
}
