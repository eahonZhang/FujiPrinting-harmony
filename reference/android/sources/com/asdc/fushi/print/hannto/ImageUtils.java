package com.asdc.fushi.print.hannto;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.os.Build;
import android.util.Log;
import com.orhanobut.logger.Logger;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Paths;

/* loaded from: classes.dex */
public final class ImageUtils {
    private static final String JPEG_EXTENSION = ".jpg";
    private static final int MAX_COMPRESSION_QUALITY = 100;
    private static final int MIN_COMPRESSION_QUALITY = 20;
    private static final String TAG = "ImageUtils";

    private ImageUtils() {
        throw new AssertionError("不允许创建ImageUtils实例！");
    }

    public static Bitmap crop(Bitmap bitmap, int i, int i2) {
        if (bitmap == null) {
            throw new IllegalArgumentException("位图不能为空");
        }
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int i3 = height * i;
        int i4 = width * i2;
        if (i3 == i4) {
            return bitmap;
        }
        if (height > width) {
            if (i3 > i4) {
                int i5 = i4 / i;
                return Bitmap.createBitmap(bitmap, 0, (height - i5) / 2, width, i5);
            }
            int i6 = i3 / i2;
            return Bitmap.createBitmap(bitmap, (width - i6) / 2, 0, i6, height);
        }
        int i7 = width * i;
        int i8 = height * i2;
        if (i7 > i8) {
            int i9 = i8 / i;
            return Bitmap.createBitmap(bitmap, (width - i9) / 2, 0, i9, height);
        }
        int i10 = i7 / i2;
        return Bitmap.createBitmap(bitmap, 0, (height - i10) / 2, width, i10);
    }

    public static String save(Bitmap bitmap, String str) {
        if (bitmap == null || bitmap.isRecycled()) {
            Log.w(TAG, "尝试保存空位图或已回收的位图");
            return "";
        }
        if (str == null || str.isEmpty()) {
            throw new IllegalArgumentException("目录路径不能为空");
        }
        File file = new File(str);
        if (!file.exists() && !file.mkdirs()) {
            Log.e(TAG, "创建目录失败: " + str);
            return "";
        }
        File file2 = new File(file, System.currentTimeMillis() + JPEG_EXTENSION);
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(file2);
            try {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fileOutputStream);
                Log.d(TAG, "位图已保存至 " + file2.getAbsolutePath());
                String absolutePath = file2.getAbsolutePath();
                fileOutputStream.close();
                return absolutePath;
            } finally {
            }
        } catch (IOException e) {
            Log.e(TAG, "保存位图时出错", e);
            return "";
        }
    }

    public static Bitmap scaleImage(Bitmap bitmap, int i, int i2) {
        if (bitmap != null && !bitmap.isRecycled()) {
            try {
                int width = bitmap.getWidth();
                int height = bitmap.getHeight();
                if (width == i && height == i2) {
                    return bitmap;
                }
                Matrix matrix = new Matrix();
                matrix.postScale(i / width, i2 / height);
                Bitmap createBitmap = Bitmap.createBitmap(bitmap, 0, 0, width, height, matrix, true);
                if (createBitmap != null) {
                    return createBitmap;
                }
                Bitmap createBitmap2 = Bitmap.createBitmap(i, i2, bitmap.getConfig() != null ? bitmap.getConfig() : Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(createBitmap2);
                Paint paint = new Paint();
                paint.setFilterBitmap(true);
                paint.setAntiAlias(true);
                canvas.drawBitmap(bitmap, matrix, paint);
                return createBitmap2;
            } catch (Exception | OutOfMemoryError unused) {
            }
        }
        return null;
    }

    public static String compressAndGenImage(Bitmap bitmap, String str, int i) throws IOException {
        validateInputs(bitmap, i, str);
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream);
        int size = byteArrayOutputStream.size() / 1024;
        if (size <= i) {
            writeToFile(str, byteArrayOutputStream);
            return str;
        }
        int i2 = 20;
        int i3 = 100;
        while (i2 <= i3) {
            int i4 = (i2 + i3) / 2;
            byteArrayOutputStream.reset();
            bitmap.compress(Bitmap.CompressFormat.JPEG, i4, byteArrayOutputStream);
            int size2 = byteArrayOutputStream.size() / 1024;
            if (size2 > i) {
                i3 = i4 - 1;
            } else {
                i2 = i4 + 1;
            }
            size = size2;
        }
        if (i3 < 100) {
            byteArrayOutputStream.reset();
            bitmap.compress(Bitmap.CompressFormat.JPEG, i3, byteArrayOutputStream);
            size = byteArrayOutputStream.size() / 1024;
        }
        Logger.i("最终压缩结果: 质量=%d, 大小=%dKB", Integer.valueOf(i3), Integer.valueOf(size));
        writeToFile(str, byteArrayOutputStream);
        return str;
    }

    private static void validateInputs(Bitmap bitmap, int i, String str) throws IOException {
        if (bitmap == null || bitmap.isRecycled()) {
            throw new IllegalArgumentException("位图不能为空或已回收");
        }
        if (i <= 0) {
            throw new IllegalArgumentException("最大尺寸必须为正数");
        }
        File parentFile = new File(str).getParentFile();
        if (parentFile != null && !parentFile.exists() && !parentFile.mkdirs()) {
            throw new IOException("创建父目录失败");
        }
    }

    private static void writeToFile(String str, ByteArrayOutputStream byteArrayOutputStream) throws IOException {
        if (Build.VERSION.SDK_INT >= 26) {
            Files.write(Paths.get(str, new String[0]), byteArrayOutputStream.toByteArray(), new OpenOption[0]);
            return;
        }
        FileOutputStream fileOutputStream = new FileOutputStream(str);
        try {
            fileOutputStream.write(byteArrayOutputStream.toByteArray());
            fileOutputStream.close();
        } catch (Throwable th) {
            try {
                fileOutputStream.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }
}
