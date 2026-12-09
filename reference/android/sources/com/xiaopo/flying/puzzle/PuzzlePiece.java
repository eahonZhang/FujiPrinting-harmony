package com.xiaopo.flying.puzzle;

import android.animation.ValueAnimator;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PointF;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/* loaded from: classes.dex */
public class PuzzlePiece {
    private static final String TAG = "PuzzlePiece";
    private ValueAnimator animator;
    private Area area;
    private final PointF centerPoint;
    private Drawable drawable;
    private Matrix matrix;
    private float previousMoveX;
    private float previousMoveY;
    private Matrix tempMatrix;
    private int duration = 300;
    private int zoomNumber = 0;
    private Matrix previousMatrix = new Matrix();
    private Rect drawableBounds = new Rect(0, 0, getWidth(), getHeight());
    private float[] drawablePoints = {0.0f, 0.0f, getWidth(), 0.0f, getWidth(), getHeight(), 0.0f, getHeight()};
    private float[] mappedDrawablePoints = new float[8];
    private final RectF mappedBounds = new RectF();
    private final PointF mappedCenterPoint = new PointF();

    public PuzzlePiece(Drawable drawable, Area area, Matrix matrix) {
        this.drawable = drawable;
        this.area = area;
        this.matrix = matrix;
        this.centerPoint = new PointF(area.centerX(), area.centerY());
        ValueAnimator ofFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
        this.animator = ofFloat;
        ofFloat.setInterpolator(new DecelerateInterpolator());
        this.tempMatrix = new Matrix();
    }

    public void draw(Canvas canvas) {
        draw(canvas, 255, true);
    }

    public void draw(Canvas canvas, int i) {
        draw(canvas, i, false);
    }

    public void draw(Canvas canvas, int i, boolean z) {
        canvas.save();
        if (z) {
            canvas.clipPath(this.area.getAreaPath());
        }
        canvas.concat(this.matrix);
        this.drawable.setBounds(this.drawableBounds);
        this.drawable.setAlpha(i);
        this.drawable.draw(canvas);
        canvas.restore();
    }

    public Area getArea() {
        return this.area;
    }

    public Bitmap getBitmapInArea() {
        Bitmap bitmap = ((BitmapDrawable) this.drawable).getBitmap();
        RectF rectF = new RectF();
        Matrix matrix = new Matrix();
        this.matrix.invert(matrix);
        matrix.mapRect(rectF, new RectF(this.area.left(), this.area.top(), this.area.right(), this.area.bottom()));
        Bitmap createBitmap = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        canvas.drawColor(0);
        int i = (int) rectF.left;
        int i2 = (int) rectF.top;
        int i3 = (int) rectF.right;
        int i4 = (int) rectF.bottom;
        rectF.width();
        rectF.height();
        if (i <= 0 && i2 <= 0 && i3 >= bitmap.getWidth() && i4 >= bitmap.getHeight()) {
            return bitmap;
        }
        if (i > 0 && i2 > 0 && i3 < bitmap.getWidth() && i4 < bitmap.getHeight()) {
            canvas.drawBitmap(bitmap, new Rect(i, i2, i3, i4), new Rect(i, i2, i3, i4), (Paint) null);
        } else {
            if (i < 0) {
                Math.abs(i);
                i = 0;
            }
            if (i2 < 0) {
                Math.abs(i2);
                i2 = 0;
            }
            if (i3 < 0) {
                i3 = 0;
            }
            int i5 = i4 >= 0 ? i4 : 0;
            if (i3 > bitmap.getWidth()) {
                i3 = bitmap.getWidth();
            }
            if (i5 > bitmap.getHeight()) {
                i5 = bitmap.getHeight();
            }
            canvas.drawBitmap(bitmap, new Rect(i, i2, i3, i5), new Rect(i, i2, i3, i5), (Paint) null);
        }
        return createBitmap;
    }

    public RectF getAreaDrawableBounds() {
        RectF rectF = new RectF();
        Matrix matrix = new Matrix();
        this.matrix.invert(matrix);
        matrix.mapRect(rectF, new RectF(this.area.left(), this.area.top(), this.area.right(), this.area.bottom()));
        return rectF;
    }

    public void setDrawable(Drawable drawable) {
        this.drawable = drawable;
        this.drawableBounds = new Rect(0, 0, getWidth(), getHeight());
        this.drawablePoints = new float[]{0.0f, 0.0f, getWidth(), 0.0f, getWidth(), getHeight(), 0.0f, getHeight()};
    }

    public Matrix getMatrix() {
        return this.matrix;
    }

    public Drawable getDrawable() {
        return this.drawable;
    }

    public int getZoomNumber() {
        return this.zoomNumber;
    }

    public void setZoomNumber(int i) {
        this.zoomNumber = i;
    }

    public int getWidth() {
        return this.drawable.getIntrinsicWidth();
    }

    public int getHeight() {
        return this.drawable.getIntrinsicHeight();
    }

    public boolean contains(float f, float f2) {
        return this.area.contains(f, f2);
    }

    public boolean contains(Line line) {
        return this.area.contains(line);
    }

    public Rect getDrawableBounds() {
        return this.drawableBounds;
    }

    public RectF getCurrentDrawableBounds() {
        this.matrix.mapRect(this.mappedBounds, new RectF(this.drawableBounds));
        return this.mappedBounds;
    }

    public PointF getCurrentDrawableCenterPoint() {
        getCurrentDrawableBounds();
        this.mappedCenterPoint.x = this.mappedBounds.centerX();
        this.mappedCenterPoint.y = this.mappedBounds.centerY();
        return this.mappedCenterPoint;
    }

    public PointF getAreaCenterPoint() {
        this.centerPoint.x = this.area.centerX();
        this.centerPoint.y = this.area.centerY();
        return this.centerPoint;
    }

    public float getMatrixScale() {
        return MatrixUtils.getMatrixScale(this.matrix);
    }

    public float getMatrixAngle() {
        return MatrixUtils.getMatrixAngle(this.matrix);
    }

    public float[] getCurrentDrawablePoints() {
        this.matrix.mapPoints(this.mappedDrawablePoints, this.drawablePoints);
        return this.mappedDrawablePoints;
    }

    public void setPreviousMoveX(float f) {
        this.previousMoveX = f;
    }

    public void setPreviousMoveY(float f) {
        this.previousMoveY = f;
    }

    public float getPreviousMoveX() {
        return this.previousMoveX;
    }

    public float getPreviousMoveY() {
        return this.previousMoveY;
    }

    public boolean isFilledArea() {
        RectF currentDrawableBounds = getCurrentDrawableBounds();
        return currentDrawableBounds.left <= this.area.left() && currentDrawableBounds.top <= this.area.top() && currentDrawableBounds.right >= this.area.right() && currentDrawableBounds.bottom >= this.area.bottom();
    }

    public boolean canFilledArea() {
        return MatrixUtils.getMatrixScale(this.matrix) >= MatrixUtils.getMinMatrixScale(this);
    }

    public void record() {
        this.previousMatrix.set(this.matrix);
    }

    public void translate(float f, float f2) {
        this.matrix.set(this.previousMatrix);
        postTranslate(f, f2);
    }

    public void zoom(float f, float f2, PointF pointF) {
        Log.i("jia", pointF + "===s");
        this.matrix.set(this.previousMatrix);
        postScale(f, f2, pointF);
    }

    public void zoomAndTranslate(float f, float f2, PointF pointF, float f3, float f4) {
        this.matrix.set(this.previousMatrix);
        postTranslate(f3, f4);
        postScale(f, f2, pointF);
    }

    public void set(Matrix matrix) {
        this.matrix.set(matrix);
        moveToFillArea(null);
    }

    public void postTranslate(float f, float f2) {
        this.matrix.postTranslate(f, f2);
    }

    public void postScale(float f, float f2, PointF pointF) {
        this.matrix.postScale(f, f2, pointF.x, pointF.y);
    }

    public void postFlipVertically() {
        this.matrix.postScale(1.0f, -1.0f, this.area.centerX(), this.area.centerY());
    }

    public void postFlipHorizontally() {
        this.matrix.postScale(-1.0f, 1.0f, this.area.centerX(), this.area.centerY());
    }

    public void postRotate(float f) {
        this.matrix.postRotate(f, this.area.centerX(), this.area.centerY());
        if (MatrixUtils.judgeIsImageContainsBorder(this, getMatrixAngle())) {
            return;
        }
        float[] calculateImageIndents = MatrixUtils.calculateImageIndents(this);
        postTranslate(-(calculateImageIndents[0] + calculateImageIndents[2]), -(calculateImageIndents[1] + calculateImageIndents[3]));
    }

    public void postRotate(float f, PointF pointF) {
        this.matrix.postRotate(f, pointF.x, pointF.y);
    }

    public void animateTranslate(final View view, float f, float f2) {
        this.animator.end();
        this.animator.removeAllUpdateListeners();
        this.animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.xiaopo.flying.puzzle.PuzzlePiece.1
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                PuzzlePiece.this.translate(0.0f, 0.0f);
                view.invalidate();
            }
        });
        this.animator.setDuration(this.duration);
        this.animator.start();
    }

    public void moveToFillArea(View view) {
        if (isFilledArea()) {
            return;
        }
        record();
        RectF currentDrawableBounds = getCurrentDrawableBounds();
        float left = currentDrawableBounds.left > this.area.left() ? this.area.left() - currentDrawableBounds.left : 0.0f;
        float pVar = currentDrawableBounds.top > this.area.top() ? this.area.top() - currentDrawableBounds.top : 0.0f;
        if (currentDrawableBounds.right < this.area.right()) {
            left = this.area.right() - currentDrawableBounds.right;
        }
        if (currentDrawableBounds.bottom < this.area.bottom()) {
            pVar = this.area.bottom() - currentDrawableBounds.bottom;
        }
        if (view == null) {
            return;
        }
        animateTranslate(view, left, pVar);
    }

    public void fillArea(final View view, boolean z) {
        if (isFilledArea()) {
            return;
        }
        if (z) {
            set(MatrixUtils.generateMatrix(this, 0.0f));
            return;
        }
        record();
        final float matrixScale = getMatrixScale();
        final float minMatrixScale = MatrixUtils.getMinMatrixScale(this);
        final PointF pointF = new PointF();
        pointF.set(getCurrentDrawableCenterPoint());
        this.tempMatrix.set(this.matrix);
        float f = minMatrixScale / matrixScale;
        this.tempMatrix.postScale(f, f, pointF.x, pointF.y);
        RectF rectF = new RectF(this.drawableBounds);
        this.tempMatrix.mapRect(rectF);
        float left = rectF.left > this.area.left() ? this.area.left() - rectF.left : 0.0f;
        float pVar = rectF.top > this.area.top() ? this.area.top() - rectF.top : 0.0f;
        if (rectF.right < this.area.right()) {
            left = this.area.right() - rectF.right;
        }
        final float f2 = left;
        if (rectF.bottom < this.area.bottom()) {
            pVar = this.area.bottom() - rectF.bottom;
        }
        final float f3 = pVar;
        this.animator.end();
        this.animator.removeAllUpdateListeners();
        this.animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.xiaopo.flying.puzzle.PuzzlePiece.2
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                float floatValue = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                float f4 = matrixScale;
                float f5 = (((minMatrixScale - f4) * floatValue) + f4) / f4;
                float f6 = f2 * floatValue;
                float f7 = f3 * floatValue;
                PuzzlePiece.this.zoom(f5, f5, pointF);
                PuzzlePiece.this.postTranslate(f6, f7);
                view.invalidate();
            }
        });
        this.animator.setDuration(this.duration);
        this.animator.start();
    }

    public void setArea(Area area) {
        this.area = area;
    }

    public boolean isAnimateRunning() {
        return this.animator.isRunning();
    }

    public void setAnimateDuration(int i) {
        this.duration = i;
    }
}
