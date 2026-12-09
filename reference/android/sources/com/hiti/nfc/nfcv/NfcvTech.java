package com.hiti.nfc.nfcv;

import android.content.Intent;
import android.nfc.FormatException;
import android.nfc.NdefMessage;
import android.nfc.Tag;
import com.hiti.nfc.ByteUtility;
import com.hiti.nfc.Nfc;
import io.netty.internal.tcnative.CertificateRequestedCallback;
import java.io.IOException;
import java.util.Arrays;

/* loaded from: classes.dex */
public class NfcvTech extends Nfc {
    private static final boolean localLOG = false;
    private static final String tag = "NfcvTech";
    byte[] mNfcFooter;
    byte[] mNfcHeader;
    NfcTagInfo tagInfo;

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes.dex */
    public class NfcTagInfo {
        String AFI;
        String DSFID;
        int blockNumber;
        Tag nfcTag;
        int oneBlockSize;

        NfcTagInfo() {
        }
    }

    public NfcvTech(Intent intent) {
        super(intent);
        this.tagInfo = null;
        this.mNfcHeader = new byte[]{-31, CertificateRequestedCallback.TLS_CT_ECDSA_SIGN, 32, 1, 3, 0};
        this.mNfcFooter = new byte[]{0, -2};
        NfcTagInfo nfcTagInfo = new NfcTagInfo();
        this.tagInfo = nfcTagInfo;
        nfcTagInfo.nfcTag = this.tagData.nfcTag;
    }

    @Override // com.hiti.nfc.Nfc
    protected NdefMessage InternalReadNFC() {
        NdefMessage InternalReadNFC = super.InternalReadNFC();
        if (InternalReadNFC != null) {
            return InternalReadNFC;
        }
        byte[] bArr = null;
        try {
            NfcTagInfo nfcvInfo = NfcVCommand.getNfcvInfo(this.tagInfo);
            this.tagInfo = nfcvInfo;
            byte[] readNFCData = NfcVCommand.readNFCData(nfcvInfo, 5, 1);
            if (readNFCData[0] != 0) {
                bArr = NfcVCommand.readNFCData(this.tagInfo, 6, ByteUtility.byte2Int(readNFCData));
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
            this.tagInfo = NfcVCommand.getNfcvInfo(this.tagInfo);
            byte[] byteArray = ndefMessage.toByteArray();
            byte[] bArr = this.mNfcHeader;
            int length = bArr.length + byteArray.length + this.mNfcFooter.length;
            byte[] bArr2 = new byte[length];
            System.arraycopy(bArr, 0, bArr2, 0, bArr.length);
            System.arraycopy(byteArray, 0, bArr2, this.mNfcHeader.length, byteArray.length);
            byte[] bArr3 = this.mNfcFooter;
            System.arraycopy(bArr3, 0, bArr2, this.mNfcHeader.length + byteArray.length, bArr3.length);
            bArr2[5] = (byte) byteArray.length;
            byte[] bArr4 = new byte[this.tagInfo.blockNumber * this.tagInfo.oneBlockSize];
            Arrays.fill(bArr4, (byte) 0);
            System.arraycopy(bArr2, 0, bArr4, 0, length);
            NfcVCommand.writeNFCData(this.tagInfo, 0, bArr4);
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
