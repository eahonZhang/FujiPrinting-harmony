package com.hiti.nfc;

import android.nfc.NdefMessage;
import android.nfc.NdefRecord;

/* loaded from: classes.dex */
public class DataParser {
    private static final boolean localLOG = false;
    private static final String tag = "DataParser";

    public static String getSSID(NdefMessage ndefMessage) {
        if (ndefMessage == null) {
            return null;
        }
        for (NdefRecord ndefRecord : ndefMessage.getRecords()) {
            String Ascii2string = ByteUtility.Ascii2string(ndefRecord.getType());
            String Ascii2string2 = ByteUtility.Ascii2string(ndefRecord.getPayload());
            if (Ascii2string.contains("application/")) {
                return Ascii2string2;
            }
        }
        return null;
    }

    public static String getAppName(NdefMessage ndefMessage) {
        if (ndefMessage == null) {
            return null;
        }
        for (NdefRecord ndefRecord : ndefMessage.getRecords()) {
            String Ascii2string = ByteUtility.Ascii2string(ndefRecord.getType());
            if (Ascii2string.contains("application/")) {
                return Ascii2string.replace("application/", "");
            }
        }
        return null;
    }

    public static String getPrinter(NdefMessage ndefMessage) {
        if (ndefMessage == null) {
            return null;
        }
        for (NdefRecord ndefRecord : ndefMessage.getRecords()) {
            String Ascii2string = ByteUtility.Ascii2string(ndefRecord.getType());
            if (Ascii2string.contains("printer/")) {
                return Ascii2string.replace("printer/", "");
            }
        }
        return null;
    }

    static String getUUID(byte[] bArr) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < bArr.length; i++) {
            sb.append(String.format("%02x", Byte.valueOf(bArr[i])));
            if (i < bArr.length - 1) {
                sb.append(":");
            }
        }
        return sb.toString();
    }

    static String getTechArray(String[] strArr) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < strArr.length; i++) {
            sb.append(strArr[i]);
            if (i < strArr.length - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }
}
