package com.xiaopo.flying.puzzle.straight;

import android.graphics.PointF;
import android.graphics.RectF;
import android.util.Log;
import com.xiaopo.flying.puzzle.Area;
import com.xiaopo.flying.puzzle.Line;
import com.xiaopo.flying.puzzle.PuzzleLayout;
import com.xiaopo.flying.puzzle.straight.StraightArea;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes.dex */
public abstract class StraightPuzzleLayout implements PuzzleLayout {
    private static final String TAG = "StraightPuzzleLayout";
    private StraightArea outerArea;
    private List<StraightArea> areas = new ArrayList();
    private List<Line> lines = new ArrayList();
    private List<Line> outerLines = new ArrayList(4);
    private Comparator<StraightArea> areaComparator = new StraightArea.AreaComparator();

    @Override // com.xiaopo.flying.puzzle.PuzzleLayout
    public abstract void layout();

    public StraightPuzzleLayout() {
    }

    public StraightPuzzleLayout(RectF rectF) {
        setOuterBounds(rectF);
    }

    @Override // com.xiaopo.flying.puzzle.PuzzleLayout
    public void setOuterBounds(RectF rectF) {
        PointF pointF = new PointF(rectF.left, rectF.top);
        PointF pointF2 = new PointF(rectF.right, rectF.top);
        PointF pointF3 = new PointF(rectF.left, rectF.bottom);
        PointF pointF4 = new PointF(rectF.right, rectF.bottom);
        StraightLine straightLine = new StraightLine(pointF, pointF3);
        StraightLine straightLine2 = new StraightLine(pointF, pointF2);
        StraightLine straightLine3 = new StraightLine(pointF2, pointF4);
        StraightLine straightLine4 = new StraightLine(pointF3, pointF4);
        this.outerLines.clear();
        this.outerLines.add(straightLine);
        this.outerLines.add(straightLine2);
        this.outerLines.add(straightLine3);
        this.outerLines.add(straightLine4);
        StraightArea straightArea = new StraightArea(rectF);
        this.outerArea = straightArea;
        straightArea.centerY();
        this.outerArea.centerX();
        this.areas.clear();
        this.areas.add(this.outerArea);
    }

    @Override // com.xiaopo.flying.puzzle.PuzzleLayout
    public int getAreaCount() {
        return this.areas.size();
    }

    @Override // com.xiaopo.flying.puzzle.PuzzleLayout
    public List<Line> getOuterLines() {
        return this.outerLines;
    }

    @Override // com.xiaopo.flying.puzzle.PuzzleLayout
    public List<Line> getLines() {
        return this.lines;
    }

    @Override // com.xiaopo.flying.puzzle.PuzzleLayout
    public void update() {
        Iterator<Line> it = this.lines.iterator();
        while (it.hasNext()) {
            it.next().update(width(), height());
        }
    }

    @Override // com.xiaopo.flying.puzzle.PuzzleLayout
    public float width() {
        StraightArea straightArea = this.outerArea;
        if (straightArea == null) {
            return 0.0f;
        }
        return straightArea.width();
    }

    @Override // com.xiaopo.flying.puzzle.PuzzleLayout
    public float height() {
        StraightArea straightArea = this.outerArea;
        if (straightArea == null) {
            return 0.0f;
        }
        return straightArea.height();
    }

    @Override // com.xiaopo.flying.puzzle.PuzzleLayout
    public void reset() {
        this.lines.clear();
        this.areas.clear();
        this.areas.add(this.outerArea);
    }

    @Override // com.xiaopo.flying.puzzle.PuzzleLayout
    public Area getArea(int i) {
        return this.areas.get(i);
    }

    @Override // com.xiaopo.flying.puzzle.PuzzleLayout
    public StraightArea getOuterArea() {
        return this.outerArea;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public List<StraightArea> cutAreaInside(int i, float f, float f2, float f3, float f4) {
        StraightArea straightArea = this.areas.get(i);
        this.areas.remove(straightArea);
        ArrayList arrayList = new ArrayList();
        float width = straightArea.width();
        float height = straightArea.height();
        float f5 = f * width;
        float f6 = f3 * height;
        PointF pointF = new PointF(f5, f6);
        float f7 = width * f2;
        PointF pointF2 = new PointF(f7, f6);
        float f8 = height * f4;
        PointF pointF3 = new PointF(f7, f8);
        PointF pointF4 = new PointF(f5, f8);
        StraightLine straightLine = new StraightLine(pointF, pointF2);
        StraightLine straightLine2 = new StraightLine(pointF2, pointF3);
        StraightLine straightLine3 = new StraightLine(pointF3, pointF4);
        StraightLine straightLine4 = new StraightLine(pointF4, pointF);
        straightLine.setAttachLineStart(straightArea.lineLeft);
        straightLine.setAttachLineEnd(straightArea.lineRight);
        straightLine.setUpperLine(straightArea.lineTop);
        straightLine.setLowerLine(straightLine3);
        straightLine2.setAttachLineStart(straightArea.lineTop);
        straightLine2.setAttachLineEnd(straightArea.lineBottom);
        straightLine2.setUpperLine(straightArea.lineLeft);
        straightLine2.setLowerLine(straightArea.lineRight);
        straightLine3.setAttachLineStart(straightArea.lineLeft);
        straightLine3.setAttachLineEnd(straightArea.lineRight);
        straightLine3.setUpperLine(straightLine);
        straightLine3.setLowerLine(straightArea.lineBottom);
        straightLine4.setAttachLineStart(straightArea.lineTop);
        straightLine4.setAttachLineEnd(straightArea.lineBottom);
        straightLine4.setUpperLine(straightArea.lineLeft);
        straightLine4.setLowerLine(straightArea.lineLeft);
        this.lines.add(straightLine);
        this.lines.add(straightLine2);
        this.lines.add(straightLine3);
        this.lines.add(straightLine4);
        StraightArea straightArea2 = new StraightArea(straightArea);
        straightArea2.lineTop = straightLine;
        straightArea2.lineRight = straightLine2;
        straightArea2.lineBottom = straightLine3;
        straightArea2.lineLeft = straightLine4;
        arrayList.add(straightArea2);
        this.areas.addAll(arrayList);
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public List<StraightArea> addLine(int i, Line.Direction direction, float f) {
        return addLine(this.areas.get(i), direction, f);
    }

    private List<StraightArea> addLine(StraightArea straightArea, Line.Direction direction, float f) {
        this.areas.remove(straightArea);
        StraightLine createLine = StraightUtils.createLine(straightArea, direction, f);
        this.lines.add(createLine);
        List<StraightArea> cutArea = StraightUtils.cutArea(straightArea, createLine);
        this.areas.addAll(cutArea);
        updateLineLimit();
        sortAreas();
        return cutArea;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void cutBorderEqualPart(int i, int i2, Line.Direction direction) {
        StraightArea straightArea = this.areas.get(i);
        while (i2 > 1) {
            straightArea = addLine(straightArea, direction, (i2 - 1) / i2).get(0);
            i2--;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public List<StraightArea> addCross(int i, float f) {
        return addCross(i, f, f);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public List<StraightArea> addCross(int i, float f, float f2) {
        StraightArea straightArea = this.areas.get(i);
        this.areas.remove(straightArea);
        StraightLine createLine = StraightUtils.createLine(straightArea, Line.Direction.HORIZONTAL, f);
        StraightLine createLine2 = StraightUtils.createLine(straightArea, Line.Direction.VERTICAL, f2);
        this.lines.add(createLine);
        this.lines.add(createLine2);
        List<StraightArea> cutAreaCross = StraightUtils.cutAreaCross(straightArea, createLine, createLine2);
        this.areas.addAll(cutAreaCross);
        updateLineLimit();
        sortAreas();
        return cutAreaCross;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public List<StraightArea> cutBorderEqualPart(int i, int i2, int i3) {
        StraightArea straightArea = this.areas.get(i);
        this.areas.remove(straightArea);
        ArrayList arrayList = new ArrayList();
        if (i2 != 1) {
            if (i2 != 2) {
                if (i2 == 3) {
                    if (i3 == 1) {
                        StraightLine createLine = StraightUtils.createLine(straightArea, Line.Direction.HORIZONTAL, 0.25f);
                        StraightLine createLine2 = StraightUtils.createLine(straightArea, Line.Direction.HORIZONTAL, 0.5f);
                        StraightLine createLine3 = StraightUtils.createLine(straightArea, Line.Direction.HORIZONTAL, 0.75f);
                        StraightLine createLine4 = StraightUtils.createLine(straightArea, Line.Direction.VERTICAL, 0.5f);
                        this.lines.add(createLine);
                        this.lines.add(createLine2);
                        this.lines.add(createLine3);
                        this.lines.add(createLine4);
                        arrayList.addAll(StraightUtils.cutArea(straightArea, createLine, createLine2, createLine3, createLine4, Line.Direction.HORIZONTAL));
                    } else if (i3 == 2) {
                        StraightLine createLine5 = StraightUtils.createLine(straightArea, Line.Direction.HORIZONTAL, 0.25f);
                        StraightLine createLine6 = StraightUtils.createLine(straightArea, Line.Direction.HORIZONTAL, 0.5f);
                        StraightLine createLine7 = StraightUtils.createLine(straightArea, Line.Direction.HORIZONTAL, 0.75f);
                        StraightLine createLine8 = StraightUtils.createLine(straightArea, Line.Direction.VERTICAL, 0.33333334f);
                        StraightLine createLine9 = StraightUtils.createLine(straightArea, Line.Direction.VERTICAL, 0.6666667f);
                        this.lines.add(createLine5);
                        this.lines.add(createLine6);
                        this.lines.add(createLine7);
                        this.lines.add(createLine8);
                        this.lines.add(createLine9);
                        arrayList.addAll(StraightUtils.cutArea(straightArea, createLine5, createLine6, createLine7, createLine8, createLine9));
                    }
                }
            } else if (i3 == 1) {
                StraightLine createLine10 = StraightUtils.createLine(straightArea, Line.Direction.HORIZONTAL, 0.33333334f);
                StraightLine createLine11 = StraightUtils.createLine(straightArea, Line.Direction.HORIZONTAL, 0.6666667f);
                StraightLine createLine12 = StraightUtils.createLine(straightArea, Line.Direction.VERTICAL, 0.5f);
                this.lines.add(createLine10);
                this.lines.add(createLine11);
                this.lines.add(createLine12);
                arrayList.addAll(StraightUtils.cutArea(straightArea, createLine10, createLine11, createLine12, Line.Direction.HORIZONTAL));
            } else if (i3 == 2) {
                StraightLine createLine13 = StraightUtils.createLine(straightArea, Line.Direction.HORIZONTAL, 0.33333334f);
                StraightLine createLine14 = StraightUtils.createLine(straightArea, Line.Direction.HORIZONTAL, 0.6666667f);
                StraightLine createLine15 = StraightUtils.createLine(straightArea, Line.Direction.VERTICAL, 0.33333334f);
                StraightLine createLine16 = StraightUtils.createLine(straightArea, Line.Direction.VERTICAL, 0.6666667f);
                this.lines.add(createLine13);
                this.lines.add(createLine14);
                this.lines.add(createLine15);
                this.lines.add(createLine16);
                arrayList.addAll(StraightUtils.cutArea(straightArea, createLine13, createLine14, createLine15, createLine16));
            }
        } else if (i3 == 1) {
            arrayList.addAll(addCross(i, 0.5f));
        } else if (i3 == 2) {
            StraightLine createLine17 = StraightUtils.createLine(straightArea, Line.Direction.VERTICAL, 0.33333334f);
            StraightLine createLine18 = StraightUtils.createLine(straightArea, Line.Direction.VERTICAL, 0.6666667f);
            StraightLine createLine19 = StraightUtils.createLine(straightArea, Line.Direction.HORIZONTAL, 0.5f);
            this.lines.add(createLine17);
            this.lines.add(createLine18);
            this.lines.add(createLine19);
            arrayList.addAll(StraightUtils.cutArea(straightArea, createLine17, createLine18, createLine19, Line.Direction.VERTICAL));
        } else if (i3 == 3) {
            StraightLine createLine20 = StraightUtils.createLine(straightArea, Line.Direction.VERTICAL, 0.25f);
            StraightLine createLine21 = StraightUtils.createLine(straightArea, Line.Direction.VERTICAL, 0.5f);
            StraightLine createLine22 = StraightUtils.createLine(straightArea, Line.Direction.VERTICAL, 0.75f);
            StraightLine createLine23 = StraightUtils.createLine(straightArea, Line.Direction.HORIZONTAL, 0.5f);
            this.lines.add(createLine20);
            this.lines.add(createLine21);
            this.lines.add(createLine22);
            this.lines.add(createLine23);
            arrayList.addAll(StraightUtils.cutArea(straightArea, createLine20, createLine21, createLine22, createLine23, Line.Direction.VERTICAL));
        } else if (i3 == 4) {
            StraightLine createLine24 = StraightUtils.createLine(straightArea, Line.Direction.VERTICAL, 0.2f);
            StraightLine createLine25 = StraightUtils.createLine(straightArea, Line.Direction.VERTICAL, 0.4f);
            StraightLine createLine26 = StraightUtils.createLine(straightArea, Line.Direction.VERTICAL, 0.6f);
            StraightLine createLine27 = StraightUtils.createLine(straightArea, Line.Direction.VERTICAL, 0.8f);
            StraightLine createLine28 = StraightUtils.createLine(straightArea, Line.Direction.HORIZONTAL, 0.5f);
            this.lines.add(createLine24);
            this.lines.add(createLine25);
            this.lines.add(createLine26);
            this.lines.add(createLine27);
            this.lines.add(createLine28);
            arrayList.addAll(StraightUtils.cutArea(straightArea, createLine24, createLine25, createLine26, createLine27, createLine28, Line.Direction.HORIZONTAL));
        }
        this.areas.addAll(arrayList);
        updateLineLimit();
        sortAreas();
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public List<StraightArea> cutSpiral(int i) {
        StraightArea straightArea = this.areas.get(i);
        this.areas.remove(straightArea);
        Log.i("jia", "cutSpiral area width:" + straightArea.width() + ",height:" + straightArea.height());
        ArrayList arrayList = new ArrayList();
        float width = straightArea.width();
        float height = straightArea.height();
        float f = height / 3.0f;
        PointF pointF = new PointF(0.0f, f);
        float f2 = width / 3.0f;
        float f3 = f2 * 2.0f;
        PointF pointF2 = new PointF(f3, 0.0f);
        float f4 = 2.0f * f;
        PointF pointF3 = new PointF(width, f4);
        PointF pointF4 = new PointF(f2, height);
        PointF pointF5 = new PointF(f2, f);
        PointF pointF6 = new PointF(f3, f);
        PointF pointF7 = new PointF(f3, f4);
        PointF pointF8 = new PointF(f2, f4);
        StraightLine straightLine = new StraightLine(pointF, pointF6);
        StraightLine straightLine2 = new StraightLine(pointF2, pointF7);
        StraightLine straightLine3 = new StraightLine(pointF8, pointF3);
        StraightLine straightLine4 = new StraightLine(pointF5, pointF4);
        straightLine.setAttachLineStart(straightArea.lineLeft);
        straightLine.setAttachLineEnd(straightLine2);
        straightLine.setUpperLine(straightArea.lineTop);
        straightLine.setLowerLine(straightLine3);
        straightLine2.setAttachLineStart(straightArea.lineTop);
        straightLine2.setAttachLineEnd(straightLine3);
        straightLine2.setUpperLine(straightArea.lineRight);
        straightLine2.setLowerLine(straightLine4);
        straightLine3.setAttachLineStart(straightLine4);
        straightLine3.setAttachLineEnd(straightArea.lineRight);
        straightLine3.setUpperLine(straightLine);
        straightLine3.setLowerLine(straightArea.lineBottom);
        straightLine4.setAttachLineStart(straightLine);
        straightLine4.setAttachLineEnd(straightArea.lineBottom);
        straightLine4.setUpperLine(straightLine2);
        straightLine4.setLowerLine(straightArea.lineLeft);
        this.lines.add(straightLine);
        this.lines.add(straightLine2);
        this.lines.add(straightLine3);
        this.lines.add(straightLine4);
        StraightArea straightArea2 = new StraightArea(straightArea);
        straightArea2.lineRight = straightLine2;
        straightArea2.lineBottom = straightLine;
        arrayList.add(straightArea2);
        StraightArea straightArea3 = new StraightArea(straightArea);
        straightArea3.lineLeft = straightLine2;
        straightArea3.lineBottom = straightLine3;
        arrayList.add(straightArea3);
        StraightArea straightArea4 = new StraightArea(straightArea);
        straightArea4.lineRight = straightLine4;
        straightArea4.lineTop = straightLine;
        arrayList.add(straightArea4);
        StraightArea straightArea5 = new StraightArea(straightArea);
        straightArea5.lineTop = straightLine;
        straightArea5.lineRight = straightLine2;
        straightArea5.lineLeft = straightLine4;
        straightArea5.lineBottom = straightLine3;
        arrayList.add(straightArea5);
        StraightArea straightArea6 = new StraightArea(straightArea);
        straightArea6.lineLeft = straightLine4;
        straightArea6.lineTop = straightLine3;
        arrayList.add(straightArea6);
        this.areas.addAll(arrayList);
        updateLineLimit();
        sortAreas();
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public List<StraightArea> cutAreaInsideThree(int i) {
        StraightArea straightArea = this.areas.get(i);
        this.areas.remove(straightArea);
        ArrayList arrayList = new ArrayList();
        float width = straightArea.width() / 24.0f;
        float height = straightArea.height() / 24.0f;
        PointF pointF = new PointF(width, height);
        float f = 21.8f * width;
        PointF pointF2 = new PointF(f, height);
        float f2 = height * 19.9f;
        PointF pointF3 = new PointF(f, f2);
        PointF pointF4 = new PointF(width, f2);
        StraightLine straightLine = new StraightLine(pointF, pointF2);
        StraightLine straightLine2 = new StraightLine(pointF2, pointF3);
        StraightLine straightLine3 = new StraightLine(pointF3, pointF4);
        StraightLine straightLine4 = new StraightLine(pointF4, pointF);
        this.lines.add(straightLine);
        this.lines.add(straightLine2);
        this.lines.add(straightLine3);
        this.lines.add(straightLine4);
        StraightArea straightArea2 = new StraightArea(straightArea);
        straightArea2.lineTop = straightLine;
        straightArea2.lineRight = straightLine2;
        straightArea2.lineBottom = straightLine3;
        straightArea2.lineLeft = straightLine4;
        arrayList.add(straightArea2);
        this.areas.addAll(arrayList);
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public List<StraightArea> cutAreaInsideFour(int i) {
        StraightArea straightArea = this.areas.get(i);
        this.areas.remove(straightArea);
        ArrayList arrayList = new ArrayList();
        float width = straightArea.width() / 12.0f;
        float f = width * 1.0f;
        float height = straightArea.height() / 12.0f;
        float f2 = 1.0f * height;
        PointF pointF = new PointF(f, f2);
        float f3 = width * 9.95f;
        PointF pointF2 = new PointF(f3, f2);
        float f4 = height * 8.15f;
        PointF pointF3 = new PointF(f3, f4);
        PointF pointF4 = new PointF(f, f4);
        StraightLine straightLine = new StraightLine(pointF, pointF2);
        StraightLine straightLine2 = new StraightLine(pointF2, pointF3);
        StraightLine straightLine3 = new StraightLine(pointF3, pointF4);
        StraightLine straightLine4 = new StraightLine(pointF4, pointF);
        this.lines.add(straightLine);
        this.lines.add(straightLine2);
        this.lines.add(straightLine3);
        this.lines.add(straightLine4);
        StraightArea straightArea2 = new StraightArea(straightArea);
        straightArea2.lineTop = straightLine;
        straightArea2.lineRight = straightLine2;
        straightArea2.lineBottom = straightLine3;
        straightArea2.lineLeft = straightLine4;
        arrayList.add(straightArea2);
        this.areas.addAll(arrayList);
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public List<StraightArea> cutAreaInsideFive(int i) {
        StraightArea straightArea = this.areas.get(i);
        this.areas.remove(straightArea);
        ArrayList arrayList = new ArrayList();
        float width = straightArea.width() / 12.0f;
        float f = width * 1.0f;
        float height = straightArea.height() / 12.0f;
        float f2 = 1.0f * height;
        PointF pointF = new PointF(f, f2);
        float f3 = width * 10.8f;
        PointF pointF2 = new PointF(f3, f2);
        float f4 = height * 10.0f;
        PointF pointF3 = new PointF(f3, f4);
        PointF pointF4 = new PointF(f, f4);
        StraightLine straightLine = new StraightLine(pointF, pointF2);
        StraightLine straightLine2 = new StraightLine(pointF2, pointF3);
        StraightLine straightLine3 = new StraightLine(pointF3, pointF4);
        StraightLine straightLine4 = new StraightLine(pointF4, pointF);
        this.lines.add(straightLine);
        this.lines.add(straightLine2);
        this.lines.add(straightLine3);
        this.lines.add(straightLine4);
        StraightArea straightArea2 = new StraightArea(straightArea);
        straightArea2.lineTop = straightLine;
        straightArea2.lineRight = straightLine2;
        straightArea2.lineBottom = straightLine3;
        straightArea2.lineLeft = straightLine4;
        arrayList.add(straightArea2);
        this.areas.addAll(arrayList);
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public List<StraightArea> cutAreaLifeFourFold(int i) {
        StraightArea straightArea = this.areas.get(i);
        this.areas.remove(straightArea);
        ArrayList arrayList = new ArrayList();
        float width = straightArea.width();
        float height = straightArea.height();
        float f = (45.0f * width) / 1200.0f;
        float f2 = (97.0f * height) / 1800.0f;
        float f3 = (555.0f * width) / 1200.0f;
        float f4 = (478.0f * height) / 1800.0f;
        arrayList.add(createStraightArea(straightArea, new PointF(f, f2), new PointF(f3, f2), new PointF(f3, f4), new PointF(f, f4)));
        float f5 = (506.0f * height) / 1800.0f;
        float f6 = (887.0f * height) / 1800.0f;
        arrayList.add(createStraightArea(straightArea, new PointF(f, f5), new PointF(f3, f5), new PointF(f3, f6), new PointF(f, f6)));
        float f7 = (916.0f * height) / 1800.0f;
        float f8 = (1297.0f * height) / 1800.0f;
        arrayList.add(createStraightArea(straightArea, new PointF(f, f7), new PointF(f3, f7), new PointF(f3, f8), new PointF(f, f8)));
        float f9 = (1325.0f * height) / 1800.0f;
        float f10 = (height * 1706.0f) / 1800.0f;
        arrayList.add(createStraightArea(straightArea, new PointF(f, f9), new PointF(f3, f9), new PointF(f3, f10), new PointF(f, f10)));
        float f11 = (645.0f * width) / 1200.0f;
        float f12 = (width * 1155.0f) / 1200.0f;
        arrayList.add(createStraightArea(straightArea, new PointF(f11, f2), new PointF(f12, f2), new PointF(f12, f4), new PointF(f11, f4)));
        arrayList.add(createStraightArea(straightArea, new PointF(f11, f5), new PointF(f12, f5), new PointF(f12, f6), new PointF(f11, f6)));
        arrayList.add(createStraightArea(straightArea, new PointF(f11, f7), new PointF(f12, f7), new PointF(f12, f8), new PointF(f11, f8)));
        arrayList.add(createStraightArea(straightArea, new PointF(f11, f9), new PointF(f12, f9), new PointF(f12, f10), new PointF(f11, f10)));
        this.areas.addAll(arrayList);
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public List<StraightArea> cutAreaHalf2535(int i) {
        StraightArea straightArea = this.areas.get(i);
        this.areas.remove(straightArea);
        ArrayList arrayList = new ArrayList();
        float width = straightArea.width();
        float height = straightArea.height();
        float f = (145.0f * width) / 900.0f;
        float f2 = (47.0f * height) / 900.0f;
        float f3 = (440.0f * width) / 900.0f;
        float f4 = (460.0f * height) / 900.0f;
        arrayList.add(createStraightArea(straightArea, new PointF(f, f2), new PointF(f3, f2), new PointF(f3, f4), new PointF(f, f4)));
        float f5 = (470.0f * width) / 900.0f;
        float f6 = (width * 765.0f) / 900.0f;
        arrayList.add(createStraightArea(straightArea, new PointF(f5, f2), new PointF(f6, f2), new PointF(f6, f4), new PointF(f5, f4)));
        float f7 = (480.0f * height) / 900.0f;
        float f8 = (height * 893.0f) / 900.0f;
        arrayList.add(createStraightArea(straightArea, new PointF(f, f7), new PointF(f3, f7), new PointF(f3, f8), new PointF(f, f8)));
        arrayList.add(createStraightArea(straightArea, new PointF(f5, f7), new PointF(f6, f7), new PointF(f6, f8), new PointF(f5, f8)));
        this.areas.addAll(arrayList);
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public List<StraightArea> cutAreaHalf3545(int i) {
        StraightArea straightArea = this.areas.get(i);
        this.areas.remove(straightArea);
        ArrayList arrayList = new ArrayList();
        float width = straightArea.width();
        float height = straightArea.height();
        float f = (27.0f * width) / 900.0f;
        float f2 = (184.0f * height) / 900.0f;
        float f3 = (440.0f * width) / 900.0f;
        float f4 = (height * 715.0f) / 900.0f;
        arrayList.add(createStraightArea(straightArea, new PointF(f, f2), new PointF(f3, f2), new PointF(f3, f4), new PointF(f, f4)));
        float f5 = (460.0f * width) / 900.0f;
        float f6 = (width * 873.0f) / 900.0f;
        arrayList.add(createStraightArea(straightArea, new PointF(f5, f2), new PointF(f6, f2), new PointF(f6, f4), new PointF(f5, f4)));
        this.areas.addAll(arrayList);
        return arrayList;
    }

    private StraightArea createStraightArea(StraightArea straightArea, PointF pointF, PointF pointF2, PointF pointF3, PointF pointF4) {
        StraightLine straightLine = new StraightLine(pointF, pointF2);
        StraightLine straightLine2 = new StraightLine(pointF2, pointF3);
        StraightLine straightLine3 = new StraightLine(pointF3, pointF4);
        StraightLine straightLine4 = new StraightLine(pointF4, pointF);
        this.lines.add(straightLine);
        this.lines.add(straightLine2);
        this.lines.add(straightLine3);
        this.lines.add(straightLine4);
        StraightArea straightArea2 = new StraightArea(straightArea);
        straightArea2.lineTop = straightLine;
        straightArea2.lineRight = straightLine2;
        straightArea2.lineBottom = straightLine3;
        straightArea2.lineLeft = straightLine4;
        return straightArea2;
    }

    private void sortAreas() {
        Collections.sort(this.areas, this.areaComparator);
    }

    private void updateLineLimit() {
        for (Line line : this.lines) {
            updateUpperLine(line);
            updateLowerLine(line);
        }
    }

    private void updateLowerLine(Line line) {
        for (Line line2 : this.lines) {
            if (line2 != line && line2.direction() == line.direction() && line2.attachStartLine() == line.attachStartLine() && line2.attachEndLine() == line.attachEndLine()) {
                if (line2.direction() == Line.Direction.HORIZONTAL) {
                    if (line2.minY() > line.lowerLine().maxY() && line2.maxY() < line.minY()) {
                        line.setLowerLine(line2);
                    }
                } else if (line2.minX() > line.lowerLine().maxX() && line2.maxX() < line.minX()) {
                    line.setLowerLine(line2);
                }
            }
        }
    }

    private void updateUpperLine(Line line) {
        for (Line line2 : this.lines) {
            if (line2 != line && line2.direction() == line.direction() && line2.attachStartLine() == line.attachStartLine() && line2.attachEndLine() == line.attachEndLine()) {
                if (line2.direction() == Line.Direction.HORIZONTAL) {
                    if (line2.maxY() < line.upperLine().minY() && line2.minY() > line.maxY()) {
                        line.setUpperLine(line2);
                    }
                } else if (line2.maxX() < line.upperLine().minX() && line2.minX() > line.maxX()) {
                    line.setUpperLine(line2);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public List<StraightArea> cutArea5335(int i) {
        StraightArea straightArea = this.areas.get(i);
        this.areas.remove(straightArea);
        ArrayList arrayList = new ArrayList();
        float width = straightArea.width();
        float height = straightArea.height();
        float f = (200.0f * width) / 1200.0f;
        float f2 = (260.0f * height) / 1800.0f;
        float f3 = (width * 1000.0f) / 1200.0f;
        float f4 = (678.0f * height) / 1800.0f;
        arrayList.add(createStraightArea(straightArea, new PointF(f, f2), new PointF(f3, f2), new PointF(f3, f4), new PointF(f, f4)));
        float f5 = 698.0f * height;
        PointF pointF = new PointF(f, f5 / 1807.0f);
        PointF pointF2 = new PointF(f3, f5 / 1800.0f);
        float f6 = (1116.0f * height) / 1800.0f;
        arrayList.add(createStraightArea(straightArea, pointF, pointF2, new PointF(f3, f6), new PointF(f, f6)));
        float f7 = (1136.0f * height) / 1800.0f;
        float f8 = (height * 1554.0f) / 1800.0f;
        arrayList.add(createStraightArea(straightArea, new PointF(f, f7), new PointF(f3, f7), new PointF(f3, f8), new PointF(f, f8)));
        this.areas.addAll(arrayList);
        return arrayList;
    }
}
