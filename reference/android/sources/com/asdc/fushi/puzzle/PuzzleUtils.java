package com.asdc.fushi.puzzle;

import com.asdc.fushi.puzzle.slant.OneSlantLayout;
import com.asdc.fushi.puzzle.slant.SlantLayoutHelper;
import com.asdc.fushi.puzzle.slant.ThreeSlantLayout;
import com.asdc.fushi.puzzle.slant.TwoSlantLayout;
import com.asdc.fushi.puzzle.straight.EightStraightLayout;
import com.asdc.fushi.puzzle.straight.FiveStraightLayout;
import com.asdc.fushi.puzzle.straight.FourStraightLayout;
import com.asdc.fushi.puzzle.straight.NineStraightLayout;
import com.asdc.fushi.puzzle.straight.OneStraightLayout;
import com.asdc.fushi.puzzle.straight.SevenStraightLayout;
import com.asdc.fushi.puzzle.straight.SixStraightLayout;
import com.asdc.fushi.puzzle.straight.StraightLayoutHelper;
import com.asdc.fushi.puzzle.straight.ThreeStraightLayout;
import com.asdc.fushi.puzzle.straight.TwoStraightLayout;
import com.xiaopo.flying.puzzle.PuzzleLayout;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class PuzzleUtils {
    private PuzzleUtils() {
    }

    public static PuzzleLayout getPuzzleLayout(int i, int i2, int i3) {
        if (i == 0) {
            if (i2 == 1) {
                return new OneSlantLayout(i3);
            }
            if (i2 == 2) {
                return new TwoSlantLayout(i3);
            }
            if (i2 == 3) {
                return new ThreeSlantLayout(i3);
            }
            return new OneSlantLayout(i3);
        }
        switch (i2) {
            case 1:
                return new OneStraightLayout(i3);
            case 2:
                return new TwoStraightLayout(i3);
            case 3:
                return new ThreeStraightLayout(i3);
            case 4:
                return new FourStraightLayout(i3);
            case 5:
                return new FiveStraightLayout(i3);
            case 6:
                return new SixStraightLayout(i3);
            case 7:
                return new SevenStraightLayout(i3);
            case 8:
                return new EightStraightLayout(i3);
            case 9:
                return new NineStraightLayout(i3);
            default:
                return new OneStraightLayout(i3);
        }
    }

    public static List<PuzzleLayout> getAllPuzzleLayouts() {
        ArrayList arrayList = new ArrayList();
        arrayList.addAll(StraightLayoutHelper.getAllThemeLayout(4));
        arrayList.addAll(StraightLayoutHelper.getAllThemeLayout(6));
        arrayList.addAll(StraightLayoutHelper.getAllThemeLayout(9));
        arrayList.addAll(StraightLayoutHelper.getAllThemeLayout(12));
        return arrayList;
    }

    public static List<PuzzleLayout> getPuzzleLayouts(int i) {
        ArrayList arrayList = new ArrayList();
        arrayList.addAll(SlantLayoutHelper.getAllThemeLayout(i));
        arrayList.addAll(StraightLayoutHelper.getAllThemeLayout(i));
        return arrayList;
    }
}
