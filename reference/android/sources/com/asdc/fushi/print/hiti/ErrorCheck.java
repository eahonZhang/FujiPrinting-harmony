package com.asdc.fushi.print.hiti;

import android.content.Context;
import com.asdc.fushi.R;
import com.hiti.printerprotocol.utility.ErrorMSG;

/* loaded from: classes.dex */
public class ErrorCheck {

    /* renamed from: com.asdc.fushi.print.hiti.ErrorCheck$1, reason: invalid class name */
    /* loaded from: classes.dex */
    static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$hiti$printerprotocol$utility$ErrorMSG;

        static {
            int[] iArr = new int[ErrorMSG.values().length];
            $SwitchMap$com$hiti$printerprotocol$utility$ErrorMSG = iArr;
            try {
                iArr[ErrorMSG.ERROR_BUSY_INITIAL_1001.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$utility$ErrorMSG[ErrorMSG.ERROR_PRINT_BUSY_1002.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$utility$ErrorMSG[ErrorMSG.ERROR_SIZE_NOT_MATCH_1004.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$utility$ErrorMSG[ErrorMSG.ERROR_FIND_NO_STORAGEID_1005.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$utility$ErrorMSG[ErrorMSG.ERROR_FIND_NO_STORAGEID_1006.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$utility$ErrorMSG[ErrorMSG.ERROR_MODEL_1007.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$utility$ErrorMSG[ErrorMSG.NEED_COVER_OPEN_FOR_EJECT_JAM_1008.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$utility$ErrorMSG[ErrorMSG.NEED_COVER_OPEN_FOR_CLEAN_MODE_1009.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$utility$ErrorMSG[ErrorMSG.PHOTO_OVER_MAX_SIZE_1010.ordinal()] = 9;
            } catch (NoSuchFieldError unused9) {
            }
        }
    }

    public static String getMessage(Context context, String str) {
        if (str == null) {
            return str;
        }
        try {
            switch (AnonymousClass1.$SwitchMap$com$hiti$printerprotocol$utility$ErrorMSG[ErrorMSG.valueOf(str).ordinal()]) {
                case 1:
                    return context.getString(R.string.ERROR_BUSY_INITIAL);
                case 2:
                    return context.getString(R.string.PRINT_BUSY);
                case 3:
                    String[] split = str.split(":");
                    if (split.length != 3) {
                        return str;
                    }
                    String[] split2 = context.getString(R.string.SIZE_NOT_MATCH).split(":");
                    StringBuilder sb = new StringBuilder(split2[0]);
                    sb.append("(");
                    sb.append(split[1]);
                    sb.append(")");
                    sb.append(split2[1]);
                    sb.append("(");
                    sb.append(split[2]);
                    sb.append(")");
                    if (split2.length == 3) {
                        sb.append(split2[2]);
                    }
                    return sb.toString();
                case 4:
                    return context.getString(R.string.ERROR_FIND_NO_STORAGEID);
                case 5:
                    return context.getString(R.string.STORAGE_ACCESS_DENIED);
                case 6:
                    return context.getString(R.string.ERROR_MODEL);
                case 7:
                    return context.getString(R.string.CLEAN_ERROR_COVER_NOT_OPEN);
                case 8:
                    return context.getString(R.string.CLEAN_ERROR_COVER_NOT_OPEN);
                case 9:
                    return context.getString(R.string.SIZE_OVER_10);
                default:
                    return str;
            }
        } catch (IllegalArgumentException unused) {
            return str;
        }
    }
}
