package com.asdc.fushi.puzzle.straight;

import com.xiaopo.flying.puzzle.Line;

/* loaded from: classes.dex */
public class EightStraightLayout extends NumberStraightLayout {
    @Override // com.asdc.fushi.puzzle.straight.NumberStraightLayout
    public int getThemeCount() {
        return 13;
    }

    public EightStraightLayout(int i) {
        super(i);
    }

    @Override // com.xiaopo.flying.puzzle.straight.StraightPuzzleLayout, com.xiaopo.flying.puzzle.PuzzleLayout
    public void layout() {
        int i = this.theme;
        if (i != 15) {
            switch (i) {
                case 0:
                    cutBorderEqualPart(0, 3, 1);
                    return;
                case 1:
                    cutBorderEqualPart(0, 1, 3);
                    return;
                case 2:
                    cutBorderEqualPart(0, 4, Line.Direction.VERTICAL);
                    addLine(3, Line.Direction.HORIZONTAL, 0.8f);
                    addLine(2, Line.Direction.HORIZONTAL, 0.6f);
                    addLine(1, Line.Direction.HORIZONTAL, 0.4f);
                    addLine(0, Line.Direction.HORIZONTAL, 0.2f);
                    return;
                case 3:
                    cutBorderEqualPart(0, 4, Line.Direction.HORIZONTAL);
                    addLine(3, Line.Direction.VERTICAL, 0.8f);
                    addLine(2, Line.Direction.VERTICAL, 0.6f);
                    addLine(1, Line.Direction.VERTICAL, 0.4f);
                    addLine(0, Line.Direction.VERTICAL, 0.2f);
                    return;
                case 4:
                    cutBorderEqualPart(0, 4, Line.Direction.VERTICAL);
                    addLine(3, Line.Direction.HORIZONTAL, 0.2f);
                    addLine(2, Line.Direction.HORIZONTAL, 0.4f);
                    addLine(1, Line.Direction.HORIZONTAL, 0.6f);
                    addLine(0, Line.Direction.HORIZONTAL, 0.8f);
                    return;
                case 5:
                    cutBorderEqualPart(0, 4, Line.Direction.HORIZONTAL);
                    addLine(3, Line.Direction.VERTICAL, 0.2f);
                    addLine(2, Line.Direction.VERTICAL, 0.4f);
                    addLine(1, Line.Direction.VERTICAL, 0.6f);
                    addLine(0, Line.Direction.VERTICAL, 0.8f);
                    return;
                case 6:
                    cutBorderEqualPart(0, 3, Line.Direction.HORIZONTAL);
                    cutBorderEqualPart(2, 3, Line.Direction.VERTICAL);
                    cutBorderEqualPart(1, 2, Line.Direction.VERTICAL);
                    cutBorderEqualPart(0, 3, Line.Direction.VERTICAL);
                    return;
                case 7:
                    cutBorderEqualPart(0, 3, Line.Direction.VERTICAL);
                    cutBorderEqualPart(2, 3, Line.Direction.HORIZONTAL);
                    cutBorderEqualPart(1, 2, Line.Direction.HORIZONTAL);
                    cutBorderEqualPart(0, 3, Line.Direction.HORIZONTAL);
                    return;
                case 8:
                    addLine(0, Line.Direction.HORIZONTAL, 0.8f);
                    cutBorderEqualPart(1, 5, Line.Direction.VERTICAL);
                    addLine(0, Line.Direction.HORIZONTAL, 0.5f);
                    addLine(1, Line.Direction.VERTICAL, 0.5f);
                    return;
                case 9:
                    cutBorderEqualPart(0, 3, Line.Direction.HORIZONTAL);
                    cutBorderEqualPart(2, 2, Line.Direction.VERTICAL);
                    cutBorderEqualPart(1, 3, Line.Direction.VERTICAL);
                    addLine(0, Line.Direction.VERTICAL, 0.75f);
                    addLine(0, Line.Direction.VERTICAL, 0.33333334f);
                    return;
                case 10:
                    cutBorderEqualPart(0, 2, 1);
                    addLine(5, Line.Direction.VERTICAL, 0.5f);
                    addLine(4, Line.Direction.VERTICAL, 0.5f);
                    return;
                case 11:
                    addLine(0, Line.Direction.HORIZONTAL, 0.33333334f);
                    cutBorderEqualPart(1, 1, 2);
                    addLine(0, Line.Direction.VERTICAL, 0.5f);
                    return;
                case 12:
                    addLine(0, Line.Direction.VERTICAL, 0.33333334f);
                    cutBorderEqualPart(1, 2, 1);
                    addLine(0, Line.Direction.HORIZONTAL, 0.5f);
                    return;
                default:
                    return;
            }
        }
        cutAreaLifeFourFold(0);
    }
}
