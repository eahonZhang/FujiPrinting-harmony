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
public abstract class FragmentMainNew2Binding extends ViewDataBinding {
    public final LinearLayout documentPrinting;
    public final LinearLayout generalPrinting;
    public final ImageView imageView2;
    public final RelativeLayout layoutBottom;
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
    public final ActivityTopMain2Binding mainTop;
    public final TextView printerState;
    public final ImageView printerStateImage;
    public final TextView printerStateTip;
    public final LinearLayout printingLayout;
    public final LinearLayout printingLayouts;
    public final LinearLayout puzzlePrinting;
    public final LinearLayout rapidPrinting;
    public final LinearLayout stencilPrinting;
    public final TextView textView7;

    /* JADX INFO: Access modifiers changed from: protected */
    public FragmentMainNew2Binding(Object obj, View view, int i, LinearLayout linearLayout, LinearLayout linearLayout2, ImageView imageView, RelativeLayout relativeLayout, LinearLayout linearLayout3, LinearLayout linearLayout4, TextView textView, LinearLayout linearLayout5, TextView textView2, LinearLayout linearLayout6, LinearLayout linearLayout7, TextView textView3, LinearLayout linearLayout8, TextView textView4, TextView textView5, LinearLayout linearLayout9, TextView textView6, TextView textView7, ActivityTopMain2Binding activityTopMain2Binding, TextView textView8, ImageView imageView2, TextView textView9, LinearLayout linearLayout10, LinearLayout linearLayout11, LinearLayout linearLayout12, LinearLayout linearLayout13, LinearLayout linearLayout14, TextView textView10) {
        super(obj, view, i);
        this.documentPrinting = linearLayout;
        this.generalPrinting = linearLayout2;
        this.imageView2 = imageView;
        this.layoutBottom = relativeLayout;
        this.mainFragmentLayout = linearLayout3;
        this.mainHelpDocumentImg = linearLayout4;
        this.mainHelpDocumentTitle = textView;
        this.mainHelpGeneralImg = linearLayout5;
        this.mainHelpGeneralTitle = textView2;
        this.mainHelpLayout = linearLayout6;
        this.mainHelpPuzzleImg = linearLayout7;
        this.mainHelpPuzzleTitle = textView3;
        this.mainHelpRapidImg = linearLayout8;
        this.mainHelpRapidText = textView4;
        this.mainHelpRapidTitle = textView5;
        this.mainHelpStencilImg = linearLayout9;
        this.mainHelpStencilText = textView6;
        this.mainHelpStencilTitle = textView7;
        this.mainTop = activityTopMain2Binding;
        this.printerState = textView8;
        this.printerStateImage = imageView2;
        this.printerStateTip = textView9;
        this.printingLayout = linearLayout10;
        this.printingLayouts = linearLayout11;
        this.puzzlePrinting = linearLayout12;
        this.rapidPrinting = linearLayout13;
        this.stencilPrinting = linearLayout14;
        this.textView7 = textView10;
    }

    public static FragmentMainNew2Binding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static FragmentMainNew2Binding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (FragmentMainNew2Binding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.fragment_main_new2, viewGroup, z, obj);
    }

    public static FragmentMainNew2Binding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static FragmentMainNew2Binding inflate(LayoutInflater layoutInflater, Object obj) {
        return (FragmentMainNew2Binding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.fragment_main_new2, null, false, obj);
    }

    public static FragmentMainNew2Binding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static FragmentMainNew2Binding bind(View view, Object obj) {
        return (FragmentMainNew2Binding) bind(obj, view, R.layout.fragment_main_new2);
    }
}
