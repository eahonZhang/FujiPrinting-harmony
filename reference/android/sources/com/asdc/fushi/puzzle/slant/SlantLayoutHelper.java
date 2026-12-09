package com.asdc.fushi.puzzle.slant;

import com.xiaopo.flying.puzzle.PuzzleLayout;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class SlantLayoutHelper {
    private SlantLayoutHelper() {
    }

    public static List<PuzzleLayout> getAllThemeLayout(int i) {
        ArrayList arrayList = new ArrayList();
        int i2 = 0;
        if (i == 1) {
            while (i2 < 3) {
                arrayList.add(new OneSlantLayout(i2));
                i2++;
            }
        } else if (i == 2) {
            while (i2 < 2) {
                arrayList.add(new TwoSlantLayout(i2));
                i2++;
            }
        } else if (i == 3) {
            while (i2 < 6) {
                arrayList.add(new ThreeSlantLayout(i2));
                i2++;
            }
        }
        return arrayList;
    }
}
