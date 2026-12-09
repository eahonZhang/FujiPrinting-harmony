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
public abstract class FragmentMainBinding extends ViewDataBinding {
    public final LinearLayout documentPrinting;
    public final LinearLayout generalPrinting;
    public final RelativeLayout layoutBottom;
    public final RelativeLayout mainFragmentLayout;
    public final ImageView mainHelpDocumentImg;
    public final TextView mainHelpDocumentTitle;
    public final ImageView mainHelpGeneralImg;
    public final TextView mainHelpGeneralTitle;
    public final LinearLayout mainHelpLayout;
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
    public final LinearLayout rapidPrinting;
    public final LinearLayout stencilPrinting;

    /* JADX INFO: Access modifiers changed from: protected */
    public FragmentMainBinding(Object obj, View view, int i, LinearLayout linearLayout, LinearLayout linearLayout2, RelativeLayout relativeLayout, RelativeLayout relativeLayout2, ImageView imageView, TextView textView, ImageView imageView2, TextView textView2, LinearLayout linearLayout3, ImageView imageView3, TextView textView3, TextView textView4, ImageView imageView4, TextView textView5, TextView textView6, ActivityTopMain2Binding activityTopMain2Binding, TextView textView7, ImageView imageView5, TextView textView8, LinearLayout linearLayout4, LinearLayout linearLayout5) {
        super(obj, view, i);
        this.documentPrinting = linearLayout;
        this.generalPrinting = linearLayout2;
        this.layoutBottom = relativeLayout;
        this.mainFragmentLayout = relativeLayout2;
        this.mainHelpDocumentImg = imageView;
        this.mainHelpDocumentTitle = textView;
        this.mainHelpGeneralImg = imageView2;
        this.mainHelpGeneralTitle = textView2;
        this.mainHelpLayout = linearLayout3;
        this.mainHelpRapidImg = imageView3;
        this.mainHelpRapidText = textView3;
        this.mainHelpRapidTitle = textView4;
        this.mainHelpStencilImg = imageView4;
        this.mainHelpStencilText = textView5;
        this.mainHelpStencilTitle = textView6;
        this.mainTop = activityTopMain2Binding;
        this.printerState = textView7;
        this.printerStateImage = imageView5;
        this.printerStateTip = textView8;
        this.rapidPrinting = linearLayout4;
        this.stencilPrinting = linearLayout5;
    }

    public static FragmentMainBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        return inflate(layoutInflater, viewGroup, z, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static FragmentMainBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z, Object obj) {
        return (FragmentMainBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.fragment_main, viewGroup, z, obj);
    }

    public static FragmentMainBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static FragmentMainBinding inflate(LayoutInflater layoutInflater, Object obj) {
        return (FragmentMainBinding) ViewDataBinding.inflateInternal(layoutInflater, R.layout.fragment_main, null, false, obj);
    }

    public static FragmentMainBinding bind(View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @Deprecated
    public static FragmentMainBinding bind(View view, Object obj) {
        return (FragmentMainBinding) bind(obj, view, R.layout.fragment_main);
    }
}
