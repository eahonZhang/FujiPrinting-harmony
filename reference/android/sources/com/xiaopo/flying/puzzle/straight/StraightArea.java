package com.xiaopo.flying.puzzle.straight;

import android.graphics.Path;
import android.graphics.PointF;
import android.graphics.RectF;
import com.xiaopo.flying.puzzle.Area;
import com.xiaopo.flying.puzzle.Line;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/* loaded from: classes.dex */
public class StraightArea implements Area {
    private Path areaPath;
    private RectF areaRect;
    private PointF[] handleBarPoints;
    StraightLine lineBottom;
    StraightLine lineLeft;
    StraightLine lineRight;
    StraightLine lineTop;
    private float paddingBottom;
    private float paddingLeft;
    private float paddingRight;
    private float paddingTop;

    @Override // com.xiaopo.flying.puzzle.Area
    public boolean contains(PointF pointF) {
        return false;
    }

    public StraightArea(RectF rectF) {
        this.areaPath = new Path();
        this.areaRect = new RectF();
        this.handleBarPoints = new PointF[2];
        setBaseRect(rectF);
        this.handleBarPoints[0] = new PointF();
        this.handleBarPoints[1] = new PointF();
    }

    private void setBaseRect(RectF rectF) {
        PointF pointF = new PointF(rectF.left, rectF.top);
        PointF pointF2 = new PointF(rectF.right, rectF.top);
        PointF pointF3 = new PointF(rectF.left, rectF.bottom);
        PointF pointF4 = new PointF(rectF.right, rectF.bottom);
        this.lineLeft = new StraightLine(pointF, pointF3);
        this.lineTop = new StraightLine(pointF, pointF2);
        this.lineRight = new StraightLine(pointF2, pointF4);
        this.lineBottom = new StraightLine(pointF3, pointF4);
    }

    public StraightArea(StraightArea straightArea) {
        this.areaPath = new Path();
        this.areaRect = new RectF();
        PointF[] pointFArr = new PointF[2];
        this.handleBarPoints = pointFArr;
        this.lineLeft = straightArea.lineLeft;
        this.lineTop = straightArea.lineTop;
        this.lineRight = straightArea.lineRight;
        this.lineBottom = straightArea.lineBottom;
        pointFArr[0] = new PointF();
        this.handleBarPoints[1] = new PointF();
    }

    @Override // com.xiaopo.flying.puzzle.Area
    public float left() {
        return this.lineLeft.minX() + this.paddingLeft;
    }

    @Override // com.xiaopo.flying.puzzle.Area
    public float top() {
        return this.lineTop.minY() + this.paddingTop;
    }

    @Override // com.xiaopo.flying.puzzle.Area
    public float right() {
        return this.lineRight.maxX() - this.paddingRight;
    }

    @Override // com.xiaopo.flying.puzzle.Area
    public float bottom() {
        return this.lineBottom.maxY() - this.paddingBottom;
    }

    @Override // com.xiaopo.flying.puzzle.Area
    public float centerX() {
        return (left() + right()) / 2.0f;
    }

    @Override // com.xiaopo.flying.puzzle.Area
    public float centerY() {
        return (top() + bottom()) / 2.0f;
    }

    @Override // com.xiaopo.flying.puzzle.Area
    public float width() {
        return right() - left();
    }

    @Override // com.xiaopo.flying.puzzle.Area
    public float height() {
        return bottom() - top();
    }

    @Override // com.xiaopo.flying.puzzle.Area
    public PointF getCenterPoint() {
        return new PointF(centerX(), centerY());
    }

    @Override // com.xiaopo.flying.puzzle.Area
    public boolean contains(float f, float f2) {
        return getAreaRect().contains(f, f2);
    }

    @Override // com.xiaopo.flying.puzzle.Area
    public boolean contains(Line line) {
        return this.lineLeft == line || this.lineTop == line || this.lineRight == line || this.lineBottom == line;
    }

    @Override // com.xiaopo.flying.puzzle.Area
    public Path getAreaPath() {
        this.areaPath.reset();
        this.areaPath.addRect(getAreaRect(), Path.Direction.CCW);
        return this.areaPath;
    }

    @Override // com.xiaopo.flying.puzzle.Area
    public RectF getAreaRect() {
        this.areaRect.set(left(), top(), right(), bottom());
        return this.areaRect;
    }

    @Override // com.xiaopo.flying.puzzle.Area
    public List<Line> getLines() {
        return Arrays.asList(this.lineLeft, this.lineTop, this.lineRight, this.lineBottom);
    }

    @Override // com.xiaopo.flying.puzzle.Area
    public PointF[] getHandleBarPoints(Line line) {
        if (line == this.lineLeft) {
            this.handleBarPoints[0].x = left();
            this.handleBarPoints[0].y = top() + (height() / 4.0f);
            this.handleBarPoints[1].x = left();
            this.handleBarPoints[1].y = top() + ((height() / 4.0f) * 3.0f);
        } else if (line == this.lineTop) {
            this.handleBarPoints[0].x = left() + (width() / 4.0f);
            this.handleBarPoints[0].y = top();
            this.handleBarPoints[1].x = left() + ((width() / 4.0f) * 3.0f);
            this.handleBarPoints[1].y = top();
        } else if (line == this.lineRight) {
            this.handleBarPoints[0].x = right();
            this.handleBarPoints[0].y = top() + (height() / 4.0f);
            this.handleBarPoints[1].x = right();
            this.handleBarPoints[1].y = top() + ((height() / 4.0f) * 3.0f);
        } else if (line == this.lineBottom) {
            this.handleBarPoints[0].x = left() + (width() / 4.0f);
            this.handleBarPoints[0].y = bottom();
            this.handleBarPoints[1].x = left() + ((width() / 4.0f) * 3.0f);
            this.handleBarPoints[1].y = bottom();
        }
        return this.handleBarPoints;
    }

    @Override // com.xiaopo.flying.puzzle.Area
    public float getPaddingLeft() {
        return this.paddingLeft;
    }

    @Override // com.xiaopo.flying.puzzle.Area
    public float getPaddingTop() {
        return this.paddingTop;
    }

    @Override // com.xiaopo.flying.puzzle.Area
    public float getPaddingRight() {
        return this.paddingRight;
    }

    @Override // com.xiaopo.flying.puzzle.Area
    public float getPaddingBottom() {
        return this.paddingBottom;
    }

    @Override // com.xiaopo.flying.puzzle.Area
    public void setPadding(float f) {
        setPadding(f, f, f, f);
    }

    @Override // com.xiaopo.flying.puzzle.Area
    public void setPadding(float f, float f2, float f3, float f4) {
        this.paddingLeft = f;
        this.paddingTop = f2;
        this.paddingRight = f3;
        this.paddingBottom = f4;
    }

    /* loaded from: classes.dex */
    public static class AreaComparator implements Comparator<StraightArea> {
        @Override // java.util.Comparator
        public int compare(StraightArea straightArea, StraightArea straightArea2) {
            if (straightArea.top() < straightArea2.top()) {
                return -1;
            }
            return (straightArea.top() != straightArea2.top() || straightArea.left() >= straightArea2.left()) ? 1 : -1;
        }
    }
}
