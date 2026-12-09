package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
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
import com.asdc.fushi.widget.CustomTextView;
import com.asdc.fushi.widget.switchbutton.SwitchButton;

/* loaded from: classes.dex */
public abstract class ActivityPrintBinding extends ViewDataBinding {
    public final ImageView add;
    public final CustomTextView addDateButton;
    public final LinearLayout addDateLayout;
    public final RadioButton fine;
    public final ImageView fineQualityExplainImage;
    public final LinearLayout generalFiles;
    public final SwitchButton isSavePictureButton;
    public final LinearLayout isSavePictureLayout;
    public final LinearLayout layoutPhotoQuality;
    public final LinearLayout layoutPhotoSurface;
    public final LinearLayout mainView;
    public final RadioButton normal;
    public final LinearLayout photoQuality;
    public final RadioGroup photoSurface;
    public final Button print;
    public final TextView printCopiesText;
    public final GridView printList;
    public final TextView printSheetsText;
    public final TextView printState;
    public final ActivityTopPrintBinding printTop;
    public final ImageView progressBar;
    public final LinearLayout progressLayout;
    public final LinearLayout quickPrintSettings;
    public final ImageView reduce;
    public final HorizontalScrollView scrollViewLayout;
    public final View scrollViewLayoutDivide;
    public final TextView sendSheets;
    public final RadioButton smooth;
    public final RadioButton suede;
    public final TextView totalFiles;
    public final TextView totalSheets;
    public final TextView tvPagerSize;

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityPrintBinding(Object obj, View view, int i, ImageView imageView, CustomTextView customTextView, LinearLayout linearLayout, RadioButton radioButton, ImageView imageView2, LinearLayout linearLayout2, SwitchButton switchButton, LinearLayout linearLayout3, LinearLayout linearLayout4, LinearLayout linearLayout5, LinearLayout linearLayout6, RadioButton radioButton2, LinearLayout linearLayout7, RadioGroup radioGroup, Button button, TextView textView, GridView gridView, TextView textView2, TextView textView3, ActivityTopPrintBinding activityTopPrintBinding, ImageView imageView3, LinearLayout linearLayout8, LinearLayout linearLayout9, ImageView imageView4, HorizontalScrollView horizontalScrollView, View view2, TextView textView4, RadioButton radioButton3, RadioButton radioButton4, TextView textView5, TextView textView6, TextView textView7) {
        super(obj, view, i);
        this.add = imageView;
        this.addDateButton = customTextView;
        this.addDateLayout = linearLayout;
        this.fine = radioButton;
        this.fineQualityExplainImage = imageView2;
        this.generalFiles = linearLayout2;
        this.isSavePictureButton = switchButton;
        this.isSavePictureLayout = linearLayout3;
        this.layoutPhotoQuality = linearLayout4;
        this.layoutPhotoSurface = linearLayout5;
        this.mainView = linearLayout6;
        this.normal = radioButton2;
        this.photoQuality = linearLayout7;
        this.photoSurface = radioGroup;
        this.print = button;
        this.printCopiesText = textView;
        this.printList = gridView;
        this.printSheetsText = textView2;
        this.printState = textView3;
        this.printTop = activityTopPrintBinding;
        this.progressBar = imageView3;
        this.progressLayout = linearLayout8;
        this.quickPrintSettings = linearLayout9;
        this.reduce = imageView4;
        this.scrollViewLayout = horizontalScrollView;
        this.scrollViewLayoutDivide = view2;
        this.sendSheets = textView4;
        this.smooth = radioButton3;
        this.suede = radioButton4;
        this.totalFiles = textView5;
        this.totalSheets = textView6;
        this.tvPagerSize = textView7;
    }

    public static ActivityPrintBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityPrintBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (ActivityPrintBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_print, viewGroup, z, obj);
    }

    public static ActivityPrintBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityPrintBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (ActivityPrintBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.activity_print, null, false, obj);
    }

    public static ActivityPrintBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static ActivityPrintBinding bind(View view, Object obj) {
        return (ActivityPrintBinding) bind(obj, view, R.layout.activity_print);
    }
}
