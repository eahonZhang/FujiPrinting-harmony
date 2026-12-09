package com.xiaopo.flying.puzzle;

import android.graphics.PointF;

/* loaded from: classes.dex */
public interface Line {

    /* loaded from: classes.dex */
    public enum Direction {
        HORIZONTAL,
        VERTICAL
    }

    Line attachEndLine();

    Line attachStartLine();

    boolean contains(float f, float f2, float f3);

    Direction direction();

    PointF endPoint();

    float length();

    Line lowerLine();

    float maxX();

    float maxY();

    float minX();

    float minY();

    boolean move(float f, float f2);

    void offset(float f, float f2);

    void prepareMove();

    void setLowerLine(Line line);

    void setUpperLine(Line line);

    float slope();

    PointF startPoint();

    void update(float f, float f2);

    Line upperLine();
}
