package com.asdc.fushi.puzzle.straight;

import android.util.Log;
import com.xiaopo.flying.puzzle.Line;

/* loaded from: classes.dex */
public class TwoStraightLayout extends NumberStraightLayout {
    private float mRadio;

    @Override // com.asdc.fushi.puzzle.straight.NumberStraightLayout
    public int getThemeCount() {
        return 7;
    }

    public TwoStraightLayout(int i) {
        super(i);
        this.mRadio = 0.5f;
    }

    public TwoStraightLayout(float f, int i) {
        super(i);
        this.mRadio = 0.5f;
        if (0.5f > 1.0f) {
            Log.e("NumberStraightLayout", "CrossLayout: the radio can not greater than 1f");
            this.mRadio = 1.0f;
        }
        this.mRadio = f;
    }

    @Override // com.xiaopo.flying.puzzle.straight.StraightPuzzleLayout, com.xiaopo.flying.puzzle.PuzzleLayout
    public void layout() {
        switch (this.theme) {
            case 0:
                addLine(0, Line.Direction.HORIZONTAL, this.mRadio);
                return;
            case 1:
                addLine(0, Line.Direction.VERTICAL, this.mRadio);
                return;
            case 2:
                addLine(0, Line.Direction.HORIZONTAL, 0.33333334f);
                return;
            case 3:
                addLine(0, Line.Direction.HORIZONTAL, 0.6666667f);
                return;
            case 4:
                addLine(0, Line.Direction.VERTICAL, 0.33333334f);
                return;
            case 5:
                addLine(0, Line.Direction.VERTICAL, 0.6666667f);
                return;
            case 6:
                addCross(0, 0.5f);
                return;
            case 7:
                cutAreaHalf3545(0);
                return;
            default:
                addLine(0, Line.Direction.HORIZONTAL, this.mRadio);
                return;
        }
    }
}
