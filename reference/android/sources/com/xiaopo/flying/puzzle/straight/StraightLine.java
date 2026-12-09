package com.xiaopo.flying.puzzle.straight;

import android.graphics.PointF;
import android.graphics.RectF;
import android.util.Log;
import com.xiaopo.flying.puzzle.Line;

/* loaded from: classes.dex */
public class StraightLine implements Line {
    public StraightLine attachLineEnd;
    public StraightLine attachLineStart;
    public Line.Direction direction;
    public PointF end;
    public Line lowerLine;
    public PointF start;
    public Line upperLine;
    public PointF previousStart = new PointF();
    public PointF previousEnd = new PointF();
    private RectF bounds = new RectF();

    public StraightLine(PointF pointF, PointF pointF2) {
        this.direction = Line.Direction.HORIZONTAL;
        this.start = pointF;
        this.end = pointF2;
        if (pointF.x == pointF2.x) {
            this.direction = Line.Direction.VERTICAL;
        } else if (pointF.y == pointF2.y) {
            this.direction = Line.Direction.HORIZONTAL;
        } else {
            Log.d("StraightLine", "StraightLine: current only support two direction");
        }
    }

    @Override // com.xiaopo.flying.puzzle.Line
    public float length() {
        return (float) Math.sqrt(Math.pow(this.end.x - this.start.x, 2.0d) + Math.pow(this.end.y - this.start.y, 2.0d));
    }

    @Override // com.xiaopo.flying.puzzle.Line
    public PointF startPoint() {
        return this.start;
    }

    @Override // com.xiaopo.flying.puzzle.Line
    public PointF endPoint() {
        return this.end;
    }

    @Override // com.xiaopo.flying.puzzle.Line
    public Line lowerLine() {
        return this.lowerLine;
    }

    @Override // com.xiaopo.flying.puzzle.Line
    public Line upperLine() {
        return this.upperLine;
    }

    @Override // com.xiaopo.flying.puzzle.Line
    public Line attachStartLine() {
        return this.attachLineStart;
    }

    @Override // com.xiaopo.flying.puzzle.Line
    public Line attachEndLine() {
        return this.attachLineEnd;
    }

    @Override // com.xiaopo.flying.puzzle.Line
    public void setLowerLine(Line line) {
        this.lowerLine = line;
    }

    @Override // com.xiaopo.flying.puzzle.Line
    public void setUpperLine(Line line) {
        this.upperLine = line;
    }

    public void setAttachLineStart(StraightLine straightLine) {
        this.attachLineStart = straightLine;
    }

    public void setAttachLineEnd(StraightLine straightLine) {
        this.attachLineEnd = straightLine;
    }

    @Override // com.xiaopo.flying.puzzle.Line
    public Line.Direction direction() {
        return this.direction;
    }

    @Override // com.xiaopo.flying.puzzle.Line
    public float slope() {
        return this.direction == Line.Direction.HORIZONTAL ? 0.0f : Float.MAX_VALUE;
    }

    @Override // com.xiaopo.flying.puzzle.Line
    public boolean contains(float f, float f2, float f3) {
        if (this.direction == Line.Direction.HORIZONTAL) {
            this.bounds.left = this.start.x;
            this.bounds.right = this.end.x;
            float f4 = f3 / 2.0f;
            this.bounds.top = this.start.y - f4;
            this.bounds.bottom = this.start.y + f4;
        } else if (this.direction == Line.Direction.VERTICAL) {
            this.bounds.top = this.start.y;
            this.bounds.bottom = this.end.y;
            float f5 = f3 / 2.0f;
            this.bounds.left = this.start.x - f5;
            this.bounds.right = this.start.x + f5;
        }
        return this.bounds.contains(f, f2);
    }

    @Override // com.xiaopo.flying.puzzle.Line
    public void prepareMove() {
        this.previousStart.set(this.start);
        this.previousEnd.set(this.end);
    }

    @Override // com.xiaopo.flying.puzzle.Line
    public boolean move(float f, float f2) {
        if (this.direction == Line.Direction.HORIZONTAL) {
            if (this.previousStart.y + f < this.lowerLine.maxY() + f2 || this.previousStart.y + f > this.upperLine.minY() - f2 || this.previousEnd.y + f < this.lowerLine.maxY() + f2 || this.previousEnd.y + f > this.upperLine.minY() - f2) {
                return false;
            }
            this.start.y = this.previousStart.y + f;
            this.end.y = this.previousEnd.y + f;
            return true;
        }
        if (this.previousStart.x + f < this.lowerLine.maxX() + f2 || this.previousStart.x + f > this.upperLine.minX() - f2 || this.previousEnd.x + f < this.lowerLine.maxX() + f2 || this.previousEnd.x + f > this.upperLine.minX() - f2) {
            return false;
        }
        this.start.x = this.previousStart.x + f;
        this.end.x = this.previousEnd.x + f;
        return true;
    }

    @Override // com.xiaopo.flying.puzzle.Line
    public void update(float f, float f2) {
        if (this.direction == Line.Direction.HORIZONTAL) {
            StraightLine straightLine = this.attachLineStart;
            if (straightLine != null) {
                this.start.x = straightLine.getPosition();
            }
            StraightLine straightLine2 = this.attachLineEnd;
            if (straightLine2 != null) {
                this.end.x = straightLine2.getPosition();
                return;
            }
            return;
        }
        if (this.direction == Line.Direction.VERTICAL) {
            StraightLine straightLine3 = this.attachLineStart;
            if (straightLine3 != null) {
                this.start.y = straightLine3.getPosition();
            }
            StraightLine straightLine4 = this.attachLineEnd;
            if (straightLine4 != null) {
                this.end.y = straightLine4.getPosition();
            }
        }
    }

    public float getPosition() {
        if (this.direction == Line.Direction.HORIZONTAL) {
            return this.start.y;
        }
        return this.start.x;
    }

    @Override // com.xiaopo.flying.puzzle.Line
    public float minX() {
        return Math.min(this.start.x, this.end.x);
    }

    @Override // com.xiaopo.flying.puzzle.Line
    public float maxX() {
        return Math.max(this.start.x, this.end.x);
    }

    @Override // com.xiaopo.flying.puzzle.Line
    public float minY() {
        return Math.min(this.start.y, this.end.y);
    }

    @Override // com.xiaopo.flying.puzzle.Line
    public float maxY() {
        return Math.max(this.start.y, this.end.y);
    }

    @Override // com.xiaopo.flying.puzzle.Line
    public void offset(float f, float f2) {
        this.start.offset(f, f2);
        this.end.offset(f, f2);
    }

    public String toString() {
        return "start --> " + this.start.toString() + ",end --> " + this.end.toString();
    }
}
