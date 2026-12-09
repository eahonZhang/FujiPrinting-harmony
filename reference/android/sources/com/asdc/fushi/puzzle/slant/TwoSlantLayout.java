package com.asdc.fushi.puzzle.slant;

import com.xiaopo.flying.puzzle.Line;

/* loaded from: classes.dex */
public class TwoSlantLayout extends NumberSlantLayout {
    @Override // com.asdc.fushi.puzzle.slant.NumberSlantLayout
    public int getThemeCount() {
        return 2;
    }

    public TwoSlantLayout(int i) {
        super(i);
    }

    @Override // com.xiaopo.flying.puzzle.slant.SlantPuzzleLayout, com.xiaopo.flying.puzzle.PuzzleLayout
    public void layout() {
        int i = this.theme;
        if (i == 0) {
            addLine(0, Line.Direction.HORIZONTAL, 0.56f, 0.44f);
        } else {
            if (i != 1) {
                return;
            }
            addLine(0, Line.Direction.VERTICAL, 0.56f, 0.44f);
        }
    }
}
