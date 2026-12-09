package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public final class ActivityTemplateEditAddtext2Binding implements ViewBinding {
    public final EditText addtextEd;
    public final ImageView imageviewAlignHorizontal;
    public final ImageView imageviewAlignVertical;
    public final LinearLayout layoutAlign;
    private final LinearLayout rootView;
    public final RecyclerView textColorRecycle;
    public final RecyclerView textFontRecycle;

    private ActivityTemplateEditAddtext2Binding(LinearLayout linearLayout, EditText editText, ImageView imageView, ImageView imageView2, LinearLayout linearLayout2, RecyclerView recyclerView, RecyclerView recyclerView2) {
        this.rootView = linearLayout;
        this.addtextEd = editText;
        this.imageviewAlignHorizontal = imageView;
        this.imageviewAlignVertical = imageView2;
        this.layoutAlign = linearLayout2;
        this.textColorRecycle = recyclerView;
        this.textFontRecycle = recyclerView2;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static ActivityTemplateEditAddtext2Binding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, null, false);
    }

    public static ActivityTemplateEditAddtext2Binding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        View inflate = layoutInflater.inflate(R.layout.activity_template_edit_addtext2, viewGroup, false);
        if (z) {
            viewGroup.addView(inflate);
        }
        return bind(inflate);
    }

    public static ActivityTemplateEditAddtext2Binding bind(View view) {
        int i = R.id.addtext_ed;
        EditText editText = (EditText) ViewBindings.findChildViewById(view, R.id.addtext_ed);
        if (editText != null) {
            i = R.id.imageview_align_horizontal;
            ImageView imageView = (ImageView) ViewBindings.findChildViewById(view, R.id.imageview_align_horizontal);
            if (imageView != null) {
                i = R.id.imageview_align_vertical;
                ImageView imageView2 = (ImageView) ViewBindings.findChildViewById(view, R.id.imageview_align_vertical);
                if (imageView2 != null) {
                    i = R.id.layout_align;
                    LinearLayout linearLayout = (LinearLayout) ViewBindings.findChildViewById(view, R.id.layout_align);
                    if (linearLayout != null) {
                        i = R.id.text_color_recycle;
                        RecyclerView recyclerView = (RecyclerView) ViewBindings.findChildViewById(view, R.id.text_color_recycle);
                        if (recyclerView != null) {
                            i = R.id.text_font_recycle;
                            RecyclerView recyclerView2 = (RecyclerView) ViewBindings.findChildViewById(view, R.id.text_font_recycle);
                            if (recyclerView2 != null) {
                                return new ActivityTemplateEditAddtext2Binding((LinearLayout) view, editText, imageView, imageView2, linearLayout, recyclerView, recyclerView2);
                            }
                        }
                    }
                }
            }
        }
        throw new NullPointerException("Missing required view with ID: ".concat(view.getResources().getResourceName(i)));
    }
}
