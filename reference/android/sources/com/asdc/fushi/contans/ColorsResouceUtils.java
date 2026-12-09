package com.asdc.fushi.contans;

import android.content.Context;
import android.graphics.Color;
import com.asdc.fushi.bean.TextColorBean;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class ColorsResouceUtils {
    public static String[] mColorName = {"000000", "ffffff", "7f7f7f", "cccccc", "ffe0f0", "fd5aa5", "ff2a7f", "ff033b", "c62130", "fc663c", "ffd802", "ffd264", "fff5b6", "feff02", "a9ff00", "688d6c", "05871a", "c2d1b4", "55d0b4", "cde9fe", "86d5fe", "4eb6ff", "1178de", "89abd9", "434ccd", "e2d3fe", "8d72fd", "8c83b8", "cd66ff", "8a2c9c", "3c0067"};

    public static List<TextColorBean> getColors(Context context) {
        ArrayList arrayList = new ArrayList();
        for (int i = 0; i < mColorName.length; i++) {
            TextColorBean textColorBean = new TextColorBean();
            textColorBean.setColor(Color.parseColor("#" + mColorName[i]));
            textColorBean.setResourceId(getResource(context, "color_" + mColorName[i]));
            textColorBean.setResourceIdSelected(getResource(context, "color_" + mColorName[i] + "_1"));
            arrayList.add(textColorBean);
        }
        return arrayList;
    }

    private static int getResource(Context context, String str) {
        return context.getResources().getIdentifier(str, "drawable", context.getPackageName());
    }
}
