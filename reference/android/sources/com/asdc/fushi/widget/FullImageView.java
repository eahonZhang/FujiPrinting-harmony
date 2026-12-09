package com.asdc.fushi.widget;

import android.content.Context;
import android.graphics.Matrix;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.ViewTreeObserver;
import android.widget.ImageView;

/* loaded from: classes.dex */
public class FullImageView extends ImageView implements ViewTreeObserver.OnGlobalLayoutListener {
    private static final boolean DEBUG = true;
    private Matrix matrix;
    private boolean once;

    public FullImageView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public FullImageView(Context context) {
        this(context, null);
    }

    public FullImageView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        init();
    }

    private void init() {
        this.once = true;
        this.matrix = new Matrix();
    }

    @Override // android.widget.ImageView, android.view.View
    protected void onAttachedToWindow() {
        getViewTreeObserver().addOnGlobalLayoutListener(this);
        super.onAttachedToWindow();
    }

    @Override // android.widget.ImageView, android.view.View
    protected void onDetachedFromWindow() {
        getViewTreeObserver().removeOnGlobalLayoutListener(this);
        super.onDetachedFromWindow();
    }

    @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
    public void onGlobalLayout() {
        if (this.once) {
            int width = getWidth();
            int height = getHeight();
            Drawable drawable = getDrawable();
            if (drawable == null) {
                return;
            }
            System.out.println("drawable: " + drawable);
            int intrinsicWidth = drawable.getIntrinsicWidth();
            int intrinsicHeight = drawable.getIntrinsicHeight();
            System.out.println("dw: " + intrinsicWidth);
            System.out.println("dh: " + intrinsicHeight);
            System.out.println("width: " + width);
            System.out.println("height: " + height);
            float f = 1.0f;
            float f2 = ((float) width) * 1.0f;
            float f3 = intrinsicWidth;
            float f4 = height * 1.0f;
            float f5 = intrinsicHeight;
            this.matrix.postTranslate(Math.round((f2 / 2.0f) - ((f3 * 1.0f) / 2.0f)), Math.round((f4 / 2.0f) - ((f5 * 1.0f) / 2.0f)));
            if (intrinsicWidth > width && intrinsicHeight < height) {
                f = f4 / f5;
                System.out.println("case 1:" + f);
            }
            if (intrinsicWidth < width && intrinsicHeight > height) {
                f = f2 / f3;
                System.out.println("case 2:" + f);
            }
            if (intrinsicWidth > width && intrinsicHeight > height) {
                f = Math.max(f2 / f3, f4 / f5);
                System.out.println("case 3:" + f);
            }
            if (intrinsicWidth < width && intrinsicHeight < height) {
                f = Math.max(f2 / f3, f4 / f5);
                System.out.println("case 4:" + f);
            }
            System.out.println("scale: " + f);
            this.matrix.postScale(f, f, (float) (width / 2), (float) (height / 2));
            setImageMatrix(this.matrix);
            this.once = false;
        }
    }
}
