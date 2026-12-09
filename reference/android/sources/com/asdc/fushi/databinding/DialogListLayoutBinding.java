package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public final class DialogListLayoutBinding implements ViewBinding {
    public final ListView bleDeviceList;
    public final ImageView detailItemQuit;
    public final RelativeLayout dialogLayout;
    public final LinearLayout dialogListLinear;
    private final RelativeLayout rootView;
    public final TextView title;

    private DialogListLayoutBinding(RelativeLayout relativeLayout, ListView listView, ImageView imageView, RelativeLayout relativeLayout2, LinearLayout linearLayout, TextView textView) {
        this.rootView = relativeLayout;
        this.bleDeviceList = listView;
        this.detailItemQuit = imageView;
        this.dialogLayout = relativeLayout2;
        this.dialogListLinear = linearLayout;
        this.title = textView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public RelativeLayout getRoot() {
        return this.rootView;
    }

    public static DialogListLayoutBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, null, false);
    }

    public static DialogListLayoutBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        View inflate = layoutInflater.inflate(R.layout.dialog_list_layout, viewGroup, false);
        if (z) {
            viewGroup.addView(inflate);
        }
        return bind(inflate);
    }

    public static DialogListLayoutBinding bind(View view) {
        int i = R.id.ble_device_list;
        ListView listView = (ListView) ViewBindings.findChildViewById(view, R.id.ble_device_list);
        if (listView != null) {
            i = R.id.detail_item_quit;
            ImageView imageView = (ImageView) ViewBindings.findChildViewById(view, R.id.detail_item_quit);
            if (imageView != null) {
                RelativeLayout relativeLayout = (RelativeLayout) view;
                i = R.id.dialog_list_linear;
                LinearLayout linearLayout = (LinearLayout) ViewBindings.findChildViewById(view, R.id.dialog_list_linear);
                if (linearLayout != null) {
                    i = R.id.title;
                    TextView textView = (TextView) ViewBindings.findChildViewById(view, R.id.title);
                    if (textView != null) {
                        return new DialogListLayoutBinding(relativeLayout, listView, imageView, relativeLayout, linearLayout, textView);
                    }
                }
            }
        }
        throw new NullPointerException("Missing required view with ID: ".concat(view.getResources().getResourceName(i)));
    }
}
