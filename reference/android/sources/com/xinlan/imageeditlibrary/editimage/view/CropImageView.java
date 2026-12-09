package com.xinlan.imageeditlibrary.editimage.view;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import com.xinlan.imageeditlibrary.R;
import com.xinlan.imageeditlibrary.editimage.utils.PaintUtil;

/* loaded from: classes.dex */
public class CropImageView extends View {
    private static int STATUS_IDLE = 1;
    private static int STATUS_MOVE = 2;
    private static int STATUS_SCALE = 3;
    private int CIRCLE_WIDTH;
    private RectF backDownRect;
    private RectF backLeftRect;
    private RectF backRightRect;
    private RectF backUpRect;
    private Bitmap circleBit;
    private Rect circleRect;
    private RectF cropRect;
    private RectF imageRect;
    private RectF leftBottomRect;
    private RectF leftTopCircleRect;
    private Bitmap leftbottomBit;
    private Rect leftbottomRect;
    private Bitmap lefttopBit;
    private Rect lefttopRect;
    private Paint mBackgroundPaint;
    private Context mContext;
    private Paint mLinePaint;
    private float oldx;
    private float oldy;
    private float ratio;
    private RectF rightBottomRect;
    private RectF rightTopCircleRect;
    private Bitmap rightbottomBit;
    private Rect rightbottomRect;
    private Bitmap righttopBit;
    private Rect righttopRect;
    private int selectedControllerCicle;
    private int status;
    private RectF tempRect;

    public CropImageView(Context context) {
        super(context);
        this.CIRCLE_WIDTH = 46;
        this.status = STATUS_IDLE;
        this.backUpRect = new RectF();
        this.backLeftRect = new RectF();
        this.backRightRect = new RectF();
        this.backDownRect = new RectF();
        this.cropRect = new RectF();
        this.circleRect = new Rect();
        this.lefttopRect = new Rect();
        this.leftbottomRect = new Rect();
        this.righttopRect = new Rect();
        this.rightbottomRect = new Rect();
        this.imageRect = new RectF();
        this.tempRect = new RectF();
        this.ratio = -1.0f;
        init(context);
    }

    public CropImageView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.CIRCLE_WIDTH = 46;
        this.status = STATUS_IDLE;
        this.backUpRect = new RectF();
        this.backLeftRect = new RectF();
        this.backRightRect = new RectF();
        this.backDownRect = new RectF();
        this.cropRect = new RectF();
        this.circleRect = new Rect();
        this.lefttopRect = new Rect();
        this.leftbottomRect = new Rect();
        this.righttopRect = new Rect();
        this.rightbottomRect = new Rect();
        this.imageRect = new RectF();
        this.tempRect = new RectF();
        this.ratio = -1.0f;
        init(context);
    }

    public CropImageView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.CIRCLE_WIDTH = 46;
        this.status = STATUS_IDLE;
        this.backUpRect = new RectF();
        this.backLeftRect = new RectF();
        this.backRightRect = new RectF();
        this.backDownRect = new RectF();
        this.cropRect = new RectF();
        this.circleRect = new Rect();
        this.lefttopRect = new Rect();
        this.leftbottomRect = new Rect();
        this.righttopRect = new Rect();
        this.rightbottomRect = new Rect();
        this.imageRect = new RectF();
        this.tempRect = new RectF();
        this.ratio = -1.0f;
        init(context);
    }

    private void init(Context context) {
        this.mContext = context;
        this.mBackgroundPaint = PaintUtil.newBackgroundPaint(context);
        Paint paint = new Paint();
        this.mLinePaint = paint;
        paint.setColor(-1);
        this.mLinePaint.setStrokeWidth(5.0f);
        Bitmap decodeResource = BitmapFactory.decodeResource(context.getResources(), R.drawable.sticker_rotate2);
        this.circleBit = decodeResource;
        this.circleRect.set(0, 0, decodeResource.getWidth(), this.circleBit.getHeight());
        int i = this.CIRCLE_WIDTH;
        this.leftTopCircleRect = new RectF(0.0f, 0.0f, i, i);
        this.rightTopCircleRect = new RectF(this.leftTopCircleRect);
        this.leftBottomRect = new RectF(this.leftTopCircleRect);
        this.rightBottomRect = new RectF(this.leftTopCircleRect);
    }

    public void setCropRect(RectF rectF) {
        this.imageRect.set(rectF);
        this.cropRect.set(rectF);
        invalidate();
    }

    public void setRatioCropRect(RectF rectF, float f) {
        float width;
        float f2;
        float f3;
        this.ratio = f;
        if (f < 0.0f) {
            setCropRect(rectF);
            return;
        }
        this.imageRect.set(rectF);
        this.cropRect.set(rectF);
        if (this.cropRect.width() >= this.cropRect.height()) {
            f2 = (int) this.cropRect.height();
            f3 = this.ratio;
        } else {
            width = (int) rectF.width();
            f2 = width / this.ratio;
            if (f2 > this.cropRect.height()) {
                f2 = (int) this.cropRect.height();
                f3 = this.ratio;
            }
            scaleRect(this.cropRect, width / this.cropRect.width(), f2 / this.cropRect.height());
            invalidate();
        }
        width = f3 * f2;
        scaleRect(this.cropRect, width / this.cropRect.width(), f2 / this.cropRect.height());
        invalidate();
    }

    @Override // android.view.View
    public void draw(Canvas canvas) {
        super.draw(canvas);
        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }
        float f = width;
        this.backUpRect.set(0.0f, 0.0f, f, this.cropRect.top);
        this.backLeftRect.set(0.0f, this.cropRect.top, this.cropRect.left, this.cropRect.bottom);
        this.backRightRect.set(this.cropRect.right, this.cropRect.top, f, this.cropRect.bottom);
        this.backDownRect.set(0.0f, this.cropRect.bottom, f, height);
        canvas.drawRect(this.backUpRect, this.mBackgroundPaint);
        canvas.drawRect(this.backLeftRect, this.mBackgroundPaint);
        canvas.drawRect(this.backRightRect, this.mBackgroundPaint);
        canvas.drawRect(this.backDownRect, this.mBackgroundPaint);
        float f2 = this.CIRCLE_WIDTH >> 1;
        this.leftTopCircleRect.set(this.cropRect.left - f2, this.cropRect.top - f2, this.cropRect.left + f2, this.cropRect.top + f2);
        this.rightTopCircleRect.set(this.cropRect.right - f2, this.cropRect.top - f2, this.cropRect.right + f2, this.cropRect.top + f2);
        this.leftBottomRect.set(this.cropRect.left - f2, this.cropRect.bottom - f2, this.cropRect.left + f2, this.cropRect.bottom + f2);
        this.rightBottomRect.set(this.cropRect.right - f2, this.cropRect.bottom - f2, this.cropRect.right + f2, this.cropRect.bottom + f2);
        canvas.drawLine(this.cropRect.left, this.cropRect.top, this.cropRect.right, this.cropRect.top, this.mLinePaint);
        canvas.drawLine(this.cropRect.left, this.cropRect.top, this.cropRect.left, this.cropRect.bottom, this.mLinePaint);
        canvas.drawLine(this.cropRect.left, this.cropRect.bottom, this.cropRect.right, this.cropRect.bottom, this.mLinePaint);
        canvas.drawLine(this.cropRect.right, this.cropRect.top, this.cropRect.right, this.cropRect.bottom, this.mLinePaint);
        canvas.drawBitmap(this.circleBit, this.circleRect, this.leftTopCircleRect, (Paint) null);
        canvas.drawBitmap(this.circleBit, this.circleRect, this.rightTopCircleRect, (Paint) null);
        canvas.drawBitmap(this.circleBit, this.circleRect, this.leftBottomRect, (Paint) null);
        canvas.drawBitmap(this.circleBit, this.circleRect, this.rightBottomRect, (Paint) null);
    }

    /* JADX WARN: Code restructure failed: missing block: B:7:0x001b, code lost:
    
        if (r1 != 3) goto L24;
     */
    @Override // android.view.View
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public boolean onTouchEvent(MotionEvent motionEvent) {
        boolean onTouchEvent = super.onTouchEvent(motionEvent);
        int action = motionEvent.getAction();
        float x = motionEvent.getX();
        float y = motionEvent.getY();
        int i = action & 255;
        if (i == 0) {
            int isSeletedControllerCircle = isSeletedControllerCircle(x, y);
            if (isSeletedControllerCircle > 0) {
                this.selectedControllerCicle = isSeletedControllerCircle;
                this.status = STATUS_SCALE;
            } else if (this.cropRect.contains(x, y)) {
                this.status = STATUS_MOVE;
            }
            onTouchEvent = true;
        } else {
            if (i != 1) {
                if (i == 2) {
                    int i2 = this.status;
                    if (i2 == STATUS_SCALE) {
                        scaleCropController(x, y);
                    } else if (i2 == STATUS_MOVE) {
                        translateCrop(x - this.oldx, y - this.oldy);
                    }
                }
            }
            this.status = STATUS_IDLE;
        }
        this.oldx = x;
        this.oldy = y;
        return onTouchEvent;
    }

    private void translateCrop(float f, float f2) {
        this.tempRect.set(this.cropRect);
        translateRect(this.cropRect, f, f2);
        float f3 = this.imageRect.left - this.cropRect.left;
        if (f3 > 0.0f) {
            translateRect(this.cropRect, f3, 0.0f);
        }
        float f4 = this.imageRect.right - this.cropRect.right;
        if (f4 < 0.0f) {
            translateRect(this.cropRect, f4, 0.0f);
        }
        float f5 = this.imageRect.top - this.cropRect.top;
        if (f5 > 0.0f) {
            translateRect(this.cropRect, 0.0f, f5);
        }
        float f6 = this.imageRect.bottom - this.cropRect.bottom;
        if (f6 < 0.0f) {
            translateRect(this.cropRect, 0.0f, f6);
        }
        invalidate();
    }

    private static final void translateRect(RectF rectF, float f, float f2) {
        rectF.left += f;
        rectF.right += f;
        rectF.top += f2;
        rectF.bottom += f2;
    }

    private void scaleCropController(float f, float f2) {
        this.tempRect.set(this.cropRect);
        int i = this.selectedControllerCicle;
        if (i == 1) {
            this.cropRect.left = f;
            this.cropRect.top = f2;
        } else if (i == 2) {
            this.cropRect.right = f;
            this.cropRect.top = f2;
        } else if (i == 3) {
            this.cropRect.left = f;
            this.cropRect.bottom = f2;
        } else if (i == 4) {
            this.cropRect.right = f;
            this.cropRect.bottom = f2;
        }
        if (this.ratio < 0.0f) {
            validateCropRect();
            invalidate();
            return;
        }
        int i2 = this.selectedControllerCicle;
        if (i2 == 1 || i2 == 2) {
            RectF rectF = this.cropRect;
            rectF.bottom = ((rectF.right - this.cropRect.left) / this.ratio) + this.cropRect.top;
        } else if (i2 == 3 || i2 == 4) {
            RectF rectF2 = this.cropRect;
            rectF2.top = rectF2.bottom - ((this.cropRect.right - this.cropRect.left) / this.ratio);
        }
        if (this.cropRect.left < this.imageRect.left || this.cropRect.right > this.imageRect.right || this.cropRect.top < this.imageRect.top || this.cropRect.bottom > this.imageRect.bottom || this.cropRect.width() < this.CIRCLE_WIDTH || this.cropRect.height() < this.CIRCLE_WIDTH) {
            this.cropRect.set(this.tempRect);
        }
        invalidate();
    }

    private void validateCropRect() {
        if (this.cropRect.width() < this.CIRCLE_WIDTH) {
            this.cropRect.left = this.tempRect.left;
            this.cropRect.right = this.tempRect.right;
        }
        if (this.cropRect.height() < this.CIRCLE_WIDTH) {
            this.cropRect.top = this.tempRect.top;
            this.cropRect.bottom = this.tempRect.bottom;
        }
        if (this.cropRect.left < this.imageRect.left) {
            this.cropRect.left = this.imageRect.left;
        }
        if (this.cropRect.right > this.imageRect.right) {
            this.cropRect.right = this.imageRect.right;
        }
        if (this.cropRect.top < this.imageRect.top) {
            this.cropRect.top = this.imageRect.top;
        }
        if (this.cropRect.bottom > this.imageRect.bottom) {
            this.cropRect.bottom = this.imageRect.bottom;
        }
    }

    private int isSeletedControllerCircle(float f, float f2) {
        if (this.leftTopCircleRect.contains(f, f2)) {
            return 1;
        }
        if (this.rightTopCircleRect.contains(f, f2)) {
            return 2;
        }
        if (this.leftBottomRect.contains(f, f2)) {
            return 3;
        }
        return this.rightBottomRect.contains(f, f2) ? 4 : -1;
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        super.onMeasure(i, i2);
    }

    public RectF getCropRect() {
        return new RectF(this.cropRect);
    }

    private static void scaleRect(RectF rectF, float f, float f2) {
        float width = rectF.width();
        float height = rectF.height();
        float f3 = ((f * width) - width) / 2.0f;
        float f4 = ((f2 * height) - height) / 2.0f;
        rectF.left -= f3;
        rectF.top -= f4;
        rectF.right += f3;
        rectF.bottom += f4;
    }

    private static void scaleRect(RectF rectF, float f) {
        scaleRect(rectF, f, f);
    }

    public float getRatio() {
        return this.ratio;
    }

    public void setRatio(float f) {
        this.ratio = f;
    }
}
