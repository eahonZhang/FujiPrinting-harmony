package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public final class WifiConfigDialogBinding implements ViewBinding {
    private final LinearLayout rootView;
    public final Button wifiDialogCancel;
    public final Button wifiDialogCertain;
    public final EditText wifiDialogPsw;

    private WifiConfigDialogBinding(LinearLayout linearLayout, Button button, Button button2, EditText editText) {
        this.rootView = linearLayout;
        this.wifiDialogCancel = button;
        this.wifiDialogCertain = button2;
        this.wifiDialogPsw = editText;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static WifiConfigDialogBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, null, false);
    }

    public static WifiConfigDialogBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        View inflate = layoutInflater.inflate(R.layout.wifi_config_dialog, viewGroup, false);
        if (z) {
            viewGroup.addView(inflate);
        }
        return bind(inflate);
    }

    public static WifiConfigDialogBinding bind(View view) {
        int i = R.id.wifiDialogCancel;
        Button button = (Button) ViewBindings.findChildViewById(view, R.id.wifiDialogCancel);
        if (button != null) {
            i = R.id.wifiDialogCertain;
            Button button2 = (Button) ViewBindings.findChildViewById(view, R.id.wifiDialogCertain);
            if (button2 != null) {
                i = R.id.wifiDialogPsw;
                EditText editText = (EditText) ViewBindings.findChildViewById(view, R.id.wifiDialogPsw);
                if (editText != null) {
                    return new WifiConfigDialogBinding((LinearLayout) view, button, button2, editText);
                }
            }
        }
        throw new NullPointerException("Missing required view with ID: ".concat(view.getResources().getResourceName(i)));
    }
}
