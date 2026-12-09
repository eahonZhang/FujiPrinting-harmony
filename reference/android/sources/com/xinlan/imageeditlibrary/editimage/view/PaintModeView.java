package com.xinlan.imageeditlibrary.editimage.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import androidx.core.internal.view.SupportMenu;

/* loaded from: classes.dex */
public class PaintModeView extends View {
    private Paint mPaint;
    private float mRadius;
    private int mStokeColor;
    private float mStokeWidth;

    public PaintModeView(Context context) {
        super(context);
        this.mStokeWidth = -1.0f;
        initView(context);
    }

    public PaintModeView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mStokeWidth = -1.0f;
        initView(context);
    }

    public PaintModeView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mStokeWidth = -1.0f;
        initView(context);
    }

    protected void initView(Context context) {
        Paint paint = new Paint();
        this.mPaint = paint;
        paint.setAntiAlias(true);
        this.mPaint.setColor(SupportMenu.CATEGORY_MASK);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        this.mPaint.setColor(this.mStokeColor);
        this.mRadius = this.mStokeWidth;
        canvas.drawCircle(getWidth() >> 1, getHeight() >> 1, this.mRadius, this.mPaint);
    }

    public void setPaintStrokeColor(int i) {
        this.mStokeColor = i;
        invalidate();
    }

    public void setPaintStrokeWidth(float f) {
        this.mStokeWidth = f;
        invalidate();
    }

    public float getStokenWidth() {
        if (this.mStokeWidth < 0.0f) {
            this.mStokeWidth = getMeasuredHeight();
        }
        return this.mStokeWidth;
    }

    public int getStokenColor() {
        return this.mStokeColor;
    }
}
