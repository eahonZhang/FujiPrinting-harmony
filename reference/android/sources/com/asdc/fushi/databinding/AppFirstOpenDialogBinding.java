package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public final class AppFirstOpenDialogBinding implements ViewBinding {
    public final TextView bottomLeft;
    public final TextView bottomRight;
    private final LinearLayout rootView;
    public final LinearLayout weightDialogAlertBottombar;
    public final LinearLayout weightDialogAlertTopbar;
    public final LinearLayout weightDialogConfirmLayout;
    public final TextView weightDialogMessage;
    public final TextView weightDialogTitle;

    private AppFirstOpenDialogBinding(LinearLayout linearLayout, TextView textView, TextView textView2, LinearLayout linearLayout2, LinearLayout linearLayout3, LinearLayout linearLayout4, TextView textView3, TextView textView4) {
        this.rootView = linearLayout;
        this.bottomLeft = textView;
        this.bottomRight = textView2;
        this.weightDialogAlertBottombar = linearLayout2;
        this.weightDialogAlertTopbar = linearLayout3;
        this.weightDialogConfirmLayout = linearLayout4;
        this.weightDialogMessage = textView3;
        this.weightDialogTitle = textView4;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static AppFirstOpenDialogBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, null, false);
    }

    public static AppFirstOpenDialogBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        View inflate = layoutInflater.inflate(R.layout.app_first_open_dialog, viewGroup, false);
        if (z) {
            viewGroup.addView(inflate);
        }
        return bind(inflate);
    }

    public static AppFirstOpenDialogBinding bind(View view) {
        int i = R.id.bottom_left;
        TextView textView = (TextView) ViewBindings.findChildViewById(view, R.id.bottom_left);
        if (textView != null) {
            i = R.id.bottom_right;
            TextView textView2 = (TextView) ViewBindings.findChildViewById(view, R.id.bottom_right);
            if (textView2 != null) {
                i = R.id.weight_dialog_alert_bottombar;
                LinearLayout linearLayout = (LinearLayout) ViewBindings.findChildViewById(view, R.id.weight_dialog_alert_bottombar);
                if (linearLayout != null) {
                    i = R.id.weight_dialog_alert_topbar;
                    LinearLayout linearLayout2 = (LinearLayout) ViewBindings.findChildViewById(view, R.id.weight_dialog_alert_topbar);
                    if (linearLayout2 != null) {
                        LinearLayout linearLayout3 = (LinearLayout) view;
                        i = R.id.weight_dialog_message;
                        TextView textView3 = (TextView) ViewBindings.findChildViewById(view, R.id.weight_dialog_message);
                        if (textView3 != null) {
                            i = R.id.weight_dialog_title;
                            TextView textView4 = (TextView) ViewBindings.findChildViewById(view, R.id.weight_dialog_title);
                            if (textView4 != null) {
                                return new AppFirstOpenDialogBinding(linearLayout3, textView, textView2, linearLayout, linearLayout2, linearLayout3, textView3, textView4);
                            }
                        }
                    }
                }
            }
        }
        throw new NullPointerException("Missing required view with ID: ".concat(view.getResources().getResourceName(i)));
    }
}
