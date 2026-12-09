package com.hiti.printerprotocol.utility;

import android.content.Context;
import android.util.Pair;
import com.hiti.printerprotocol.WirelessType;
import com.hiti.utility.resource.ResourceSearcher;
import java.io.IOException;
import java.io.InputStream;

/* loaded from: classes.dex */
public class BurnFWUtility {
    public static final int FROM_ASSET = 0;
    public static final int FROM_SD = 1;

    public static String GetAppFWVersion(Context context, String str) {
        String str2;
        if (str.equals(WirelessType.TYPE_P462)) {
            str2 = "version_p462";
        } else {
            str2 = str.equals(WirelessType.TYPE_P310W) ? "version_p310w" : "version";
        }
        return context.getString(ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, str2)).replace(".", "").substring(0, 4);
    }

    public static Pair<Integer, String> GetTheNewestFWVersion(Context context, String str) {
        return new Pair<>(0, GetAppFWVersion(context, str));
    }

    public static InputStream getAppFWFileName(Context context, String str) throws IOException {
        String str2;
        if (str.equals(WirelessType.TYPE_P462)) {
            str2 = "FW/ROM_ALL_p462.bin";
        } else {
            str2 = str.equals(WirelessType.TYPE_P310W) ? "FW/ROM_ALL_p310w.bin" : "FW/ROM_ALL.bin";
        }
        return context.getAssets().open(str2);
    }
}
