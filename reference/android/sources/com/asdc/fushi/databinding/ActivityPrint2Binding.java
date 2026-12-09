package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridView;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;
import com.asdc.fushi.widget.switchbutton.SwitchButton;

/* loaded from: classes.dex */
public abstract class ActivityPrint2Binding extends ViewDataBinding {
    public final ImageView add;
    public final SwitchButton addDateButton;
    public final LinearLayout addDateLayout;
    public final ImageView cancel;
    public final RadioButton figure;
    public final RadioButton fine;
    public final ImageView fineQualityExplainImage;
    public final LinearLayout generalFiles;
    public final SwitchButton isSavePictureButton;
    public final LinearLayout isSavePictureLayout;
    public final LinearLayout layoutPhotoColoring;
    public final LinearLayout layoutPhotoQuality;
    public final View layoutPhotoQualitySplit;
    public final LinearLayout layoutPhotoSurface;
    public final View layoutPhotoSurfaceSplit;
    public final RadioButton normal;
    public final RadioGroup photoColoring;
    public final LinearLayout photoQuality;
    public final RadioGroup photoSurface;
    public final LinearLayout print;
    public final TextView printCopiesText;
    public final ImageView printImage;
    public final GridView printList;
    public final TextView printSheetsText;
    public final TextView printState;
    public final ActivityTopBinding printTop;
    public final ImageView progressBar;
    public final LinearLayout progressLayout;
    public final LinearLayout quickPrintSettings;
    public final ImageView reduce;
    public final RadioButton scenery;
    public final HorizontalScrollView scrollViewLayout;
    public final TextView sendSheets;
    public final RadioButton smooth;
    public final RadioButton suede;
    public final TextView totalFiles;
    public final TextView totalSheets;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityPrint2Binding(Object obj, View view, int i, ImageView imageView, SwitchButton switchButton, LinearLayout linearLayout, ImageView imageView2, RadioButton radioButton, RadioButton radioButton2, ImageView imageView3, LinearLayout linearLayout2, SwitchButton switchButton2, LinearLayout linearLayout3, LinearLayout linearLayout4, LinearLayout linearLayout5, View view2, LinearLayout linearLayout6, View view3, RadioButton radioButton3, RadioGroup radioGroup, LinearLayout linearLayout7, RadioGroup radioGroup2, LinearLayout linearLayout8, TextView textView, ImageView imageView4, GridView gridView, TextView textView2, TextView textView3, ActivityTopBinding activityTopBinding, ImageView imageView5, LinearLayout linearLayout9, LinearLayout linearLayout10, ImageView imageView6, RadioButton radioButton4, HorizontalScrollView horizontalScrollView, TextView textView4, RadioButton radioButton5, RadioButton radioButton6, TextView textView5, TextView textView6) {
        super(obj, view, i);
        this.add = imageView;
        this.addDateButton = switchButton;
        this.addDateLayout = linearLayout;
        this.cancel = imageView2;
        this.figure = radioButton;
        this.fine = radioButton2;
        this.fineQualityExplainImage = imageView3;
        this.generalFiles = linearLayout2;
        this.isSavePictureButton = switchButton2;
        this.isSavePictureLayout = linearLayout3;
        this.layoutPhotoColoring = linearLayout4;
        this.layoutPhotoQuality = linearLayout5;
        this.layoutPhotoQualitySplit = view2;
        this.layoutPhotoSurface = linearLayout6;
        this.layoutPhotoSurfaceSplit = view3;
        this.normal = radioButton3;
        this.photoColoring = radioGroup;
        this.photoQuality = linearLayout7;
        this.photoSurface = radioGroup2;
        this.print = linearLayout8;
        this.printCopiesText = textView;
        this.printImage = imageView4;
        this.printList = gridView;
        this.printSheetsText = textView2;
        this.printState = textView3;
        this.printTop = activityTopBinding;
        this.progressBar = imageView5;
        this.progressLayout = linearLayout9;
        this.quickPrintSettings = linearLayout10;
        this.reduce = imageView6;
        this.scenery = radioButton4;
        this.scrollViewLayout = horizontalScrollView;
        this.sendSheets = textView4;
        this.smooth = radioButton5;
        this.suede = radioButton6;
        this.totalFiles = textView5;
        this.totalSheets = textView6;
    }

    public static ActivityPrint2Binding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityPrint2Binding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityPrint2Binding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_print2, viewGroup, z, obj);
    }

    public static ActivityPrint2Binding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityPrint2Binding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityPrint2Binding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_print2, null, false, obj);
    }

    public static ActivityPrint2Binding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityPrint2Binding bind(View view, Object obj) {
        return (ActivityPrint2Binding) bind(obj, view, R.layout.activity_print2);
    }
}
