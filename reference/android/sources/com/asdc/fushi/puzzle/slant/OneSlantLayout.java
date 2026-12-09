package com.asdc.fushi.puzzle.slant;

import com.xiaopo.flying.puzzle.Line;

/* loaded from: classes.dex */
public class OneSlantLayout extends NumberSlantLayout {
    @Override // com.asdc.fushi.puzzle.slant.NumberSlantLayout
    public int getThemeCount() {
        return 3;
    }

    public OneSlantLayout(int i) {
        super(i);
    }

    @Override // com.xiaopo.flying.puzzle.slant.SlantPuzzleLayout, com.xiaopo.flying.puzzle.PuzzleLayout
    public void layout() {
        int i = this.theme;
        if (i == 0) {
            addLine(0, Line.Direction.HORIZONTAL, 0.56f, 0.44f);
        } else if (i == 1) {
            addLine(0, Line.Direction.VERTICAL, 0.56f, 0.44f);
        } else {
            if (i != 2) {
                return;
            }
            addCross(0, 0.56f, 0.44f, 0.56f, 0.44f);
        }
    }
}
