package com.asdc.fushi.puzzle.straight;

import com.xiaopo.flying.puzzle.Line;

/* loaded from: classes.dex */
public class FourStraightLayout extends NumberStraightLayout {
    private static final String TAG = "FourStraightLayout";

    @Override // com.asdc.fushi.puzzle.straight.NumberStraightLayout
    public int getThemeCount() {
        return 10;
    }

    public FourStraightLayout(int i) {
        super(i);
    }

    @Override // com.xiaopo.flying.puzzle.straight.StraightPuzzleLayout, com.xiaopo.flying.puzzle.PuzzleLayout
    public void layout() {
        switch (this.theme) {
            case 0:
                cutBorderEqualPart(0, 4, Line.Direction.HORIZONTAL);
                return;
            case 1:
                cutBorderEqualPart(0, 4, Line.Direction.VERTICAL);
                return;
            case 2:
                addCross(0, 0.5f);
                return;
            case 3:
                addLine(0, Line.Direction.HORIZONTAL, 0.33333334f);
                cutBorderEqualPart(0, 3, Line.Direction.VERTICAL);
                return;
            case 4:
                addLine(0, Line.Direction.HORIZONTAL, 0.6666667f);
                cutBorderEqualPart(1, 3, Line.Direction.VERTICAL);
                return;
            case 5:
                addLine(0, Line.Direction.VERTICAL, 0.33333334f);
                cutBorderEqualPart(0, 3, Line.Direction.HORIZONTAL);
                return;
            case 6:
                addLine(0, Line.Direction.VERTICAL, 0.6666667f);
                cutBorderEqualPart(1, 3, Line.Direction.HORIZONTAL);
                return;
            case 7:
                addLine(0, Line.Direction.VERTICAL, 0.5f);
                addLine(1, Line.Direction.HORIZONTAL, 0.6666667f);
                addLine(1, Line.Direction.HORIZONTAL, 0.33333334f);
                return;
            case 8:
                addLine(0, Line.Direction.VERTICAL, 0.5f);
                cutBorderEqualPart(1, 3, Line.Direction.HORIZONTAL);
                return;
            case 9:
                addLine(0, Line.Direction.HORIZONTAL, 0.5f);
                addLine(0, Line.Direction.VERTICAL, 0.25f);
                addLine(2, Line.Direction.VERTICAL, 0.75f);
                return;
            case 10:
                cutAreaHalf2535(0);
                return;
            default:
                cutBorderEqualPart(0, 4, Line.Direction.HORIZONTAL);
                return;
        }
    }
}
