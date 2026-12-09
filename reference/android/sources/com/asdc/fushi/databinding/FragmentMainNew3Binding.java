package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public abstract class FragmentMainNew3Binding extends ViewDataBinding {
    public final LinearLayout documentPrinting;
    public final LinearLayout generalPrinting;
    public final RelativeLayout layoutBottom;
    public final RelativeLayout layoutPaperSize;
    public final LinearLayout layoutPrinterState;
    public final ImageView logoPrinciao;
    public final LinearLayout mainFragmentLayout;
    public final LinearLayout mainHelpDocumentImg;
    public final TextView mainHelpDocumentTitle;
    public final LinearLayout mainHelpGeneralImg;
    public final TextView mainHelpGeneralTitle;
    public final LinearLayout mainHelpLayout;
    public final LinearLayout mainHelpPuzzleImg;
    public final TextView mainHelpPuzzleTitle;
    public final LinearLayout mainHelpRapidImg;
    public final TextView mainHelpRapidText;
    public final TextView mainHelpRapidTitle;
    public final LinearLayout mainHelpStencilImg;
    public final TextView mainHelpStencilText;
    public final TextView mainHelpStencilTitle;
    public final ActivityTopMain3Binding mainTop;
    public final TextView printerState;
    public final ImageView printerStateImage;
    public final TextView printerStateTip;
    public final LinearLayout printingLayout;
    public final LinearLayout printingLayouts;
    public final LinearLayout puzzlePrinting;
    public final LinearLayout stencilPrinting;
    public final TextView textView7;
    public final TextView txtPaperSize3;
    public final TextView txtPaperSize6;
    public final TextView txtPaperSizeTip;

    /* JADX INFO: Access modifiers changed from: protected */
    public FragmentMainNew3Binding(Object obj, View view, int i, LinearLayout linearLayout, LinearLayout linearLayout2, RelativeLayout relativeLayout, RelativeLayout relativeLayout2, LinearLayout linearLayout3, ImageView imageView, LinearLayout linearLayout4, LinearLayout linearLayout5, TextView textView, LinearLayout linearLayout6, TextView textView2, LinearLayout linearLayout7, LinearLayout linearLayout8, TextView textView3, LinearLayout linearLayout9, TextView textView4, TextView textView5, LinearLayout linearLayout10, TextView textView6, TextView textView7, ActivityTopMain3Binding activityTopMain3Binding, TextView textView8, ImageView imageView2, TextView textView9, LinearLayout linearLayout11, LinearLayout linearLayout12, LinearLayout linearLayout13, LinearLayout linearLayout14, TextView textView10, TextView textView11, TextView textView12, TextView textView13) {
        super(obj, view, i);
        this.documentPrinting = linearLayout;
        this.generalPrinting = linearLayout2;
        this.layoutBottom = relativeLayout;
        this.layoutPaperSize = relativeLayout2;
        this.layoutPrinterState = linearLayout3;
        this.logoPrinciao = imageView;
        this.mainFragmentLayout = linearLayout4;
        this.mainHelpDocumentImg = linearLayout5;
        this.mainHelpDocumentTitle = textView;
        this.mainHelpGeneralImg = linearLayout6;
        this.mainHelpGeneralTitle = textView2;
        this.mainHelpLayout = linearLayout7;
        this.mainHelpPuzzleImg = linearLayout8;
        this.mainHelpPuzzleTitle = textView3;
        this.mainHelpRapidImg = linearLayout9;
        this.mainHelpRapidText = textView4;
        this.mainHelpRapidTitle = textView5;
        this.mainHelpStencilImg = linearLayout10;
        this.mainHelpStencilText = textView6;
        this.mainHelpStencilTitle = textView7;
        this.mainTop = activityTopMain3Binding;
        this.printerState = textView8;
        this.printerStateImage = imageView2;
        this.printerStateTip = textView9;
        this.printingLayout = linearLayout11;
        this.printingLayouts = linearLayout12;
        this.puzzlePrinting = linearLayout13;
        this.stencilPrinting = linearLayout14;
        this.textView7 = textView10;
        this.txtPaperSize3 = textView11;
        this.txtPaperSize6 = textView12;
        this.txtPaperSizeTip = textView13;
    }

    public static FragmentMainNew3Binding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static FragmentMainNew3Binding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (FragmentMainNew3Binding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.fragment_main_new3, viewGroup, z, obj);
    }

    public static FragmentMainNew3Binding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static FragmentMainNew3Binding inflate(LayoutInflater layoutInflater, Object obj) {
        return (FragmentMainNew3Binding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.fragment_main_new3, null, false, obj);
    }

    public static FragmentMainNew3Binding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static FragmentMainNew3Binding bind(View view, Object obj) {
        return (FragmentMainNew3Binding) bind(obj, view, R.layout.fragment_main_new3);
    }
}
