package com.asdc.fushi.puzzle.straight;

import com.xiaopo.flying.puzzle.Line;

/* loaded from: classes.dex */
public class FiveStraightLayout extends NumberStraightLayout {
    @Override // com.asdc.fushi.puzzle.straight.NumberStraightLayout
    public int getThemeCount() {
        return 21;
    }

    public FiveStraightLayout(int i) {
        super(i);
    }

    @Override // com.xiaopo.flying.puzzle.straight.StraightPuzzleLayout, com.xiaopo.flying.puzzle.PuzzleLayout
    public void layout() {
        switch (this.theme) {
            case 0:
                cutBorderEqualPart(0, 5, Line.Direction.HORIZONTAL);
                return;
            case 1:
                cutBorderEqualPart(0, 5, Line.Direction.VERTICAL);
                return;
            case 2:
                addLine(0, Line.Direction.HORIZONTAL, 0.4f);
                addLine(0, Line.Direction.VERTICAL, 0.5f);
                cutBorderEqualPart(2, 3, Line.Direction.VERTICAL);
                return;
            case 3:
                addLine(0, Line.Direction.HORIZONTAL, 0.5f);
                cutBorderEqualPart(0, 3, Line.Direction.VERTICAL);
                addLine(3, Line.Direction.VERTICAL, 0.5f);
                return;
            case 4:
                addLine(0, Line.Direction.VERTICAL, 0.5f);
                cutBorderEqualPart(0, 3, Line.Direction.HORIZONTAL);
                addLine(1, Line.Direction.HORIZONTAL, 0.5f);
                return;
            case 5:
                addLine(0, Line.Direction.VERTICAL, 0.4f);
                cutBorderEqualPart(1, 3, Line.Direction.HORIZONTAL);
                addLine(0, Line.Direction.HORIZONTAL, 0.5f);
                return;
            case 6:
                addLine(0, Line.Direction.HORIZONTAL, 0.75f);
                cutBorderEqualPart(1, 4, Line.Direction.VERTICAL);
                return;
            case 7:
                addLine(0, Line.Direction.HORIZONTAL, 0.25f);
                cutBorderEqualPart(0, 4, Line.Direction.VERTICAL);
                return;
            case 8:
                addLine(0, Line.Direction.VERTICAL, 0.75f);
                cutBorderEqualPart(1, 4, Line.Direction.HORIZONTAL);
                return;
            case 9:
                addLine(0, Line.Direction.VERTICAL, 0.25f);
                cutBorderEqualPart(0, 4, Line.Direction.HORIZONTAL);
                return;
            case 10:
                addLine(0, Line.Direction.HORIZONTAL, 0.25f);
                addLine(1, Line.Direction.HORIZONTAL, 0.6666667f);
                addLine(0, Line.Direction.VERTICAL, 0.5f);
                addLine(3, Line.Direction.VERTICAL, 0.5f);
                return;
            case 11:
                addLine(0, Line.Direction.VERTICAL, 0.25f);
                addLine(1, Line.Direction.VERTICAL, 0.6666667f);
                addLine(0, Line.Direction.HORIZONTAL, 0.5f);
                addLine(2, Line.Direction.HORIZONTAL, 0.5f);
                return;
            case 12:
                addCross(0, 0.33333334f);
                addLine(2, Line.Direction.HORIZONTAL, 0.5f);
                return;
            case 13:
                addCross(0, 0.6666667f);
                addLine(1, Line.Direction.HORIZONTAL, 0.5f);
                return;
            case 14:
                addCross(0, 0.33333334f, 0.6666667f);
                addLine(3, Line.Direction.HORIZONTAL, 0.5f);
                return;
            case 15:
                addCross(0, 0.6666667f, 0.33333334f);
                addLine(0, Line.Direction.HORIZONTAL, 0.5f);
                return;
            case 16:
                cutSpiral(0);
                return;
            case 17:
                addLine(0, Line.Direction.VERTICAL, 0.5f);
                cutBorderEqualPart(1, 3, Line.Direction.HORIZONTAL);
                addLine(0, Line.Direction.HORIZONTAL, 0.5f);
                return;
            case 18:
                addLine(0, Line.Direction.VERTICAL, 0.5f);
                cutBorderEqualPart(0, 3, Line.Direction.HORIZONTAL);
                addLine(1, Line.Direction.HORIZONTAL, 0.5f);
                return;
            case 19:
                addLine(0, Line.Direction.HORIZONTAL, 0.5f);
                addLine(0, Line.Direction.VERTICAL, 0.5f);
                cutBorderEqualPart(2, 3, Line.Direction.VERTICAL);
                return;
            case 20:
                addLine(0, Line.Direction.HORIZONTAL, 0.5f);
                cutBorderEqualPart(0, 3, Line.Direction.VERTICAL);
                addLine(3, Line.Direction.VERTICAL, 0.5f);
                return;
            default:
                cutBorderEqualPart(0, 5, Line.Direction.HORIZONTAL);
                return;
        }
    }
}
