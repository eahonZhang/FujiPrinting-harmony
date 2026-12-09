package com.asdc.fushi.puzzle.straight;

import com.xiaopo.flying.puzzle.Line;

/* loaded from: classes.dex */
public class NineStraightLayout extends NumberStraightLayout {
    @Override // com.asdc.fushi.puzzle.straight.NumberStraightLayout
    public int getThemeCount() {
        return 11;
    }

    public NineStraightLayout(int i) {
        super(i);
    }

    @Override // com.xiaopo.flying.puzzle.straight.StraightPuzzleLayout, com.xiaopo.flying.puzzle.PuzzleLayout
    public void layout() {
        switch (this.theme) {
            case 0:
                cutBorderEqualPart(0, 2, 2);
                return;
            case 1:
                addLine(0, Line.Direction.VERTICAL, 0.75f);
                addLine(0, Line.Direction.VERTICAL, 0.33333334f);
                cutBorderEqualPart(2, 4, Line.Direction.HORIZONTAL);
                cutBorderEqualPart(0, 4, Line.Direction.HORIZONTAL);
                return;
            case 2:
                addLine(0, Line.Direction.HORIZONTAL, 0.75f);
                addLine(0, Line.Direction.HORIZONTAL, 0.33333334f);
                cutBorderEqualPart(2, 4, Line.Direction.VERTICAL);
                cutBorderEqualPart(0, 4, Line.Direction.VERTICAL);
                return;
            case 3:
                addLine(0, Line.Direction.HORIZONTAL, 0.75f);
                addLine(0, Line.Direction.HORIZONTAL, 0.33333334f);
                cutBorderEqualPart(2, 3, Line.Direction.VERTICAL);
                addLine(1, Line.Direction.VERTICAL, 0.75f);
                addLine(1, Line.Direction.VERTICAL, 0.33333334f);
                cutBorderEqualPart(0, 3, Line.Direction.VERTICAL);
                return;
            case 4:
                addLine(0, Line.Direction.VERTICAL, 0.75f);
                addLine(0, Line.Direction.VERTICAL, 0.33333334f);
                cutBorderEqualPart(2, 3, Line.Direction.HORIZONTAL);
                addLine(1, Line.Direction.HORIZONTAL, 0.75f);
                addLine(1, Line.Direction.HORIZONTAL, 0.33333334f);
                cutBorderEqualPart(0, 3, Line.Direction.HORIZONTAL);
                return;
            case 5:
                cutBorderEqualPart(0, 3, Line.Direction.VERTICAL);
                addLine(2, Line.Direction.HORIZONTAL, 0.75f);
                addLine(2, Line.Direction.HORIZONTAL, 0.33333334f);
                cutBorderEqualPart(1, 3, Line.Direction.HORIZONTAL);
                addLine(0, Line.Direction.HORIZONTAL, 0.75f);
                addLine(0, Line.Direction.HORIZONTAL, 0.33333334f);
                return;
            case 6:
                cutBorderEqualPart(0, 3, Line.Direction.HORIZONTAL);
                addLine(2, Line.Direction.VERTICAL, 0.75f);
                addLine(2, Line.Direction.VERTICAL, 0.33333334f);
                cutBorderEqualPart(1, 3, Line.Direction.VERTICAL);
                addLine(0, Line.Direction.VERTICAL, 0.75f);
                addLine(0, Line.Direction.VERTICAL, 0.33333334f);
                return;
            case 7:
                addLine(0, Line.Direction.HORIZONTAL, 0.5f);
                cutBorderEqualPart(1, 1, 3);
                return;
            case 8:
                addLine(0, Line.Direction.HORIZONTAL, 0.33333334f);
                cutBorderEqualPart(1, 1, 3);
                return;
            case 9:
                addLine(0, Line.Direction.HORIZONTAL, 0.6666667f);
                cutBorderEqualPart(1, 4, Line.Direction.VERTICAL);
                addLine(0, Line.Direction.VERTICAL, 0.75f);
                addLine(1, Line.Direction.HORIZONTAL, 0.5f);
                addLine(0, Line.Direction.VERTICAL, 0.33333334f);
                addLine(0, Line.Direction.HORIZONTAL, 0.5f);
                return;
            case 10:
                cutBorderEqualPart(0, 3, Line.Direction.HORIZONTAL);
                cutBorderEqualPart(2, 4, Line.Direction.VERTICAL);
                cutBorderEqualPart(1, 3, Line.Direction.VERTICAL);
                addLine(0, Line.Direction.VERTICAL, 0.5f);
                return;
            default:
                return;
        }
    }
}
