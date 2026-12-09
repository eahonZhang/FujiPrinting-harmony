package com.hiti.utility;

import android.util.Log;
import java.util.Arrays;
import kotlin.UByte;

/* loaded from: classes.dex */
public class ByteConvertUtility {
    public static byte CheckBit(byte b, byte b2) {
        return (byte) (b & b2);
    }

    public static byte[] Short2Byte(int i) {
        return new byte[]{(byte) ((i >> 8) & 255), (byte) (i & 255)};
    }

    public static int ByteToInt(byte[] bArr, int i, int i2) {
        int i3 = 0;
        for (int i4 = 0; i4 < i2; i4++) {
            i3 |= (bArr[i4 + i] & 255) << (24 - (i4 * 8));
        }
        return i3;
    }

    public static byte[] IntToByte(int i) {
        byte[] bArr = new byte[4];
        for (int i2 = 0; i2 < 4; i2++) {
            bArr[i2] = (byte) ((i >> (24 - (i2 * 8))) & 255);
        }
        return bArr;
    }

    public static long ByteToLong(byte[] bArr, int i, int i2) {
        long j = 0;
        for (int i3 = 0; i3 < i2; i3++) {
            j |= (bArr[i3 + i] & UByte.MAX_VALUE) << (24 - (i3 * 8));
        }
        return j;
    }

    public static int String10ToInt16(String str) {
        byte[] bArr = new byte[4];
        int i = 0;
        while (i < str.length()) {
            int i2 = i + 2;
            String substring = str.substring(i, i2);
            Log.e("s", substring);
            bArr[i / 2] = (byte) (Integer.parseInt(substring, 16) & 255);
            i = i2;
        }
        return ByteToInt(bArr, 0, 4);
    }

    public static String ByteToString(byte[] bArr, int i, int i2) {
        char[] cArr = new char[i2];
        for (int i3 = 0; i3 < i2; i3++) {
            cArr[i3] = (char) bArr[i3];
        }
        return String.valueOf(cArr);
    }

    public static void EdienChange(byte[] bArr, int i, int i2, byte[] bArr2) {
        for (int i3 = 0; i3 < i2; i3++) {
            if (i3 % 2 == 0) {
                bArr2[i3] = bArr[i + i3 + 1];
            } else {
                bArr2[i3] = bArr[(i + i3) - 1];
            }
        }
    }

    public static short ByteToShort(byte[] bArr, int i, int i2) {
        short s = 0;
        for (int i3 = 0; i3 < i2; i3++) {
            s = (short) (s | (((short) (bArr[i3 + i] & UByte.MAX_VALUE)) << (8 - (i3 * 8))));
        }
        Log.e("ByteToInt", Integer.toHexString(s));
        return s;
    }

    public static int[] getDate(byte[] bArr) {
        if (bArr.length <= 32) {
            return null;
        }
        byte[] copyOfRange = Arrays.copyOfRange(bArr, 8, 32);
        int[] iArr = new int[6];
        for (int i = 0; i < 6; i++) {
            iArr[i] = ByteToInt(copyOfRange, i * 4, 4);
        }
        return iArr;
    }

    public static int getSize(byte[] bArr) {
        if (bArr.length <= 8) {
            return 0;
        }
        return ByteToInt(Arrays.copyOfRange(bArr, 4, 8), 0, 4);
    }
}
