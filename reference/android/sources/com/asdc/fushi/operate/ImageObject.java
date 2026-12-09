package com.asdc.fushi.operate;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.PointF;
import androidx.core.internal.view.SupportMenu;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class ImageObject {
    private float R;
    private Canvas canvas;
    private float centerRotation;
    protected Bitmap createNewBm;
    protected Bitmap deleteBm;
    int first;
    protected boolean flipHorizontal;
    protected boolean flipVertical;
    protected String imagetext;
    protected boolean isTextObject;
    protected boolean mDrawIcon;
    Paint mLinePaint;
    protected Point mPoint;
    protected float mRotation;
    protected float mScale;
    protected boolean mSelected;
    Paint paint;
    protected final int resizeBoxSize;
    protected Bitmap rotateBm;
    protected Bitmap srcBm;
    protected int textAlign;

    public ImageObject() {
        this.mPoint = new Point();
        this.mScale = 1.0f;
        this.resizeBoxSize = 80;
        this.paint = new Paint();
        this.mLinePaint = new Paint();
        this.canvas = null;
        this.textAlign = 0;
        this.first = 0;
    }

    public ImageObject(String str) {
        this.mPoint = new Point();
        this.mScale = 1.0f;
        this.resizeBoxSize = 80;
        this.paint = new Paint();
        this.mLinePaint = new Paint();
        this.canvas = null;
        this.textAlign = 0;
        this.first = 0;
    }

    public ImageObject(Bitmap bitmap, Bitmap bitmap2, Bitmap bitmap3, Bitmap bitmap4) {
        this.mPoint = new Point();
        this.mScale = 1.0f;
        this.resizeBoxSize = 80;
        this.paint = new Paint();
        this.mLinePaint = new Paint();
        this.canvas = null;
        this.textAlign = 0;
        this.first = 0;
        this.srcBm = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(this.srcBm);
        this.canvas = canvas;
        canvas.drawBitmap(bitmap, 0.0f, 0.0f, this.paint);
        this.rotateBm = bitmap2;
        this.deleteBm = bitmap3;
        this.createNewBm = bitmap4;
        this.paint.setColor(-1);
        this.paint.setAntiAlias(true);
        this.paint.setStrokeWidth(2.0f);
    }

    public ImageObject(Bitmap bitmap, int i, int i2, Bitmap bitmap2, Bitmap bitmap3, Bitmap bitmap4) {
        this.mPoint = new Point();
        this.mScale = 1.0f;
        this.resizeBoxSize = 80;
        this.paint = new Paint();
        this.mLinePaint = new Paint();
        this.canvas = null;
        this.textAlign = 0;
        this.first = 0;
        this.srcBm = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(this.srcBm);
        this.canvas = canvas;
        canvas.drawBitmap(bitmap, 0.0f, 0.0f, this.paint);
        this.mPoint.x = i;
        this.mPoint.y = i2;
        this.rotateBm = bitmap2;
        this.deleteBm = bitmap3;
        this.createNewBm = bitmap4;
        this.paint.setColor(-1);
        this.paint.setAntiAlias(true);
        this.paint.setStrokeWidth(2.0f);
    }

    public void setPoint(Point point) {
        setCenter();
    }

    public int getWidth() {
        Bitmap bitmap = this.srcBm;
        if (bitmap != null) {
            return bitmap.getWidth();
        }
        return 0;
    }

    public int getHeight() {
        Bitmap bitmap = this.srcBm;
        if (bitmap != null) {
            return bitmap.getHeight();
        }
        return 0;
    }

    public void moveBy(int i, int i2) {
        this.mPoint.x += i;
        this.mPoint.y += i2;
        setCenter();
    }

    public void draw(Canvas canvas) {
        int save = canvas.save();
        try {
            canvas.translate(this.mPoint.x, this.mPoint.y);
            float f = this.mScale;
            canvas.scale(f, f);
            int save2 = canvas.save();
            canvas.rotate(this.mRotation);
            int i = -1;
            float f2 = this.flipHorizontal ? -1 : 1;
            if (!this.flipVertical) {
                i = 1;
            }
            canvas.scale(f2, i);
            canvas.drawBitmap(this.srcBm, (-getWidth()) / 2, (-getHeight()) / 2, this.paint);
            canvas.restoreToCount(save2);
        } catch (Exception e) {
            e.printStackTrace();
        }
        canvas.restoreToCount(save);
    }

    public void draw2(Canvas canvas, float f, float f2, float f3) {
        int save = canvas.save();
        try {
            canvas.translate(this.mPoint.x * f, this.mPoint.y * f);
            float f4 = this.mScale;
            canvas.scale(f4 * f, f4 * f);
            int save2 = canvas.save();
            canvas.rotate(this.mRotation);
            int i = -1;
            float f5 = this.flipHorizontal ? -1 : 1;
            if (!this.flipVertical) {
                i = 1;
            }
            canvas.scale(f5, i);
            canvas.drawBitmap(this.srcBm, ((-getWidth()) / 2) - f2, ((-getHeight()) / 2) - f3, this.paint);
            canvas.restoreToCount(save2);
        } catch (Exception e) {
            e.printStackTrace();
        }
        canvas.restoreToCount(save);
    }

    public boolean contains(float f, float f2) {
        ArrayList arrayList = new ArrayList();
        arrayList.add(getPointLeftTop());
        arrayList.add(getPointRightTop());
        arrayList.add(getPointRightBottom());
        arrayList.add(getPointLeftBottom());
        return new Lasso(arrayList).contains(f, f2);
    }

    protected PointF getPointLeftTop() {
        return getPointByRotation(this.centerRotation - 180.0f);
    }

    protected PointF getPointLeftTopInCanvas() {
        return getPointByRotationInCanvas(this.centerRotation - 180.0f);
    }

    protected PointF getPointRightTop() {
        return getPointByRotation(-this.centerRotation);
    }

    protected PointF getPointRightTopInCanvas() {
        return getPointByRotationInCanvas(-this.centerRotation);
    }

    protected PointF getPointRightBottom() {
        return getPointByRotation(this.centerRotation);
    }

    protected PointF getPointRightBottomInCanvas() {
        return getPointByRotationInCanvas(this.centerRotation);
    }

    protected PointF getPointLeftBottom() {
        return getPointByRotation((-this.centerRotation) + 180.0f);
    }

    protected PointF getPointLeftBottomInCanvas() {
        return getPointByRotationInCanvas((-this.centerRotation) + 180.0f);
    }

    protected PointF getResizeAndRotatePoint() {
        PointF pointF = new PointF();
        double height = getHeight();
        double width = getWidth();
        double sqrt = (((float) Math.sqrt((width * width) + (height * height))) / 2.0f) * this.mScale;
        double degrees = ((this.mRotation + ((float) Math.toDegrees(Math.atan(height / width)))) * 3.141592653589793d) / 180.0d;
        pointF.x = (float) (Math.cos(degrees) * sqrt);
        pointF.y = (float) (sqrt * Math.sin(degrees));
        return pointF;
    }

    /* JADX WARN: Removed duplicated region for block: B:7:0x0079 A[RETURN] */
    /* JADX WARN: Removed duplicated region for block: B:9:0x007a A[RETURN] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public boolean pointOnCorner(float f, float f2, int i) {
        float f3;
        float f4;
        float f5;
        int height;
        float f6;
        if (1 == i) {
            PointF pointLeftTop = getPointLeftTop();
            f3 = f - (pointLeftTop.x - (this.deleteBm.getWidth() / 2));
            f6 = pointLeftTop.y - (this.deleteBm.getHeight() / 2);
        } else {
            if (3 == i) {
                PointF pointRightBottom = getPointRightBottom();
                f3 = f - (pointRightBottom.x + (this.rotateBm.getWidth() / 2));
                f5 = pointRightBottom.y;
                height = this.rotateBm.getHeight() / 2;
            } else {
                if (4 != i) {
                    f3 = 0.0f;
                    f4 = 0.0f;
                    return Math.abs((float) Math.sqrt((double) ((f3 * f3) + (f4 * f4)))) > 80.0f;
                }
                PointF pointLeftBottom = getPointLeftBottom();
                f3 = f - (pointLeftBottom.x - (this.createNewBm.getWidth() / 2));
                f5 = pointLeftBottom.y;
                height = this.createNewBm.getHeight() / 2;
            }
            f6 = f5 + height;
        }
        f4 = f2 - f6;
        if (Math.abs((float) Math.sqrt((double) ((f3 * f3) + (f4 * f4)))) > 80.0f) {
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setCenter() {
        double width = (getWidth() * this.mScale) / 2.0f;
        double height = (getHeight() * this.mScale) / 2.0f;
        this.R = (float) Math.sqrt((width * width) + (height * height));
        this.centerRotation = (float) Math.toDegrees(Math.atan(height / width));
    }

    private PointF getPointByRotation(float f) {
        PointF pointF = new PointF();
        double d = ((this.mRotation + f) * 3.141592653589793d) / 180.0d;
        pointF.x = getPoint().x + ((float) (this.R * Math.cos(d)));
        pointF.y = getPoint().y + ((float) (this.R * Math.sin(d)));
        return pointF;
    }

    public PointF getPointByRotationInCanvas(float f) {
        PointF pointF = new PointF();
        double d = ((this.mRotation + f) * 3.141592653589793d) / 180.0d;
        pointF.x = (float) (this.R * Math.cos(d));
        pointF.y = (float) (this.R * Math.sin(d));
        return pointF;
    }

    public void setScale(float f) {
        if (getWidth() * f < 40.0f || getHeight() * f < 40.0f) {
            return;
        }
        this.mScale = f;
        setCenter();
    }

    public void drawIcon(Canvas canvas) {
        this.mDrawIcon = true;
        PointF pointLeftTop = getPointLeftTop();
        PointF pointRightBottom = getPointRightBottom();
        PointF pointLeftBottom = getPointLeftBottom();
        PointF pointRightTop = getPointRightTop();
        this.mLinePaint.setColor(SupportMenu.CATEGORY_MASK);
        this.mLinePaint.setStrokeWidth(5.0f);
        canvas.drawLine(pointLeftTop.x, pointLeftTop.y, pointRightTop.x, pointRightTop.y, this.mLinePaint);
        canvas.drawLine(pointLeftTop.x, pointLeftTop.y, pointLeftBottom.x, pointLeftBottom.y, this.mLinePaint);
        canvas.drawLine(pointLeftBottom.x, pointLeftBottom.y, pointRightBottom.x, pointRightBottom.y, this.mLinePaint);
        canvas.drawLine(pointRightTop.x, pointRightTop.y, pointRightBottom.x, pointRightBottom.y, this.mLinePaint);
        canvas.drawBitmap(this.deleteBm, pointLeftTop.x - (this.deleteBm.getWidth() / 2), pointLeftTop.y - (this.deleteBm.getHeight() / 2), this.paint);
        canvas.drawBitmap(this.rotateBm, pointRightBottom.x - (this.rotateBm.getWidth() / 2), pointRightBottom.y - (this.rotateBm.getHeight() / 2), this.paint);
        canvas.drawBitmap(this.createNewBm, pointLeftBottom.x - (this.createNewBm.getWidth() / 2), pointLeftBottom.y - (this.createNewBm.getHeight() / 2), this.paint);
    }

    public boolean isSelected() {
        return this.mSelected;
    }

    public void setSelected(boolean z) {
        this.mSelected = z;
        if (z) {
            return;
        }
        this.mDrawIcon = false;
    }

    public boolean isFlipVertical() {
        return this.flipVertical;
    }

    public void setFlipVertical(boolean z) {
        this.flipVertical = z;
    }

    public boolean isFlipHorizontal() {
        return this.flipHorizontal;
    }

    public void setFlipHorizontal(boolean z) {
        this.flipHorizontal = z;
    }

    public Bitmap getSrcBm() {
        return this.srcBm;
    }

    public void setSrcBm(Bitmap bitmap) {
        this.srcBm = bitmap;
    }

    public Bitmap getRotateBm() {
        return this.rotateBm;
    }

    public void setRotateBm(Bitmap bitmap) {
        this.rotateBm = bitmap;
    }

    public Bitmap getDeleteBm() {
        return this.deleteBm;
    }

    public void setDeleteBm(Bitmap bitmap) {
        this.deleteBm = bitmap;
    }

    public Bitmap getCreateNewBm() {
        return this.createNewBm;
    }

    public void setCreateNewBm(Bitmap bitmap) {
        this.createNewBm = bitmap;
    }

    public Point getPosition() {
        return this.mPoint;
    }

    public void setPosition(Point point) {
        this.mPoint = point;
    }

    public Point getPoint() {
        return this.mPoint;
    }

    public float getRotation() {
        return this.mRotation;
    }

    public void setRotation(float f) {
        this.mRotation = f;
    }

    public float getScale() {
        return this.mScale;
    }

    public void setTextObject(boolean z) {
        this.isTextObject = z;
    }

    public boolean isTextObject() {
        return this.isTextObject;
    }

    public String getImagetext() {
        return this.imagetext;
    }

    public void setImagetext(String str) {
        this.imagetext = str;
    }

    public int getTextAlign() {
        return this.textAlign;
    }

    public void setTextAlign(int i) {
        this.textAlign = i;
    }
}
