package com.asdc.fushi.puzzle.slant;

import com.xiaopo.flying.puzzle.Line;

/* loaded from: classes.dex */
public class ThreeSlantLayout extends NumberSlantLayout {
    @Override // com.asdc.fushi.puzzle.slant.NumberSlantLayout
    public int getThemeCount() {
        return 6;
    }

    public ThreeSlantLayout(int i) {
        super(i);
    }

    @Override // com.xiaopo.flying.puzzle.slant.SlantPuzzleLayout, com.xiaopo.flying.puzzle.PuzzleLayout
    public void layout() {
        int i = this.theme;
        if (i == 0) {
            addLine(0, Line.Direction.HORIZONTAL, 0.5f);
            addLine(0, Line.Direction.VERTICAL, 0.56f, 0.44f);
            return;
        }
        if (i == 1) {
            addLine(0, Line.Direction.HORIZONTAL, 0.5f);
            addLine(1, Line.Direction.VERTICAL, 0.56f, 0.44f);
            return;
        }
        if (i == 2) {
            addLine(0, Line.Direction.VERTICAL, 0.5f);
            addLine(0, Line.Direction.HORIZONTAL, 0.56f, 0.44f);
            return;
        }
        if (i == 3) {
            addLine(0, Line.Direction.VERTICAL, 0.5f);
            addLine(1, Line.Direction.HORIZONTAL, 0.56f, 0.44f);
        } else if (i == 4) {
            addLine(0, Line.Direction.HORIZONTAL, 0.44f, 0.56f);
            addLine(0, Line.Direction.VERTICAL, 0.56f, 0.44f);
        } else {
            if (i != 5) {
                return;
            }
            addLine(0, Line.Direction.VERTICAL, 0.56f, 0.44f);
            addLine(1, Line.Direction.HORIZONTAL, 0.44f, 0.56f);
        }
    }
}
