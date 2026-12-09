package com.hiti.printerprotocol.utility;

import android.content.Context;
import com.hiti.printerprotocol.WirelessType;
import com.hiti.utility.resource.ResourceId;
import io.netty.handler.codec.memcache.binary.BinaryMemcacheOpcodes;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class PrinterInfo {
    public static final int PRINTER_FRAME_TYPE_2x3 = 1;
    public static final int PRINTER_FRAME_TYPE_4x6 = 2;
    public static final int PRINTER_FRAME_TYPE_5x7 = 3;
    public static final int PRINTER_FRAME_TYPE_6x6 = 6;
    public static final int PRINTER_FRAME_TYPE_6x8 = 4;
    public static final int PRINTER_FRAME_TYPE_6x8_2up = 5;

    public static int AdjustPaperType(int i, boolean z) {
        if (!z) {
            return i;
        }
        if (i == 4) {
            return 5;
        }
        if (i == 6) {
            return 7;
        }
        if (i != 8) {
            return i;
        }
        return 9;
    }

    public static byte GetMediaSize(int i) {
        if (i == 1) {
            return (byte) 5;
        }
        if (i == 2) {
            return (byte) 1;
        }
        if (i != 3) {
            return (i == 4 || i == 6 || i == 8) ? (byte) 3 : (byte) -1;
        }
        return (byte) 2;
    }

    public static byte GetPrintLayout(int i) {
        if (i == 1) {
            return (byte) 5;
        }
        if (i == 2) {
            return (byte) 1;
        }
        if (i == 3) {
            return (byte) 2;
        }
        if (i != 4) {
            return i != 6 ? i != 8 ? (byte) -1 : (byte) 8 : BinaryMemcacheOpcodes.REPLACEQ;
        }
        return (byte) 3;
    }

    public static ArrayList<Byte> SetFrameType(String str) {
        ArrayList<Byte> arrayList = new ArrayList<>();
        if (str.equals(WirelessType.TYPE_P231) || str.equals(WirelessType.TYPE_P232)) {
            arrayList.add((byte) 1);
        } else if (str.equals(WirelessType.TYPE_P310W) || str.equals(WirelessType.TYPE_P461) || str.equals(WirelessType.TYPE_P462)) {
            arrayList.add((byte) 2);
        } else if (str.equals(WirelessType.TYPE_P520L) || str.equals(WirelessType.TYPE_P750L)) {
            arrayList.add((byte) 2);
            arrayList.add((byte) 3);
            arrayList.add((byte) 4);
        } else if (str.equals(WirelessType.TYPE_P530D)) {
            arrayList.add((byte) 5);
            arrayList.add((byte) 6);
            arrayList.add((byte) 4);
        }
        return arrayList;
    }

    public static int ChangeProductIDValueForServer(String str) {
        if (str.equals(WirelessType.TYPE_P232)) {
            return 2;
        }
        if (str.equals(WirelessType.TYPE_P520L)) {
            return 3;
        }
        if (str.equals(WirelessType.TYPE_P310W)) {
            return 4;
        }
        if (str.equals(WirelessType.TYPE_P750L)) {
            return 5;
        }
        if (str.equals(WirelessType.TYPE_P461)) {
            return 7;
        }
        if (str.equals(WirelessType.TYPE_P530D)) {
            return 8;
        }
        return str.equals(WirelessType.TYPE_P525L) ? 10 : 1;
    }

    public static String GetPrintoutItem(Context context, int i) {
        ResourceId resourceId = new ResourceId(context, ResourceId.Page.MobileUtility);
        if (i == 1) {
            return context.getString(resourceId.R_STRING_PRINT_OUT_2x3);
        }
        if (i == 2) {
            return context.getString(resourceId.R_STRING_PRINT_OUT_4x6);
        }
        if (i == 3) {
            return context.getString(resourceId.R_STRING_PRINT_OUT_5x7);
        }
        if (i != 4) {
            return i != 6 ? i != 8 ? "" : context.getString(resourceId.R_STRING_PRINT_OUT_6x6) : "4x6";
        }
        return context.getString(resourceId.R_STRING_PRINT_OUT_6x8);
    }

    public static String GetFrameName(Context context, byte b) {
        ResourceId resourceId = new ResourceId(context, ResourceId.Page.MobileUtility);
        switch (b) {
            case 1:
                return context.getString(resourceId.R_STRING_PRINT_OUT_2x3);
            case 2:
                return context.getString(resourceId.R_STRING_PRINT_OUT_4x6);
            case 3:
                return context.getString(resourceId.R_STRING_PRINT_OUT_5x7);
            case 4:
                return context.getString(resourceId.R_STRING_PRINT_OUT_6x8);
            case 5:
                return context.getString(resourceId.R_STRING_PRINT_OUT_6x8_2up);
            case 6:
                return context.getString(resourceId.R_STRING_PRINT_OUT_6x6);
            default:
                return "";
        }
    }

    public static int GetPaperTypeByName(String str) {
        if (str.equals("2x3")) {
            return 1;
        }
        if (str.equals("4x6")) {
            return 2;
        }
        if (str.equals("5x7")) {
            return 3;
        }
        if (str.equals("6x8")) {
            return 4;
        }
        if (str.equals("6x6")) {
            return 8;
        }
        return str.equals("6x8 2up") ? 6 : 0;
    }
}
