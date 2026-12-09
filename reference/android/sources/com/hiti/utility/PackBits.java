package com.hiti.utility;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import com.hiti.bitmapmanager.BitmapMonitor;
import com.hiti.bitmapmanager.BitmapMonitorResult;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;

/* loaded from: classes.dex */
public class PackBits {
    public byte[] decompress(byte[] bArr, int i) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        int i2 = 0;
        int i3 = 0;
        while (i2 < i) {
            int i4 = i3 + 1;
            int i5 = bArr[i3];
            if (i5 >= 0 && i5 <= 127) {
                int i6 = i5 + 1;
                i2 += i6;
                int i7 = 0;
                while (i7 < i6) {
                    byteArrayOutputStream.write(bArr[i4]);
                    i7++;
                    i4++;
                }
            } else if (i5 >= -127 && i5 <= -1) {
                int i8 = i4 + 1;
                byte b = bArr[i4];
                int i9 = (-i5) + 1;
                i2 += i9;
                for (int i10 = 0; i10 < i9; i10++) {
                    byteArrayOutputStream.write(b);
                }
                i3 = i8;
            }
            i3 = i4;
        }
        return byteArrayOutputStream.toByteArray();
    }

    private int findNextDuplicate(byte[] bArr, int i) {
        if (i >= bArr.length) {
            return -1;
        }
        byte b = bArr[i];
        int i2 = i + 1;
        while (i2 < bArr.length) {
            byte b2 = bArr[i2];
            if (b2 == b) {
                return i2 - 1;
            }
            i2++;
            b = b2;
        }
        return -1;
    }

    private int findRunLength(byte[] bArr, int i) {
        byte b = bArr[i];
        int i2 = i + 1;
        int i3 = i2;
        while (i3 < bArr.length && i3 < i2 + 128 && bArr[i3] == b) {
            i3++;
        }
        return i3 - i;
    }

    public byte[] compress(byte[] bArr) throws IOException {
        int findRunLength;
        int i;
        int findNextDuplicate;
        MyByteArrayOutputStream myByteArrayOutputStream = new MyByteArrayOutputStream(bArr.length * 2);
        int i2 = 0;
        while (i2 < bArr.length) {
            int findNextDuplicate2 = findNextDuplicate(bArr, i2);
            if (findNextDuplicate2 == i2) {
                int min = Math.min(findRunLength(bArr, findNextDuplicate2), 128);
                myByteArrayOutputStream.write(-(min - 1));
                myByteArrayOutputStream.write(bArr[i2]);
                i2 += min;
            } else {
                int i3 = findNextDuplicate2 - i2;
                if (findNextDuplicate2 > 0 && (findRunLength = findRunLength(bArr, findNextDuplicate2)) < 3 && (findNextDuplicate = findNextDuplicate(bArr, (i = i2 + i3 + findRunLength))) != i) {
                    i3 = findNextDuplicate - i2;
                    findNextDuplicate2 = findNextDuplicate;
                }
                if (findNextDuplicate2 < 0) {
                    i3 = bArr.length - i2;
                }
                int min2 = Math.min(i3, 128);
                myByteArrayOutputStream.write(min2 - 1);
                for (int i4 = 0; i4 < min2; i4++) {
                    myByteArrayOutputStream.write(bArr[i2]);
                    i2++;
                }
            }
        }
        byte[] byteArray = myByteArrayOutputStream.toByteArray();
        try {
            myByteArrayOutputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return byteArray;
    }

    /* loaded from: classes.dex */
    public class MyByteArrayOutputStream extends OutputStream {
        private final byte[] bytes;
        private int count = 0;

        public MyByteArrayOutputStream(int i) {
            this.bytes = new byte[i];
        }

        @Override // java.io.OutputStream
        public void write(int i) throws IOException {
            int i2 = this.count;
            byte[] bArr = this.bytes;
            if (i2 >= bArr.length) {
                throw new IOException("Write exceeded expected length (" + this.count + ", " + this.bytes.length + ")");
            }
            bArr[i2] = (byte) i;
            this.count = i2 + 1;
        }

        public byte[] toByteArray() {
            int i = this.count;
            byte[] bArr = this.bytes;
            if (i >= bArr.length) {
                return bArr;
            }
            byte[] bArr2 = new byte[i];
            System.arraycopy(bArr, 0, bArr2, 0, i);
            return bArr2;
        }

        public int getBytesWritten() {
            return this.count;
        }
    }

    public byte[] GetPackBitsMask(Bitmap bitmap) {
        BitmapMonitorResult CreateBitmap = BitmapMonitor.CreateBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.ALPHA_8);
        byte[] bArr = null;
        if (!CreateBitmap.IsSuccess()) {
            return null;
        }
        Bitmap GetBitmap = CreateBitmap.GetBitmap();
        new Canvas(GetBitmap).drawBitmap(bitmap, 0.0f, 0.0f, (Paint) null);
        int width = bitmap.getWidth() * bitmap.getHeight();
        ByteBuffer allocate = ByteBuffer.allocate(width);
        GetBitmap.copyPixelsToBuffer(allocate);
        GetBitmap.recycle();
        byte[] bArr2 = new byte[width];
        allocate.position(0);
        allocate.get(bArr2);
        try {
            byte[] compress = compress(bArr2);
            bArr = new byte[compress.length + 4];
            bArr[0] = (byte) (width >> 24);
            bArr[1] = (byte) (width >> 16);
            bArr[2] = (byte) (width >> 8);
            bArr[3] = (byte) (width & 255);
            System.arraycopy(compress, 0, bArr, 4, compress.length);
        } catch (IOException e) {
            e.printStackTrace();
        }
        allocate.clear();
        return bArr;
    }

    public byte[] GetMaskFromPackBitsMask(byte[] bArr, int i) {
        return decompress(bArr, i);
    }
}
