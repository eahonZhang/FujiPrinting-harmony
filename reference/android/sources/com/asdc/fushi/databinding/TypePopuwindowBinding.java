package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.asdc.fushi.R;
import com.asdc.fushi.widget.wheelView.WheelView;

/* loaded from: classes.dex */
public final class TypePopuwindowBinding implements ViewBinding {
    public final Button Determine;
    public final Button cancel;
    private final LinearLayout rootView;
    public final TextView typePopTitle;
    public final LinearLayout wheelViewLayout;
    public final WheelView wheelViewType1;
    public final WheelView wheelViewType2;
    public final WheelView wheelViewType3;

    private TypePopuwindowBinding(LinearLayout linearLayout, Button button, Button button2, TextView textView, LinearLayout linearLayout2, WheelView wheelView, WheelView wheelView2, WheelView wheelView3) {
        this.rootView = linearLayout;
        this.Determine = button;
        this.cancel = button2;
        this.typePopTitle = textView;
        this.wheelViewLayout = linearLayout2;
        this.wheelViewType1 = wheelView;
        this.wheelViewType2 = wheelView2;
        this.wheelViewType3 = wheelView3;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static TypePopuwindowBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, null, false);
    }

    public static TypePopuwindowBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        View inflate = layoutInflater.inflate(R.layout.type_popuwindow, viewGroup, false);
        if (z) {
            viewGroup.addView(inflate);
        }
        return bind(inflate);
    }

    public static TypePopuwindowBinding bind(View view) {
        int i = R.id.Determine;
        Button button = (Button) ViewBindings.findChildViewById(view, R.id.Determine);
        if (button != null) {
            i = R.id.cancel;
            Button button2 = (Button) ViewBindings.findChildViewById(view, R.id.cancel);
            if (button2 != null) {
                i = R.id.type_pop_title;
                TextView textView = (TextView) ViewBindings.findChildViewById(view, R.id.type_pop_title);
                if (textView != null) {
                    i = R.id.wheel_view_layout;
                    LinearLayout linearLayout = (LinearLayout) ViewBindings.findChildViewById(view, R.id.wheel_view_layout);
                    if (linearLayout != null) {
                        i = R.id.wheel_view_type1;
                        WheelView wheelView = (WheelView) ViewBindings.findChildViewById(view, R.id.wheel_view_type1);
                        if (wheelView != null) {
                            i = R.id.wheel_view_type2;
                            WheelView wheelView2 = (WheelView) ViewBindings.findChildViewById(view, R.id.wheel_view_type2);
                            if (wheelView2 != null) {
                                i = R.id.wheel_view_type3;
                                WheelView wheelView3 = (WheelView) ViewBindings.findChildViewById(view, R.id.wheel_view_type3);
                                if (wheelView3 != null) {
                                    return new TypePopuwindowBinding((LinearLayout) view, button, button2, textView, linearLayout, wheelView, wheelView2, wheelView3);
                                }
                            }
                        }
                    }
                }
            }
        }
        throw new NullPointerException("Missing required view with ID: ".concat(view.getResources().getResourceName(i)));
    }
}
