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
public abstract class FragmentMainNewBinding extends ViewDataBinding {
    public final LinearLayout documentPrinting;
    public final LinearLayout generalPrinting;
    public final ImageView imageView2;
    public final RelativeLayout layoutBottom;
    public final LinearLayout mainFragmentLayout;
    public final ImageView mainHelpDocumentImg;
    public final TextView mainHelpDocumentTitle;
    public final ImageView mainHelpGeneralImg;
    public final TextView mainHelpGeneralTitle;
    public final LinearLayout mainHelpLayout;
    public final ImageView mainHelpPuzzleImg;
    public final TextView mainHelpPuzzleTitle;
    public final ImageView mainHelpRapidImg;
    public final TextView mainHelpRapidText;
    public final TextView mainHelpRapidTitle;
    public final ImageView mainHelpStencilImg;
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
    public FragmentMainNewBinding(Object obj, View view, int i, LinearLayout linearLayout, LinearLayout linearLayout2, ImageView imageView, RelativeLayout relativeLayout, LinearLayout linearLayout3, ImageView imageView2, TextView textView, ImageView imageView3, TextView textView2, LinearLayout linearLayout4, ImageView imageView4, TextView textView3, ImageView imageView5, TextView textView4, TextView textView5, ImageView imageView6, TextView textView6, TextView textView7, ActivityTopMain2Binding activityTopMain2Binding, TextView textView8, ImageView imageView7, TextView textView9, LinearLayout linearLayout5, LinearLayout linearLayout6, LinearLayout linearLayout7, LinearLayout linearLayout8, LinearLayout linearLayout9, TextView textView10) {
        super(obj, view, i);
        this.documentPrinting = linearLayout;
        this.generalPrinting = linearLayout2;
        this.imageView2 = imageView;
        this.layoutBottom = relativeLayout;
        this.mainFragmentLayout = linearLayout3;
        this.mainHelpDocumentImg = imageView2;
        this.mainHelpDocumentTitle = textView;
        this.mainHelpGeneralImg = imageView3;
        this.mainHelpGeneralTitle = textView2;
        this.mainHelpLayout = linearLayout4;
        this.mainHelpPuzzleImg = imageView4;
        this.mainHelpPuzzleTitle = textView3;
        this.mainHelpRapidImg = imageView5;
        this.mainHelpRapidText = textView4;
        this.mainHelpRapidTitle = textView5;
        this.mainHelpStencilImg = imageView6;
        this.mainHelpStencilText = textView6;
        this.mainHelpStencilTitle = textView7;
        this.mainTop = activityTopMain2Binding;
        this.printerState = textView8;
        this.printerStateImage = imageView7;
        this.printerStateTip = textView9;
        this.printingLayout = linearLayout5;
        this.printingLayouts = linearLayout6;
        this.puzzlePrinting = linearLayout7;
        this.rapidPrinting = linearLayout8;
        this.stencilPrinting = linearLayout9;
        this.textView7 = textView10;
    }

    public static FragmentMainNewBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static FragmentMainNewBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (FragmentMainNewBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.fragment_main_new, viewGroup, z, obj);
    }

    public static FragmentMainNewBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static FragmentMainNewBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (FragmentMainNewBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.fragment_main_new, null, false, obj);
    }

    public static FragmentMainNewBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static FragmentMainNewBinding bind(View view, Object obj) {
        return (FragmentMainNewBinding) bind(obj, view, R.layout.fragment_main_new);
    }
}
