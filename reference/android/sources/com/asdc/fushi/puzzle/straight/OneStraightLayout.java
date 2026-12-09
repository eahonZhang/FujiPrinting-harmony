package com.asdc.fushi.puzzle.straight;

import com.xiaopo.flying.puzzle.Line;

/* loaded from: classes.dex */
public class OneStraightLayout extends NumberStraightLayout {
    @Override // com.asdc.fushi.puzzle.straight.NumberStraightLayout
    public int getThemeCount() {
        return 6;
    }

    public OneStraightLayout(int i) {
        super(i);
    }

    @Override // com.xiaopo.flying.puzzle.straight.StraightPuzzleLayout, com.xiaopo.flying.puzzle.PuzzleLayout
    public void layout() {
        switch (this.theme) {
            case 0:
                addLine(0, Line.Direction.HORIZONTAL, 0.5f);
                return;
            case 1:
                addLine(0, Line.Direction.VERTICAL, 0.5f);
                return;
            case 2:
                addCross(0, 0.5f);
                return;
            case 3:
                cutBorderEqualPart(0, 2, 1);
                return;
            case 4:
                cutBorderEqualPart(0, 1, 2);
                return;
            case 5:
                cutBorderEqualPart(0, 2, 2);
                return;
            case 6:
                cutBorderEqualPart(0, 3, 2);
                return;
            case 7:
                cutBorderEqualPart(0, 1, 4);
                return;
            case 8:
                cutAreaInsideThree(0);
                return;
            case 9:
                cutAreaInsideFive(0);
                return;
            case 10:
                cutAreaInsideFour(0);
                return;
            default:
                addLine(0, Line.Direction.HORIZONTAL, 0.5f);
                return;
        }
    }
}
