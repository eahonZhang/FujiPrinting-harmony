package com.hiti.printerprotocol.utility;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.net.Uri;
import com.hiti.bitmapmanager.BitmapMonitor;
import com.hiti.bitmapmanager.BitmapMonitorResult;
import com.hiti.utility.LogManager;
import java.io.BufferedInputStream;
import java.io.FileNotFoundException;

/* loaded from: classes.dex */
public class MakePrintBitmap {
    LogManager LOG;
    String TAG;
    Context m_Context;
    int m_iCropLongLimit = 0;
    int m_iCropShortLimit = 0;

    public MakePrintBitmap(Context context) {
        this.LOG = null;
        this.TAG = null;
        this.m_Context = context;
        this.LOG = new LogManager(0);
        this.TAG = context.getClass().getSimpleName();
    }

    BitmapMonitorResult GetOutputBitmap(BitmapMonitorResult bitmapMonitorResult, int i, int i2) {
        if (bitmapMonitorResult == null) {
            return null;
        }
        Bitmap GetBitmap = bitmapMonitorResult.GetBitmap();
        if (GetBitmap.getWidth() < GetBitmap.getHeight()) {
            i2 = i;
            i = i2;
        }
        float width = (i - GetBitmap.getWidth()) / 2;
        float height = (i2 - GetBitmap.getHeight()) / 2;
        BitmapMonitorResult CreateBitmap = BitmapMonitor.CreateBitmap(i, i2, Bitmap.Config.ARGB_8888);
        if (!CreateBitmap.IsSuccess()) {
            GetBitmap.recycle();
            return CreateBitmap;
        }
        Bitmap GetBitmap2 = CreateBitmap.GetBitmap();
        GetBitmap2.eraseColor(-1);
        new Canvas(GetBitmap2).drawBitmap(GetBitmap, width, height, (Paint) null);
        GetBitmap.recycle();
        CreateBitmap.SetPixelWarning(0.0d, 0);
        return CreateBitmap;
    }

    /* JADX WARN: Code restructure failed: missing block: B:32:0x004e, code lost:
    
        r7 = r3;
        r3 = r0;
        r5 = r4;
        r4 = r5;
     */
    /* JADX WARN: Code restructure failed: missing block: B:35:0x004c, code lost:
    
        if (r4 > r5) goto L11;
     */
    /* JADX WARN: Code restructure failed: missing block: B:5:0x0042, code lost:
    
        if (r4 < r5) goto L11;
     */
    /* JADX WARN: Code restructure failed: missing block: B:6:0x0056, code lost:
    
        r7 = r3;
        r3 = r0;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    BitmapMonitorResult CropBitmap(String str, int i, int i2, int i3, int i4) {
        int i5;
        int i6;
        BitmapMonitorResult CreateCroppedBitmapNew;
        double GetScale;
        int i7 = i;
        int i8 = i2;
        int i9 = i3;
        int i10 = i4;
        Uri parse = Uri.parse("file://" + str);
        this.LOG.v(this.TAG, "CropBitmap " + str);
        if (BitmapMonitor.IsVertical(this.m_Context, parse)) {
            if (i7 > i8) {
                i8 = i7;
                i7 = i8;
            }
        } else if (i7 < i8) {
            i8 = i7;
            i7 = i8;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        int i11 = 0;
        try {
            BitmapMonitor.CreateBitmap(new BufferedInputStream(this.m_Context.getContentResolver().openInputStream(parse)), null, options, false);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        int i12 = options.outWidth;
        int i13 = options.outHeight;
        this.LOG.i(this.TAG, "mOriW: " + i12);
        this.LOG.i(this.TAG, "mOriH: " + i13);
        this.LOG.i(this.TAG, "mW: " + i6);
        this.LOG.i(this.TAG, "mH: " + i5);
        if (i6 == i12 && i5 == i13) {
            CreateCroppedBitmapNew = BitmapMonitor.CreateBitmap(str, true);
            GetScale = 0.0d;
        } else {
            CreateCroppedBitmapNew = BitmapMonitor.CreateCroppedBitmapNew(this.m_Context, parse, i6, i5);
            GetScale = CreateCroppedBitmapNew.GetScale();
            i11 = CreateCroppedBitmapNew.GetSampleSize();
        }
        this.LOG.i(this.TAG, "CropBitmap GetResult: " + CreateCroppedBitmapNew.GetResult());
        if (!CreateCroppedBitmapNew.IsSuccess()) {
            return CreateCroppedBitmapNew;
        }
        Bitmap GetBitmap = CreateCroppedBitmapNew.GetBitmap();
        if (BitmapMonitor.IsVertical(this.m_Context, parse) && i9 > i10) {
            int i14 = i10;
            i10 = i9;
            i9 = i14;
        }
        float width = (i9 - GetBitmap.getWidth()) / 2;
        float height = (i10 - GetBitmap.getHeight()) / 2;
        BitmapMonitorResult CreateBitmap = BitmapMonitor.CreateBitmap(i9, i10, Bitmap.Config.ARGB_8888);
        if (!CreateBitmap.IsSuccess()) {
            GetBitmap.recycle();
            return CreateBitmap;
        }
        Bitmap GetBitmap2 = CreateBitmap.GetBitmap();
        GetBitmap2.eraseColor(-1);
        new Canvas(GetBitmap2).drawBitmap(GetBitmap, width, height, (Paint) null);
        GetBitmap.recycle();
        CreateBitmap.SetPixelWarning(GetScale, i11);
        return CreateBitmap;
    }

    BitmapMonitorResult MakeOnePhoto(String str, int i, int i2, boolean z) {
        this.LOG.i(this.TAG, "MakeOnePhoto " + str);
        if (BitmapMonitor.IsVertical(this.m_Context, Uri.parse("file://" + str))) {
            z = false;
        }
        BitmapMonitorResult CropBitmap = CropBitmap(str, i, i2, i, i2);
        if (!CropBitmap.IsSuccess()) {
            return CropBitmap;
        }
        Bitmap GetBitmap = CropBitmap.GetBitmap();
        this.LOG.i(this.TAG, "crop iWidth: " + GetBitmap.getWidth());
        this.LOG.i(this.TAG, "crop iHeight: " + GetBitmap.getHeight());
        if (GetBitmap.getWidth() < GetBitmap.getHeight()) {
            Matrix matrix = new Matrix();
            matrix.postRotate(90.0f);
            Bitmap createBitmap = Bitmap.createBitmap(GetBitmap, 0, 0, GetBitmap.getWidth(), GetBitmap.getHeight(), matrix, true);
            GetBitmap.recycle();
            GetBitmap = createBitmap;
        }
        if (z) {
            Matrix matrix2 = new Matrix();
            matrix2.postRotate(180.0f);
            Bitmap createBitmap2 = Bitmap.createBitmap(GetBitmap, 0, 0, GetBitmap.getWidth(), GetBitmap.getHeight(), matrix2, true);
            GetBitmap.recycle();
            GetBitmap = createBitmap2;
        }
        CropBitmap.SetBitmap(GetBitmap);
        if (GetBitmap == null) {
            CropBitmap.SetResult(99);
        } else {
            CropBitmap.SetResult(0);
            this.LOG.i(this.TAG, "rotate iWidth: " + GetBitmap.getWidth());
            this.LOG.i(this.TAG, "rotate iHeight: " + GetBitmap.getHeight());
        }
        return CropBitmap;
    }

    private BitmapMonitorResult DrawTwoCanvas(BitmapMonitorResult bitmapMonitorResult, BitmapMonitorResult bitmapMonitorResult2, boolean z, int i, int i2) {
        if (bitmapMonitorResult.IsSuccess() && bitmapMonitorResult2.IsSuccess()) {
            Bitmap GetBitmap = bitmapMonitorResult.GetBitmap();
            Bitmap GetBitmap2 = bitmapMonitorResult2.GetBitmap();
            BitmapMonitorResult CreateBitmap = BitmapMonitor.CreateBitmap(i, i2, Bitmap.Config.ARGB_8888);
            if (!CreateBitmap.IsSuccess()) {
                GetBitmap.recycle();
                GetBitmap2.recycle();
                return CreateBitmap;
            }
            Bitmap GetBitmap3 = CreateBitmap.GetBitmap();
            GetBitmap3.eraseColor(-1);
            Canvas canvas = new Canvas(GetBitmap3);
            canvas.drawBitmap(GetBitmap, 0.0f, !z ? 0.0f : i2 - GetBitmap2.getHeight(), (Paint) null);
            canvas.drawBitmap(GetBitmap2, 0.0f, z ? 0.0f : i2 - GetBitmap2.getHeight(), (Paint) null);
            GetBitmap.recycle();
            GetBitmap2.recycle();
            return CreateBitmap;
        }
        BitmapMonitorResult bitmapMonitorResult3 = new BitmapMonitorResult();
        bitmapMonitorResult3.SetBitmap(null);
        bitmapMonitorResult3.SetResult(99);
        return bitmapMonitorResult3;
    }
}
