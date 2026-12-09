package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public final class ActivityTemplateEditAddtextBinding implements ViewBinding {
    public final Button addTextBtn;
    public final ImageButton addTextBtn1;
    public final EditText addtextEd;
    public final EditText addtextEd1;
    public final TextView contentinfoTv;
    public final TextView contentinfoTv1;
    public final TextView contentinfoTv2;
    private final LinearLayout rootView;

    private ActivityTemplateEditAddtextBinding(LinearLayout linearLayout, Button button, ImageButton imageButton, EditText editText, EditText editText2, TextView textView, TextView textView2, TextView textView3) {
        this.rootView = linearLayout;
        this.addTextBtn = button;
        this.addTextBtn1 = imageButton;
        this.addtextEd = editText;
        this.addtextEd1 = editText2;
        this.contentinfoTv = textView;
        this.contentinfoTv1 = textView2;
        this.contentinfoTv2 = textView3;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static ActivityTemplateEditAddtextBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, null, false);
    }

    public static ActivityTemplateEditAddtextBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        View inflate = layoutInflater.inflate(R.layout.activity_template_edit_addtext, viewGroup, false);
        if (z) {
            viewGroup.addView(inflate);
        }
        return bind(inflate);
    }

    public static ActivityTemplateEditAddtextBinding bind(View view) {
        int i = R.id.add_text_btn;
        Button button = (Button) ViewBindings.findChildViewById(view, R.id.add_text_btn);
        if (button != null) {
            i = R.id.add_text_btn1;
            ImageButton imageButton = (ImageButton) ViewBindings.findChildViewById(view, R.id.add_text_btn1);
            if (imageButton != null) {
                i = R.id.addtext_ed;
                EditText editText = (EditText) ViewBindings.findChildViewById(view, R.id.addtext_ed);
                if (editText != null) {
                    i = R.id.addtext_ed1;
                    EditText editText2 = (EditText) ViewBindings.findChildViewById(view, R.id.addtext_ed1);
                    if (editText2 != null) {
                        i = R.id.contentinfo_tv;
                        TextView textView = (TextView) ViewBindings.findChildViewById(view, R.id.contentinfo_tv);
                        if (textView != null) {
                            i = R.id.contentinfo_tv1;
                            TextView textView2 = (TextView) ViewBindings.findChildViewById(view, R.id.contentinfo_tv1);
                            if (textView2 != null) {
                                i = R.id.contentinfo_tv2;
                                TextView textView3 = (TextView) ViewBindings.findChildViewById(view, R.id.contentinfo_tv2);
                                if (textView3 != null) {
                                    return new ActivityTemplateEditAddtextBinding((LinearLayout) view, button, imageButton, editText, editText2, textView, textView2, textView3);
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
