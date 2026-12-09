package com.asdc.fushi.puzzle.straight;

import com.xiaopo.flying.puzzle.Line;

/* loaded from: classes.dex */
public class SevenStraightLayout extends NumberStraightLayout {
    @Override // com.asdc.fushi.puzzle.straight.NumberStraightLayout
    public int getThemeCount() {
        return 13;
    }

    public SevenStraightLayout(int i) {
        super(i);
    }

    @Override // com.xiaopo.flying.puzzle.straight.StraightPuzzleLayout, com.xiaopo.flying.puzzle.PuzzleLayout
    public void layout() {
        switch (this.theme) {
            case 0:
                addLine(0, Line.Direction.HORIZONTAL, 0.5f);
                cutBorderEqualPart(1, 4, Line.Direction.VERTICAL);
                cutBorderEqualPart(0, 3, Line.Direction.VERTICAL);
                return;
            case 1:
                addLine(0, Line.Direction.VERTICAL, 0.5f);
                cutBorderEqualPart(1, 4, Line.Direction.HORIZONTAL);
                cutBorderEqualPart(0, 3, Line.Direction.HORIZONTAL);
                return;
            case 2:
                addLine(0, Line.Direction.HORIZONTAL, 0.5f);
                cutBorderEqualPart(1, 1, 2);
                return;
            case 3:
                addLine(0, Line.Direction.HORIZONTAL, 0.6666667f);
                cutBorderEqualPart(1, 3, Line.Direction.VERTICAL);
                addCross(0, 0.5f);
                return;
            case 4:
                cutBorderEqualPart(0, 3, Line.Direction.VERTICAL);
                cutBorderEqualPart(2, 3, Line.Direction.HORIZONTAL);
                cutBorderEqualPart(0, 3, Line.Direction.HORIZONTAL);
                return;
            case 5:
                addLine(0, Line.Direction.HORIZONTAL, 0.6666667f);
                addLine(1, Line.Direction.VERTICAL, 0.75f);
                addLine(0, Line.Direction.HORIZONTAL, 0.5f);
                addLine(1, Line.Direction.VERTICAL, 0.4f);
                cutBorderEqualPart(0, 3, Line.Direction.VERTICAL);
                return;
            case 6:
                addLine(0, Line.Direction.VERTICAL, 0.6666667f);
                addLine(1, Line.Direction.HORIZONTAL, 0.75f);
                addLine(0, Line.Direction.VERTICAL, 0.5f);
                addLine(1, Line.Direction.HORIZONTAL, 0.4f);
                cutBorderEqualPart(0, 3, Line.Direction.HORIZONTAL);
                return;
            case 7:
                addLine(0, Line.Direction.VERTICAL, 0.25f);
                addLine(1, Line.Direction.VERTICAL, 0.6666667f);
                addLine(2, Line.Direction.HORIZONTAL, 0.5f);
                addLine(1, Line.Direction.HORIZONTAL, 0.75f);
                addLine(1, Line.Direction.HORIZONTAL, 0.33333334f);
                addLine(0, Line.Direction.HORIZONTAL, 0.5f);
                return;
            case 8:
                addLine(0, Line.Direction.HORIZONTAL, 0.25f);
                addLine(1, Line.Direction.HORIZONTAL, 0.6666667f);
                cutBorderEqualPart(2, 3, Line.Direction.VERTICAL);
                cutBorderEqualPart(0, 3, Line.Direction.VERTICAL);
                return;
            case 9:
                addLine(0, Line.Direction.HORIZONTAL, 0.33333334f);
                cutBorderEqualPart(1, 1, 2);
                return;
            case 10:
                addLine(0, Line.Direction.VERTICAL, 0.6666667f);
                cutBorderEqualPart(1, 3, Line.Direction.HORIZONTAL);
                addCross(0, 0.5f, 0.5f);
                return;
            case 11:
                addLine(0, Line.Direction.HORIZONTAL, 0.6666667f);
                addLine(1, Line.Direction.VERTICAL, 0.5f);
                cutBorderEqualPart(0, 3, Line.Direction.VERTICAL);
                addLine(2, Line.Direction.HORIZONTAL, 0.5f);
                addLine(0, Line.Direction.HORIZONTAL, 0.5f);
                return;
            case 12:
                addLine(0, Line.Direction.VERTICAL, 0.33333334f);
                cutBorderEqualPart(1, 2, 1);
                return;
            default:
                return;
        }
    }
}
