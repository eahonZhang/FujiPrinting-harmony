package com.asdc.fushi.puzzle.straight;

import com.xiaopo.flying.puzzle.PuzzleLayout;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class StraightLayoutHelper {
    private StraightLayoutHelper() {
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public static List<PuzzleLayout> getAllThemeLayout(int i) {
        ArrayList arrayList = new ArrayList();
        int i2 = 0;
        if (i != 12) {
            switch (i) {
                case 1:
                    while (i2 < 7) {
                        arrayList.add(new OneStraightLayout(i2));
                        i2++;
                    }
                    break;
                case 2:
                    while (i2 < 7) {
                        arrayList.add(new TwoStraightLayout(i2));
                        i2++;
                    }
                    break;
                case 3:
                    while (i2 < 6) {
                        arrayList.add(new ThreeStraightLayout(i2));
                        i2++;
                    }
                    break;
                case 4:
                    while (i2 < 10) {
                        arrayList.add(new FourStraightLayout(i2));
                        i2++;
                    }
                    break;
                case 5:
                    while (i2 < 21) {
                        arrayList.add(new FiveStraightLayout(i2));
                        i2++;
                    }
                    break;
                case 6:
                    while (i2 < 15) {
                        arrayList.add(new SixStraightLayout(i2));
                        i2++;
                    }
                    break;
                case 7:
                    while (i2 < 13) {
                        arrayList.add(new SevenStraightLayout(i2));
                        i2++;
                    }
                    break;
                case 8:
                    while (i2 < 13) {
                        arrayList.add(new EightStraightLayout(i2));
                        i2++;
                    }
                    break;
                case 9:
                    for (int i3 = 0; i3 < 11; i3++) {
                        arrayList.add(new NineStraightLayout(i3));
                    }
                    break;
            }
            return arrayList;
        }
        while (i2 < 11) {
            arrayList.add(new TwelveStraightLayout(i2));
            i2++;
        }
        return arrayList;
    }
}
