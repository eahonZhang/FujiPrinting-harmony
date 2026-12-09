package com.hiti.printerprotocol.utility;

import android.graphics.Bitmap;
import java.lang.reflect.Array;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class SendPhotoInfo {
    ArrayList<String> mPrintPhotoBufferList;
    String mPrinterModel;
    boolean mbSelTexture = false;
    boolean mbDuplex = false;
    byte mbyMediaSize = -1;
    byte mbyPrintout = -1;
    byte mbyPrintQTY = -1;
    byte mbySharepen = -1;
    int miPaperType = 0;
    ArrayList<Bitmap> mBmpList = null;

    public SendPhotoInfo(String str) {
        this.mPrintPhotoBufferList = null;
        this.mPrinterModel = str;
        this.mPrintPhotoBufferList = new ArrayList<>();
    }

    public void SetPhotoFace(boolean z, byte b, byte b2) {
        this.mbSelTexture = z;
        this.mbyPrintQTY = b;
        this.mbySharepen = b2;
    }

    public void SetPhotoSize(byte b, byte b2, boolean z, int i) {
        this.mbyMediaSize = b;
        this.mbyPrintout = b2;
        this.mbDuplex = z;
        this.miPaperType = i;
    }

    public boolean GetTexture() {
        return this.mbSelTexture;
    }

    public boolean GetDuplex() {
        return this.mbDuplex;
    }

    public byte GetMediaSize() {
        return this.mbyMediaSize;
    }

    public byte GetPrintout() {
        return this.mbyPrintout;
    }

    public byte GetQuality() {
        return this.mbyPrintQTY;
    }

    public byte GetSharpen() {
        return this.mbySharepen;
    }

    public int GetPaperType() {
        return this.miPaperType;
    }

    public String GetPrinterModel() {
        return this.mPrinterModel;
    }

    public int GetNumber() {
        return this.mbDuplex ? this.miPaperType == 6 ? 4 : 2 : this.miPaperType == 6 ? 2 : 1;
    }

    private String[] AddPhotoToBuffer(ArrayList<String> arrayList, int i) {
        int GetNumber = GetNumber();
        if (GetNumber == 4) {
            String[][] strArr = (String[][]) Array.newInstance((Class<?>) String.class, 2, 2);
            for (int i2 = 0; i2 < 2; i2++) {
                for (int i3 = 0; i3 < 2; i3++) {
                    strArr[i2][i3] = arrayList.get(0);
                    arrayList.remove(0);
                }
            }
            for (int i4 = 0; i4 < 2; i4++) {
                for (int i5 = 0; i5 < 2; i5++) {
                    this.mPrintPhotoBufferList.add(strArr[i5][i4]);
                }
            }
        } else if (GetNumber == 2) {
            for (int i6 = 0; i6 < GetNumber; i6++) {
                this.mPrintPhotoBufferList.add(arrayList.get(0));
                arrayList.remove(0);
            }
        } else if (GetNumber == 1) {
            this.mPrintPhotoBufferList.add(arrayList.get(0));
            arrayList.remove(0);
        }
        return GetBuffer(GetNumber, i);
    }

    public void RemoveBuffer() {
        for (int i = 0; i < GetNumber(); i++) {
            this.mPrintPhotoBufferList.remove(0);
        }
    }

    public void Remove(int i) {
        for (int i2 = 0; i2 < i; i2++) {
            this.mPrintPhotoBufferList.remove(0);
        }
    }

    public boolean IsEmpty() {
        return this.mPrintPhotoBufferList.isEmpty();
    }

    public void Copy(String[] strArr, boolean z) {
        this.mPrintPhotoBufferList.clear();
        this.mBmpList = new ArrayList<>();
        for (String str : strArr) {
            this.mPrintPhotoBufferList.add(str);
        }
        this.mbDuplex = z;
    }

    public String[] GetBuffer() {
        int size = this.mPrintPhotoBufferList.size();
        String[] strArr = new String[size];
        for (int i = 0; i < size; i++) {
            strArr[i] = this.mPrintPhotoBufferList.get(i);
        }
        return strArr;
    }

    public String[] GetBuffer(int i, int i2) {
        int i3 = i2 * i;
        if (i > this.mPrintPhotoBufferList.size()) {
            return null;
        }
        String[] strArr = new String[i];
        int i4 = 0;
        int i5 = i3;
        while (i5 < i + i3) {
            strArr[i4] = this.mPrintPhotoBufferList.get(i5);
            i5++;
            i4++;
        }
        return strArr;
    }

    public void AddBitmap(Bitmap bitmap) {
        this.mBmpList.add(bitmap);
    }

    public Bitmap GetBitmap(int i) {
        if (i >= this.mBmpList.size()) {
            return null;
        }
        return this.mBmpList.get(i);
    }
}
