package com.hiti.bitmapmanager;

import android.app.ActivityManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.Rect;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Environment;
import android.util.Base64;
import android.util.Log;
import android.util.Pair;
import com.hiti.utility.FileUtility;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;

/* loaded from: classes.dex */
public class BitmapMonitor {
    private static final float LEGAL_PHOTO_RATIO = 5.0f;

    public static boolean IsHappenExifInterfaceOrientationVHChange(int i) {
        if (i == -1) {
            return false;
        }
        return i == 6 || i == 8;
    }

    public static BitmapMonitorResult Copy(Bitmap bitmap, Bitmap.Config config, boolean z) {
        Bitmap copy;
        BitmapMonitorResult bitmapMonitorResult = new BitmapMonitorResult();
        try {
            copy = bitmap.copy(config, z);
        } catch (Exception e) {
            bitmapMonitorResult.SetResult(100);
            e.printStackTrace();
        } catch (OutOfMemoryError e2) {
            bitmapMonitorResult.SetResult(99);
            e2.printStackTrace();
        }
        if (copy == null) {
            bitmapMonitorResult.SetResult(96);
            return bitmapMonitorResult;
        }
        if (copy.getWidth() <= 0 && copy.getHeight() <= 0) {
            bitmapMonitorResult.SetResult(98);
            return bitmapMonitorResult;
        }
        bitmapMonitorResult.SetBitmap(copy);
        bitmapMonitorResult.SetResult(0);
        return bitmapMonitorResult;
    }

    public static BitmapMonitorResult CreateBitmap(int i, int i2, Bitmap.Config config) {
        Bitmap createBitmap;
        BitmapMonitorResult bitmapMonitorResult = new BitmapMonitorResult();
        if (config == null) {
            config = Bitmap.Config.ARGB_8888;
        }
        try {
            createBitmap = Bitmap.createBitmap(i, i2, config);
        } catch (IllegalArgumentException e) {
            bitmapMonitorResult.SetResult(98);
            e.printStackTrace();
        } catch (Exception e2) {
            bitmapMonitorResult.SetResult(100);
            e2.printStackTrace();
        } catch (OutOfMemoryError e3) {
            bitmapMonitorResult.SetResult(99);
            e3.printStackTrace();
        }
        if (createBitmap == null) {
            bitmapMonitorResult.SetResult(96);
            return bitmapMonitorResult;
        }
        if (createBitmap.getWidth() <= 0 && createBitmap.getHeight() <= 0) {
            bitmapMonitorResult.SetResult(98);
            return bitmapMonitorResult;
        }
        bitmapMonitorResult.SetResult(0);
        bitmapMonitorResult.SetBitmap(createBitmap);
        return bitmapMonitorResult;
    }

    public static BitmapMonitorResult CreateBitmap(InputStream inputStream, boolean z) {
        Bitmap decodeStream;
        BitmapMonitorResult bitmapMonitorResult = new BitmapMonitorResult();
        if (inputStream == null) {
            bitmapMonitorResult.SetResult(97);
            return bitmapMonitorResult;
        }
        try {
            decodeStream = BitmapFactory.decodeStream(inputStream);
        } catch (Exception e) {
            bitmapMonitorResult.SetResult(100);
            e.printStackTrace();
        } catch (OutOfMemoryError e2) {
            bitmapMonitorResult.SetResult(99);
            e2.printStackTrace();
        }
        if (decodeStream == null) {
            bitmapMonitorResult.SetResult(96);
            return bitmapMonitorResult;
        }
        if (decodeStream.getWidth() <= 0 && decodeStream.getHeight() <= 0) {
            bitmapMonitorResult.SetResult(98);
            return bitmapMonitorResult;
        }
        if (z) {
            return ConvertToMutable(decodeStream);
        }
        bitmapMonitorResult.SetResult(0);
        bitmapMonitorResult.SetBitmap(decodeStream);
        return bitmapMonitorResult;
    }

    public static BitmapMonitorResult CreateBitmap(InputStream inputStream, Rect rect, BitmapFactory.Options options, boolean z) {
        Bitmap decodeStream;
        BitmapMonitorResult bitmapMonitorResult = new BitmapMonitorResult();
        if (inputStream == null) {
            bitmapMonitorResult.SetResult(97);
            return bitmapMonitorResult;
        }
        try {
            decodeStream = BitmapFactory.decodeStream(inputStream, rect, options);
        } catch (Exception e) {
            bitmapMonitorResult.SetResult(100);
            e.printStackTrace();
        } catch (OutOfMemoryError e2) {
            bitmapMonitorResult.SetResult(99);
            e2.printStackTrace();
        }
        if (options.inJustDecodeBounds) {
            bitmapMonitorResult.SetResult(0);
            return bitmapMonitorResult;
        }
        if (decodeStream == null) {
            bitmapMonitorResult.SetResult(96);
            return bitmapMonitorResult;
        }
        if (decodeStream.getWidth() <= 0 && decodeStream.getHeight() <= 0) {
            bitmapMonitorResult.SetResult(98);
            return bitmapMonitorResult;
        }
        if (z) {
            return ConvertToMutable(decodeStream);
        }
        bitmapMonitorResult.SetResult(0);
        bitmapMonitorResult.SetBitmap(decodeStream);
        return bitmapMonitorResult;
    }

    public static BitmapMonitorResult CreateBitmap(String str, boolean z) {
        Bitmap decodeFile;
        BitmapMonitorResult bitmapMonitorResult = new BitmapMonitorResult();
        if (!FileUtility.SDCardState()) {
            bitmapMonitorResult.SetResult(95);
            return bitmapMonitorResult;
        }
        if (!FileUtility.FileExist(str)) {
            bitmapMonitorResult.SetResult(97);
            return bitmapMonitorResult;
        }
        try {
            decodeFile = BitmapFactory.decodeFile(str);
        } catch (Exception e) {
            bitmapMonitorResult.SetResult(100);
            e.printStackTrace();
        } catch (OutOfMemoryError e2) {
            bitmapMonitorResult.SetResult(99);
            e2.printStackTrace();
        }
        if (decodeFile == null) {
            bitmapMonitorResult.SetResult(96);
            return bitmapMonitorResult;
        }
        if (decodeFile.getWidth() <= 0 && decodeFile.getHeight() <= 0) {
            bitmapMonitorResult.SetResult(98);
            return bitmapMonitorResult;
        }
        if (z) {
            return ConvertToMutable(decodeFile);
        }
        bitmapMonitorResult.SetResult(0);
        bitmapMonitorResult.SetBitmap(decodeFile);
        return bitmapMonitorResult;
    }

    public static BitmapMonitorResult CreateBitmap(Bitmap bitmap, int i, int i2, int i3, int i4, Matrix matrix, boolean z) {
        Bitmap createBitmap;
        BitmapMonitorResult bitmapMonitorResult = new BitmapMonitorResult();
        try {
            createBitmap = Bitmap.createBitmap(bitmap, i, i2, i3, i4, matrix, z);
        } catch (Exception e) {
            bitmapMonitorResult.SetResult(100);
            e.printStackTrace();
        } catch (OutOfMemoryError e2) {
            bitmapMonitorResult.SetResult(99);
            e2.printStackTrace();
        }
        if (createBitmap == null) {
            bitmapMonitorResult.SetResult(96);
            return bitmapMonitorResult;
        }
        if (createBitmap.getWidth() <= 0 && createBitmap.getHeight() <= 0) {
            bitmapMonitorResult.SetResult(98);
            return bitmapMonitorResult;
        }
        bitmapMonitorResult.SetResult(0);
        bitmapMonitorResult.SetBitmap(createBitmap);
        return bitmapMonitorResult;
    }

    public static BitmapMonitorResult CreateScaledBitmap(Bitmap bitmap, int i, int i2, boolean z) {
        Bitmap createScaledBitmap;
        BitmapMonitorResult bitmapMonitorResult = new BitmapMonitorResult();
        if (bitmap == null) {
            bitmapMonitorResult.SetResult(97);
            return bitmapMonitorResult;
        }
        if (i <= 0 && i2 <= 0) {
            bitmapMonitorResult.SetResult(98);
            return bitmapMonitorResult;
        }
        try {
            createScaledBitmap = Bitmap.createScaledBitmap(bitmap, i, i2, z);
        } catch (Exception e) {
            bitmapMonitorResult.SetResult(100);
            e.printStackTrace();
        } catch (OutOfMemoryError e2) {
            bitmapMonitorResult.SetResult(99);
            e2.printStackTrace();
        }
        if (createScaledBitmap == null) {
            bitmapMonitorResult.SetResult(96);
            return bitmapMonitorResult;
        }
        if (createScaledBitmap.getWidth() <= 0 && createScaledBitmap.getHeight() <= 0) {
            bitmapMonitorResult.SetResult(98);
            return bitmapMonitorResult;
        }
        bitmapMonitorResult.SetResult(0);
        bitmapMonitorResult.SetBitmap(createScaledBitmap);
        return bitmapMonitorResult;
    }

    public static void TrySystemGC() {
        System.gc();
    }

    private static int CalculateInSampleSize(int i, int i2, int i3, int i4) {
        int i5 = 1;
        if (i > 0 && i2 > 0) {
            while (true) {
                if (i2 > 0 && i / i5 <= i3 && i > 0 && i2 / i5 <= i4) {
                    break;
                }
                i5 *= 2;
            }
        }
        return i5;
    }

    public static BitmapMonitorResult ConvertToMutable(Bitmap bitmap) {
        BitmapMonitorResult bitmapMonitorResult = new BitmapMonitorResult();
        if (bitmap == null) {
            bitmapMonitorResult.SetResult(97);
            return bitmapMonitorResult;
        }
        try {
        } catch (FileNotFoundException e) {
            bitmapMonitorResult.SetResult(97);
            e.printStackTrace();
        } catch (IOException e2) {
            bitmapMonitorResult.SetResult(93);
            e2.printStackTrace();
        } catch (RuntimeException e3) {
            bitmapMonitorResult.SetResult(96);
            e3.printStackTrace();
        }
        if (!FileUtility.SDCardState()) {
            bitmapMonitorResult.SetResult(95);
            return bitmapMonitorResult;
        }
        File file = new File(Environment.getExternalStorageDirectory() + File.separator + "temp.tmp");
        RandomAccessFile randomAccessFile = new RandomAccessFile(file, "rw");
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        Bitmap.Config config = bitmap.getConfig();
        if (config == null) {
            config = Bitmap.Config.ARGB_8888;
        }
        FileChannel channel = randomAccessFile.getChannel();
        MappedByteBuffer map = channel.map(FileChannel.MapMode.READ_WRITE, 0L, bitmap.getRowBytes() * height);
        bitmap.copyPixelsToBuffer(map);
        bitmap.recycle();
        System.gc();
        bitmapMonitorResult = CreateBitmap(width, height, config);
        if (bitmapMonitorResult.IsSuccess()) {
            Bitmap GetBitmap = bitmapMonitorResult.GetBitmap();
            map.position(0);
            GetBitmap.copyPixelsFromBuffer(map);
        }
        channel.close();
        randomAccessFile.close();
        file.delete();
        return bitmapMonitorResult;
    }

    public static boolean BitmapExist(Context context, String str) {
        boolean FileExist = FileUtility.FileExist(str);
        if (!FileExist) {
            return FileExist;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        try {
            options.inJustDecodeBounds = true;
            CreateBitmap(new BufferedInputStream(context.getContentResolver().openInputStream(Uri.parse("file://" + str))), null, options, false);
            int i = options.outWidth;
            int i2 = options.outHeight;
            if (i <= 0 || i2 <= 0) {
                return false;
            }
            return FileExist;
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            return FileExist;
        }
    }

    public static BitmapMonitorResult GetBitmapFromFile(Context context, String str, boolean z) {
        Uri parse;
        BitmapMonitorResult bitmapMonitorResult = new BitmapMonitorResult();
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = false;
        if (!FileUtility.SDCardState()) {
            bitmapMonitorResult.SetResult(95);
            return bitmapMonitorResult;
        }
        if (!FileUtility.FileExist(str)) {
            bitmapMonitorResult.SetResult(97);
            return bitmapMonitorResult;
        }
        if (!str.contains("file://")) {
            parse = Uri.parse("file://" + str);
        } else {
            parse = Uri.parse(str);
        }
        try {
            return CreateBitmap(new BufferedInputStream(context.getContentResolver().openInputStream(parse)), null, options, z);
        } catch (FileNotFoundException e) {
            bitmapMonitorResult.SetResult(97);
            e.printStackTrace();
            return bitmapMonitorResult;
        }
    }

    public static BitmapMonitorResult IsLegalRatio(Context context, Uri uri) {
        BitmapMonitorResult bitmapMonitorResult = new BitmapMonitorResult();
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        if (!new File(uri.getPath()).exists()) {
            bitmapMonitorResult.SetResult(97);
            return bitmapMonitorResult;
        }
        try {
            BitmapFactory.decodeStream(new BufferedInputStream(context.getContentResolver().openInputStream(uri)), null, options);
            int i = options.outWidth;
            int i2 = options.outHeight;
            if (i <= 0 || i2 <= 0) {
                bitmapMonitorResult.SetResult(96);
                return bitmapMonitorResult;
            }
            if (i2 > i && i2 / i > LEGAL_PHOTO_RATIO) {
                bitmapMonitorResult.SetResult(94);
                return bitmapMonitorResult;
            }
            if (i > i2 && i / i2 > LEGAL_PHOTO_RATIO) {
                bitmapMonitorResult.SetResult(94);
                return bitmapMonitorResult;
            }
            bitmapMonitorResult.SetResult(0);
            return bitmapMonitorResult;
        } catch (FileNotFoundException e) {
            bitmapMonitorResult.SetResult(97);
            e.printStackTrace();
            return bitmapMonitorResult;
        }
    }

    public static BitmapMonitorResult DecodeImage(String str) {
        BitmapMonitorResult bitmapMonitorResult = new BitmapMonitorResult();
        if (str != null && !str.equals("")) {
            try {
                byte[] decode = Base64.decode(str, 0);
                Bitmap decodeByteArray = decode != null ? BitmapFactory.decodeByteArray(decode, 0, decode.length) : null;
                if (decodeByteArray == null) {
                    bitmapMonitorResult.SetResult(96);
                } else {
                    bitmapMonitorResult.SetResult(0);
                }
                bitmapMonitorResult.SetBitmap(decodeByteArray);
            } catch (IllegalArgumentException e) {
                bitmapMonitorResult.SetResult(96);
                e.printStackTrace();
            } catch (OutOfMemoryError e2) {
                bitmapMonitorResult.SetResult(99);
                e2.printStackTrace();
            }
        }
        return bitmapMonitorResult;
    }

    public static void ShowHeapSize(Context context) {
        ActivityManager activityManager = (ActivityManager) context.getSystemService("activity");
        activityManager.getMemoryClass();
        activityManager.getLargeMemoryClass();
    }

    public static boolean IsPhotoLowQuality(Context context, Uri uri, int i, int i2) {
        BitmapMonitorResult bitmapMonitorResult = new BitmapMonitorResult();
        BitmapFactory.Options options = new BitmapFactory.Options();
        try {
            options.inJustDecodeBounds = true;
            bitmapMonitorResult = CreateBitmap(new BufferedInputStream(context.getContentResolver().openInputStream(uri)), null, options, false);
            if (!bitmapMonitorResult.IsSuccess()) {
                return false;
            }
            int i3 = options.outWidth;
            int i4 = options.outHeight;
            double d = i;
            double d2 = i2;
            if (d2 > d) {
                d = d2;
            }
            double d3 = i3;
            double d4 = i4;
            if (d4 < d3) {
                d3 = d4;
            }
            return d / 2.0d > d3;
        } catch (FileNotFoundException e) {
            bitmapMonitorResult.SetResult(97);
            e.printStackTrace();
            return false;
        }
    }

    public static void CopyPixelsToFile(String str, Bitmap bitmap) {
        File file = new File(str);
        if (file.exists()) {
            file.delete();
        }
        File file2 = new File(str);
        try {
            ByteBuffer allocate = ByteBuffer.allocate(bitmap.getRowBytes() * bitmap.getHeight());
            bitmap.copyPixelsToBuffer(allocate);
            FileOutputStream fileOutputStream = new FileOutputStream(file2.getPath());
            fileOutputStream.write(allocate.array());
            fileOutputStream.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void CopyPixelsToFile(String str, byte[] bArr) {
        File file = new File(str);
        if (file.exists()) {
            file.delete();
        }
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(new File(str).getPath());
            fileOutputStream.write(bArr);
            fileOutputStream.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static int ResolveBitmapOrientation(Uri uri) {
        if (uri.getPath() == null) {
            return -1;
        }
        return ResolveBitmapOrientation(new File(uri.getPath()));
    }

    public static int ResolveBitmapOrientation(File file) {
        try {
            return new ExifInterface(file.getAbsolutePath()).getAttributeInt(androidx.exifinterface.media.ExifInterface.TAG_ORIENTATION, 1);
        } catch (IOException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public static BitmapMonitorResult GetExifOrientationBitmap(Bitmap bitmap, int i) {
        int i2;
        BitmapMonitorResult bitmapMonitorResult = new BitmapMonitorResult();
        if (i == 3) {
            i2 = 180;
        } else if (i == 6) {
            i2 = 90;
        } else {
            if (i != 8) {
                bitmapMonitorResult.SetBitmap(bitmap);
                bitmapMonitorResult.SetResult(0);
                return bitmapMonitorResult;
            }
            i2 = 270;
        }
        Matrix matrix = new Matrix();
        matrix.postRotate(i2);
        return CreateBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
    }

    public static boolean IsVertical(Context context, Uri uri) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        try {
            CreateBitmap(new BufferedInputStream(context.getContentResolver().openInputStream(uri)), null, options, false);
            int i = options.outWidth;
            int i2 = options.outHeight;
            if (IsHappenExifInterfaceOrientationVHChange(ResolveBitmapOrientation(uri))) {
                i2 = i;
                i = i2;
            }
            return i <= i2;
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            return true;
        }
    }

    public static BitmapMonitorResult CreateCroppedBitmap(Context context, Uri uri, int i, int i2) {
        double d;
        double d2;
        Bitmap GetBitmap;
        double d3;
        double d4;
        BitmapMonitorResult bitmapMonitorResult = new BitmapMonitorResult();
        BitmapFactory.Options options = new BitmapFactory.Options();
        int i3 = (int) (((i * 80.0f) / 100.0f) * 2.0f);
        int i4 = (int) (((i2 * 80.0f) / 100.0f) * 2.0f);
        if (!FileUtility.SDCardState()) {
            bitmapMonitorResult.SetResult(95);
            return bitmapMonitorResult;
        }
        if (i <= 0 && i2 <= 0) {
            bitmapMonitorResult.SetResult(98);
            return bitmapMonitorResult;
        }
        try {
            options.inJustDecodeBounds = true;
            bitmapMonitorResult = CreateBitmap(new BufferedInputStream(context.getContentResolver().openInputStream(uri)), null, options, false);
            if (!bitmapMonitorResult.IsSuccess()) {
                return bitmapMonitorResult;
            }
            bitmapMonitorResult.GetBitmap();
            int i5 = options.outWidth;
            int i6 = options.outHeight;
            int ResolveBitmapOrientation = ResolveBitmapOrientation(uri);
            if (IsHappenExifInterfaceOrientationVHChange(ResolveBitmapOrientation)) {
                i6 = i5;
                i5 = i6;
            }
            TrySystemGC();
            int CalculateInSampleSize = CalculateInSampleSize(i5, i6, i3, i4);
            options.inJustDecodeBounds = false;
            options.inSampleSize = CalculateInSampleSize;
            try {
                bitmapMonitorResult = CreateBitmap(new BufferedInputStream(context.getContentResolver().openInputStream(uri)), null, options, true);
                if (!bitmapMonitorResult.IsSuccess()) {
                    return bitmapMonitorResult;
                }
                if (ResolveBitmapOrientation != -1) {
                    BitmapMonitorResult GetExifOrientationBitmap = GetExifOrientationBitmap(bitmapMonitorResult.GetBitmap(), ResolveBitmapOrientation);
                    if (GetExifOrientationBitmap.IsSuccess() && bitmapMonitorResult.GetBitmap() != GetExifOrientationBitmap.GetBitmap()) {
                        bitmapMonitorResult.GetBitmap().recycle();
                        bitmapMonitorResult = GetExifOrientationBitmap;
                    }
                }
                Bitmap GetBitmap2 = bitmapMonitorResult.GetBitmap();
                int width = bitmapMonitorResult.GetBitmap().getWidth();
                int height = bitmapMonitorResult.GetBitmap().getHeight();
                if (width == i && height == i2) {
                    return bitmapMonitorResult;
                }
                double d5 = width;
                double d6 = i;
                double d7 = height;
                if (d5 > d7) {
                    d2 = i2;
                    d = d7;
                } else {
                    d = d5;
                    d2 = d6;
                }
                double d8 = d2 / d;
                int i7 = (int) (d5 * d8);
                int i8 = (int) (d7 * d8);
                BitmapMonitorResult CreateScaledBitmap = CreateScaledBitmap(GetBitmap2, i7, i8, true);
                CreateScaledBitmap.SetPixelWarning(d8, CalculateInSampleSize);
                if (!CreateScaledBitmap.IsSuccess() || GetBitmap2 == (GetBitmap = CreateScaledBitmap.GetBitmap())) {
                    return CreateScaledBitmap;
                }
                if (!GetBitmap2.isRecycled()) {
                    GetBitmap2.recycle();
                }
                double d9 = i7;
                if (Math.abs(d9 - d6) <= 1.0d) {
                    d4 = i8;
                    d3 = i2;
                } else {
                    d3 = d6;
                    d4 = d9;
                }
                if (d4 < d3) {
                    d8 = d3 / d4;
                    CreateScaledBitmap = CreateScaledBitmap(GetBitmap, (int) (d9 * d8), (int) (i8 * d8), true);
                }
                CreateScaledBitmap.SetPixelWarning(d8, CalculateInSampleSize);
                return CreateScaledBitmap;
            } catch (FileNotFoundException e) {
                bitmapMonitorResult.SetResult(97);
                e.printStackTrace();
                return bitmapMonitorResult;
            }
        } catch (FileNotFoundException e2) {
            bitmapMonitorResult.SetResult(97);
            e2.printStackTrace();
            return bitmapMonitorResult;
        }
    }

    public static BitmapMonitorResult CreateCroppedBitmapNew(Context context, Uri uri, int i, int i2) {
        int CalculateInSampleSize;
        BitmapMonitorResult bitmapMonitorResult = new BitmapMonitorResult();
        BitmapFactory.Options options = new BitmapFactory.Options();
        int i3 = (int) (((i * 80.0f) / 100.0f) * 2.0f);
        int i4 = (int) (((i2 * 80.0f) / 100.0f) * 2.0f);
        if (!FileUtility.SDCardState()) {
            bitmapMonitorResult.SetResult(95);
            return bitmapMonitorResult;
        }
        if (i <= 0 && i2 <= 0) {
            bitmapMonitorResult.SetResult(98);
            return bitmapMonitorResult;
        }
        try {
            options.inJustDecodeBounds = true;
            bitmapMonitorResult = CreateBitmap(new BufferedInputStream(context.getContentResolver().openInputStream(uri)), null, options, false);
            if (!bitmapMonitorResult.IsSuccess()) {
                return bitmapMonitorResult;
            }
            bitmapMonitorResult.GetBitmap();
            int i5 = options.outWidth;
            int i6 = options.outHeight;
            int ResolveBitmapOrientation = ResolveBitmapOrientation(uri);
            if (IsHappenExifInterfaceOrientationVHChange(ResolveBitmapOrientation) && i5 > i6) {
                i6 = i5;
                i5 = i6;
            }
            try {
                BufferedInputStream bufferedInputStream = new BufferedInputStream(context.getContentResolver().openInputStream(uri));
                TrySystemGC();
                options.inJustDecodeBounds = false;
                if (i5 == i && i6 == i2) {
                    options.inSampleSize = 1;
                    bitmapMonitorResult = CreateBitmap((InputStream) bufferedInputStream, true);
                    CalculateInSampleSize = 1;
                } else {
                    CalculateInSampleSize = CalculateInSampleSize(i5, i6, i3, i4);
                    options.inSampleSize = CalculateInSampleSize;
                    bitmapMonitorResult = CreateBitmap(bufferedInputStream, null, options, true);
                }
                if (!bitmapMonitorResult.IsSuccess()) {
                    return bitmapMonitorResult;
                }
                if (ResolveBitmapOrientation != -1) {
                    BitmapMonitorResult GetExifOrientationBitmap = GetExifOrientationBitmap(bitmapMonitorResult.GetBitmap(), ResolveBitmapOrientation);
                    if (GetExifOrientationBitmap.IsSuccess() && bitmapMonitorResult.GetBitmap() != GetExifOrientationBitmap.GetBitmap()) {
                        bitmapMonitorResult.GetBitmap().recycle();
                        bitmapMonitorResult = GetExifOrientationBitmap;
                    }
                }
                if (i5 == i && i6 == i2) {
                    bitmapMonitorResult.SetSampleSize(1);
                    bitmapMonitorResult.SetScale(1.0d);
                    return bitmapMonitorResult;
                }
                Bitmap GetBitmap = bitmapMonitorResult.GetBitmap();
                double width = bitmapMonitorResult.GetBitmap().getWidth();
                double d = i / width;
                double height = bitmapMonitorResult.GetBitmap().getHeight();
                double d2 = i2 / height;
                if (d2 > d) {
                    d = d2;
                }
                bitmapMonitorResult.SetPixelWarning(d, CalculateInSampleSize);
                if (d == 1.0d) {
                    return bitmapMonitorResult;
                }
                BitmapMonitorResult CreateScaledBitmap = CreateScaledBitmap(GetBitmap, (int) (width * d), (int) (height * d), true);
                if (!CreateScaledBitmap.IsSuccess()) {
                    return CreateScaledBitmap;
                }
                if (GetBitmap == CreateScaledBitmap.GetBitmap()) {
                    Log.i("Really!?", String.valueOf(d));
                    return CreateScaledBitmap;
                }
                if (!GetBitmap.isRecycled()) {
                    GetBitmap.recycle();
                }
                return CreateScaledBitmap;
            } catch (FileNotFoundException e) {
                bitmapMonitorResult.SetResult(97);
                e.printStackTrace();
                return bitmapMonitorResult;
            }
        } catch (FileNotFoundException e2) {
            bitmapMonitorResult.SetResult(97);
            e2.printStackTrace();
            return bitmapMonitorResult;
        }
    }

    private static BitmapMonitorResult DownSampleSize(String str, int i) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapMonitorResult bitmapMonitorResult = new BitmapMonitorResult();
        try {
            bitmapMonitorResult.SetBitmap(BitmapFactory.decodeFile(str, options));
            bitmapMonitorResult.SetResult(0);
            options.inSampleSize = (options.outWidth > options.outHeight ? options.outWidth : options.outHeight) / i;
        } catch (OutOfMemoryError e) {
            bitmapMonitorResult.SetResult(99);
            e.printStackTrace();
        }
        if (!bitmapMonitorResult.IsSuccess()) {
            return bitmapMonitorResult;
        }
        options.inJustDecodeBounds = false;
        TrySystemGC();
        try {
            bitmapMonitorResult.SetBitmap(BitmapFactory.decodeFile(str, options));
            bitmapMonitorResult.SetResult(0);
        } catch (OutOfMemoryError e2) {
            bitmapMonitorResult.SetResult(99);
            e2.printStackTrace();
            Log.i("BitmapDownSampleSize", "ERROR_OUT_OF_MEMORY");
        }
        return bitmapMonitorResult;
    }

    public static Pair<Integer, Integer> GetPhotoSides(Context context, Uri uri) {
        int i;
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        int i2 = 0;
        try {
            CreateBitmap(new BufferedInputStream(context.getContentResolver().openInputStream(uri)), null, options, false);
            i = options.outWidth;
        } catch (FileNotFoundException e) {
            e = e;
            i = 0;
        }
        try {
            i2 = options.outHeight;
        } catch (FileNotFoundException e2) {
            e = e2;
            e.printStackTrace();
            return Pair.create(Integer.valueOf(i), Integer.valueOf(i2));
        }
        return Pair.create(Integer.valueOf(i), Integer.valueOf(i2));
    }
}
