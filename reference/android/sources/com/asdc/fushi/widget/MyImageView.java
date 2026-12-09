package com.asdc.fushi.widget;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PointF;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import androidx.appcompat.widget.AppCompatImageView;
import com.xinlan.imageeditlibrary.editimage.utils.RectUtil;

/* loaded from: classes.dex */
public class MyImageView extends AppCompatImageView {
    private static final int MODE_DRAG = 801;
    private static final int MODE_NONE = 291;
    private static final int MODE_ZOOM = 306;
    private Matrix currentMatrix;
    private boolean drawLine;
    public RectF dstRect;
    private float dx;
    private float dy;
    private Context mContext;
    private Paint mLinePaint;
    private OnActionListener mOnActionListener;
    private PointF mid;
    private int mode;
    private float[] preEventCoor;
    private float preMove;
    private float r;
    private float roatetAngle;
    private float rotate;
    private float saveRotate;
    private Matrix savedMatrix;
    private float scale;
    private PointF start;

    /* loaded from: classes.dex */
    public interface OnActionListener {
        void onAction();
    }

    public MyImageView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.drawLine = false;
        this.preMove = 1.0f;
        this.saveRotate = 0.0f;
        this.rotate = 0.0f;
        this.r = 0.0f;
        this.scale = 1.0f;
        this.dx = 0.0f;
        this.dy = 0.0f;
        this.roatetAngle = 0.0f;
        this.mContext = context;
        init();
    }

    public void init() {
        this.currentMatrix = new Matrix();
        this.savedMatrix = new Matrix();
        this.start = new PointF();
        this.mid = new PointF();
        this.mode = MODE_NONE;
        Paint paint = new Paint();
        this.mLinePaint = paint;
        paint.setColor(-1);
        this.mLinePaint.setStrokeWidth(3.0f);
    }

    public void addBitImage(Bitmap bitmap) {
        float width = getWidth() / bitmap.getWidth();
        float height = getHeight() / bitmap.getHeight();
        if (width > height) {
            width = height;
        }
        this.currentMatrix.setScale(width, width);
        int width2 = (int) (bitmap.getWidth() * width);
        int height2 = (int) (bitmap.getHeight() * width);
        this.currentMatrix.postTranslate((getWidth() - width2) / 2, (getHeight() - height2) / 2);
        setImageMatrix(this.currentMatrix);
        setImageBitmap(bitmap);
        float f = 0;
        this.dstRect = new RectF(f, f, bitmap.getWidth() + 0, bitmap.getHeight() + 0);
    }

    public void resetView() {
        this.savedMatrix.set(this.currentMatrix);
        this.mode = MODE_DRAG;
        this.preEventCoor = null;
        setImageMatrix(this.currentMatrix);
    }

    @Override // android.widget.ImageView, android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
    }

    /* JADX WARN: Code restructure failed: missing block: B:10:0x001c, code lost:
    
        if (r1 != 6) goto L38;
     */
    @Override // android.view.View
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public boolean onTouchEvent(MotionEvent motionEvent) {
        this.drawLine = true;
        int action = motionEvent.getAction() & 255;
        if (action == 0) {
            this.savedMatrix.set(this.currentMatrix);
            this.start.set(motionEvent.getX(), motionEvent.getY());
            this.mode = MODE_DRAG;
            this.preEventCoor = null;
        } else {
            if (action == 1) {
                this.drawLine = false;
            } else if (action == 2) {
                int i = this.mode;
                if (i == MODE_DRAG) {
                    this.currentMatrix.set(this.savedMatrix);
                    this.dx = motionEvent.getX() - this.start.x;
                    float y = motionEvent.getY() - this.start.y;
                    this.dy = y;
                    this.currentMatrix.postTranslate(this.dx, y);
                    OnActionListener onActionListener = this.mOnActionListener;
                    if (onActionListener != null) {
                        onActionListener.onAction();
                    }
                } else if (i == 306 && motionEvent.getPointerCount() == 2) {
                    float calSpacing = calSpacing(motionEvent);
                    this.currentMatrix.set(this.savedMatrix);
                    if (calSpacing > 10.0f) {
                        float f = calSpacing / this.preMove;
                        this.scale = f;
                        this.currentMatrix.postScale(f, f, this.mid.x, this.mid.y);
                        OnActionListener onActionListener2 = this.mOnActionListener;
                        if (onActionListener2 != null) {
                            onActionListener2.onAction();
                        }
                    }
                    if (this.preEventCoor != null) {
                        float calRotation = calRotation(motionEvent);
                        this.rotate = calRotation;
                        float f2 = calRotation - this.saveRotate;
                        this.r = f2;
                        this.currentMatrix.postRotate(f2, getMeasuredWidth() / 2, getMeasuredHeight() / 2);
                        this.roatetAngle += this.r;
                        RectF rectF = this.dstRect;
                        RectUtil.rotateRect(rectF, rectF.centerX(), this.dstRect.centerY(), this.roatetAngle);
                        OnActionListener onActionListener3 = this.mOnActionListener;
                        if (onActionListener3 != null) {
                            onActionListener3.onAction();
                        }
                    }
                }
            } else if (action == 5) {
                float calSpacing2 = calSpacing(motionEvent);
                this.preMove = calSpacing2;
                if (calSpacing2 > 10.0f) {
                    this.savedMatrix.set(this.currentMatrix);
                    calMidPoint(this.mid, motionEvent);
                    this.mode = 306;
                }
                float[] fArr = new float[4];
                this.preEventCoor = fArr;
                fArr[0] = motionEvent.getX(0);
                this.preEventCoor[1] = motionEvent.getX(1);
                this.preEventCoor[2] = motionEvent.getY(0);
                this.preEventCoor[3] = motionEvent.getY(1);
                this.saveRotate = calRotation(motionEvent);
            }
            this.savedMatrix.set(this.currentMatrix);
            this.preEventCoor = null;
        }
        setImageMatrix(this.currentMatrix);
        return true;
    }

    private float calSpacing(MotionEvent motionEvent) {
        float x = motionEvent.getX(0) - motionEvent.getX(1);
        float y = motionEvent.getY(0) - motionEvent.getY(1);
        return (float) Math.sqrt((x * x) + (y * y));
    }

    private void calMidPoint(PointF pointF, MotionEvent motionEvent) {
        pointF.set((motionEvent.getX(0) + motionEvent.getX(1)) / 2.0f, (motionEvent.getY(0) + motionEvent.getY(1)) / 2.0f);
    }

    private float calRotation(MotionEvent motionEvent) {
        return (float) Math.toDegrees(Math.atan2(motionEvent.getY(0) - motionEvent.getY(1), motionEvent.getX(0) - motionEvent.getX(1)));
    }

    public void drawLine(Canvas canvas) {
        float f = this.dstRect.left;
        float f2 = this.dstRect.top;
        float f3 = this.dstRect.right;
        float f4 = this.dstRect.bottom;
        canvas.translate(this.dx, this.dy);
        canvas.rotate(this.roatetAngle, this.dstRect.centerX(), this.dstRect.centerY());
        float f5 = this.scale;
        canvas.scale(f5, f5, this.mid.x, this.mid.y);
        float f6 = f3 - f;
        float f7 = f + (f6 / 3.0f);
        canvas.drawLine(f7, f2, f7, f4, this.mLinePaint);
        float f8 = f + ((f6 * 2.0f) / 3.0f);
        canvas.drawLine(f8, f2, f8, f4, this.mLinePaint);
        float f9 = f4 - f2;
        float f10 = f2 + (f9 / 3.0f);
        canvas.drawLine(f, f10, f3, f10, this.mLinePaint);
        float f11 = f2 + ((f9 * 2.0f) / 3.0f);
        canvas.drawLine(f, f11, f3, f11, this.mLinePaint);
    }

    public void setOnActionListener(OnActionListener onActionListener) {
        this.mOnActionListener = onActionListener;
    }
}
