package com.hiti.nfc.mifare;

import android.content.Intent;
import android.nfc.FormatException;
import android.nfc.NdefMessage;
import com.hiti.nfc.ByteUtility;
import com.hiti.nfc.Nfc;
import java.io.IOException;
import java.util.Arrays;

/* loaded from: classes.dex */
public class MifareUltraTech extends Nfc {
    private static final boolean localLOG = false;
    private static final String tag = "MifareUltraTech";
    byte[] mNfcFooter;
    byte[] mNfcHeader;

    public MifareUltraTech(Intent intent) {
        super(intent);
        this.mNfcHeader = new byte[]{52, 3, 0};
        this.mNfcFooter = new byte[]{0, -2};
    }

    @Override // com.hiti.nfc.Nfc
    protected NdefMessage InternalReadNFC() {
        NdefMessage InternalReadNFC = super.InternalReadNFC();
        if (InternalReadNFC != null) {
            return InternalReadNFC;
        }
        byte[] bArr = null;
        try {
            byte[] readNFCData = MifareCommand.readNFCData(this.tagData.nfcTag, 22, 1);
            if (readNFCData != null) {
                bArr = MifareCommand.readNFCData(this.tagData.nfcTag, 23, ByteUtility.byte2Int(readNFCData));
            }
        } catch (IOException unused) {
        }
        if (bArr == null) {
            return InternalReadNFC;
        }
        try {
            return new NdefMessage(bArr);
        } catch (FormatException e) {
            e.printStackTrace();
            return InternalReadNFC;
        }
    }

    @Override // com.hiti.nfc.Nfc
    protected int internalWriteNFC(NdefMessage ndefMessage) {
        try {
            byte[] byteArray = ndefMessage.toByteArray();
            byte[] bArr = this.mNfcHeader;
            int length = bArr.length + byteArray.length + this.mNfcFooter.length;
            byte[] bArr2 = new byte[length];
            System.arraycopy(bArr, 0, bArr2, 0, bArr.length);
            System.arraycopy(byteArray, 0, bArr2, this.mNfcHeader.length, byteArray.length);
            byte[] bArr3 = this.mNfcFooter;
            System.arraycopy(bArr3, 0, bArr2, this.mNfcHeader.length + byteArray.length, bArr3.length);
            bArr2[2] = (byte) byteArray.length;
            byte[] bArr4 = new byte[140];
            Arrays.fill(bArr4, (byte) 0);
            System.arraycopy(bArr2, 0, bArr4, 0, length);
            MifareCommand.writeNFCData(this.tagData.nfcTag, 20, bArr4);
            return 4;
        } catch (IOException e) {
            e.printStackTrace();
            return 4;
        } catch (InterruptedException e2) {
            e2.printStackTrace();
            return 4;
        }
    }
}
