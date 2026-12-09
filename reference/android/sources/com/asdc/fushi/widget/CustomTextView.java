package com.asdc.fushi.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.content.ContextCompat;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public class CustomTextView extends AppCompatTextView {
    private boolean isSelected;

    public CustomTextView(Context context) {
        this(context, null);
    }

    public CustomTextView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public CustomTextView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        init(attributeSet);
    }

    private void init(AttributeSet attributeSet) {
        setTextColor(ContextCompat.getColorStateList(getContext(), R.color.custom_textview_color_selector));
        setBackground(ContextCompat.getDrawable(getContext(), R.drawable.custom_textview_bg_selector));
        if (attributeSet != null) {
            TypedArray obtainStyledAttributes = getContext().obtainStyledAttributes(attributeSet, R.styleable.CustomTextView);
            this.isSelected = obtainStyledAttributes.getBoolean(0, false);
            obtainStyledAttributes.recycle();
            setSelected(this.isSelected);
        }
    }

    @Override // android.widget.TextView, android.view.View
    public void setSelected(boolean z) {
        super.setSelected(z);
        this.isSelected = z;
    }

    @Override // android.view.View
    public boolean isSelected() {
        return this.isSelected;
    }
}
