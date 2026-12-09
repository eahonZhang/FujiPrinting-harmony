package com.xiaopo.flying.puzzle.slant;

import android.graphics.PointF;
import com.xiaopo.flying.puzzle.Line;

/* loaded from: classes.dex */
public class SlantLine implements Line {
    public SlantLine attachLineEnd;
    public SlantLine attachLineStart;
    public final Line.Direction direction;
    public PointF end;
    public Line lowerLine;
    public PointF start;
    public Line upperLine;
    public PointF previousStart = new PointF();
    public PointF previousEnd = new PointF();

    public SlantLine(Line.Direction direction) {
        this.direction = direction;
    }

    public SlantLine(PointF pointF, PointF pointF2, Line.Direction direction) {
        this.start = pointF;
        this.end = pointF2;
        this.direction = direction;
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

    @Override // com.xiaopo.flying.puzzle.Line
    public Line.Direction direction() {
        return this.direction;
    }

    @Override // com.xiaopo.flying.puzzle.Line
    public float slope() {
        return SlantUtils.calculateSlope(this);
    }

    @Override // com.xiaopo.flying.puzzle.Line
    public boolean contains(float f, float f2, float f3) {
        return SlantUtils.contains(this, f, f2, f3);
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
    public void prepareMove() {
        this.previousStart.set(this.start);
        this.previousEnd.set(this.end);
    }

    @Override // com.xiaopo.flying.puzzle.Line
    public void update(float f, float f2) {
        SlantUtils.intersectionOfLines(this.start, this, this.attachLineStart);
        PointF pointF = this.start;
        pointF.x = Math.max(pointF.x, 0.0f);
        PointF pointF2 = this.start;
        pointF2.x = Math.min(pointF2.x, f);
        PointF pointF3 = this.start;
        pointF3.y = Math.max(pointF3.y, 0.0f);
        PointF pointF4 = this.start;
        pointF4.y = Math.min(pointF4.y, f2);
        SlantUtils.intersectionOfLines(this.end, this, this.attachLineEnd);
        PointF pointF5 = this.end;
        pointF5.x = Math.max(pointF5.x, 0.0f);
        PointF pointF6 = this.end;
        pointF6.x = Math.min(pointF6.x, f);
        PointF pointF7 = this.end;
        pointF7.y = Math.max(pointF7.y, 0.0f);
        PointF pointF8 = this.end;
        pointF8.y = Math.min(pointF8.y, f2);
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
