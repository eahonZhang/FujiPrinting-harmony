package com.hiti.nfc.mifare;

import android.nfc.Tag;
import android.nfc.tech.MifareUltralight;
import android.util.Log;
import java.io.IOException;
import java.util.Arrays;

/* loaded from: classes.dex */
public class MifareCommand {
    private static final boolean localLOG = false;
    private static final String tag = "MifareCommand";

    /* JADX INFO: Access modifiers changed from: package-private */
    public static byte[] readNFCData(Tag tag2, int i, int i2) throws IOException {
        MifareUltralight mifareUltralight;
        if (tag2 == null || (mifareUltralight = MifareUltralight.get(tag2)) == null) {
            return null;
        }
        int i3 = i / 4;
        int i4 = i % 4;
        int i5 = ((i + i2) - 1) / 4;
        int ceil = ((int) Math.ceil((i5 - i3) + 1)) * 4;
        byte[] bArr = new byte[ceil];
        try {
            try {
                mifareUltralight.connect();
                int i6 = 0;
                while (i3 <= i5) {
                    byte[] readPages = mifareUltralight.readPages(i3);
                    int i7 = ceil - i6;
                    if (i7 > readPages.length) {
                        i7 = readPages.length;
                    }
                    System.arraycopy(readPages, 0, bArr, i6, i7);
                    i6 += i7;
                    i3 += 4;
                }
                byte[] bArr2 = new byte[i2];
                System.arraycopy(bArr, i4, bArr2, 0, i2);
                return bArr2;
            } catch (IOException e) {
                Log.e(tag, "readNFCData(): IOException while writing MifareUltralightmessage...", e);
                throw e;
            }
        } finally {
            if (mifareUltralight.isConnected()) {
                mifareUltralight.close();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean writeNFCData(Tag tag2, int i, byte[] bArr) throws IOException, InterruptedException {
        MifareUltralight mifareUltralight;
        if (tag2 == null || i < 16 || bArr.length + i > 160 || (mifareUltralight = MifareUltralight.get(tag2)) == null) {
            return false;
        }
        int i2 = i / 4;
        int i3 = i % 4;
        int length = ((bArr.length + i) - 1) / 4;
        int length2 = ((i + bArr.length) - 1) % 4;
        try {
            try {
                try {
                    mifareUltralight.connect();
                    if (bArr.length % 4 != 0) {
                        byte[] bArr2 = new byte[((length - i2) + 1) * 4];
                        Arrays.fill(bArr2, (byte) 0);
                        System.arraycopy(bArr, 0, bArr2, i3, bArr.length);
                        bArr = bArr2;
                    }
                    for (int i4 = 0; i4 <= length - i2; i4++) {
                        byte[] bArr3 = new byte[4];
                        System.arraycopy(bArr, i4 * 4, bArr3, 0, 4);
                        writeOnePage(mifareUltralight, i4 + i2, bArr3);
                    }
                    mifareUltralight.close();
                } catch (IOException e) {
                    Log.e(tag, "IOException while closing MifareUltralight...", e);
                    mifareUltralight.close();
                }
            } catch (Throwable th) {
                try {
                    mifareUltralight.close();
                } catch (IOException e2) {
                    Log.e(tag, "IOException while closing MifareUltralight...", e2);
                }
                throw th;
            }
        } catch (IOException e3) {
            Log.e(tag, "IOException while closing MifareUltralight...", e3);
        }
        return true;
    }

    private static boolean writeOnePage(MifareUltralight mifareUltralight, int i, byte[] bArr) throws IOException, InterruptedException {
        if (mifareUltralight == null || bArr == null) {
            return false;
        }
        try {
            mifareUltralight.writePage(i, bArr);
            return true;
        } catch (IOException unused) {
            return true;
        }
    }
}
