package com.asdc.fushi.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PaintFlagsDrawFilter;
import android.graphics.Rect;
import android.util.Log;
import androidx.core.view.InputDeviceCompat;
import androidx.core.view.ViewCompat;
import com.asdc.fushi.R;
import com.asdc.fushi.contans.AppFileManager;
import com.asdc.fushi.print.hiti.ImagePrepress;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.text.SimpleDateFormat;
import java.util.Locale;

/* loaded from: classes.dex */
public class WaterMaskUtil {
    private static ShareDataLocal local;
    private static WaterMaskUtil mWaterMaskUtil;
    private String TAG = "WaterMaskUtil";

    public static WaterMaskUtil getInstance(Context context) {
        if (mWaterMaskUtil == null) {
            mWaterMaskUtil = new WaterMaskUtil(context);
        }
        return mWaterMaskUtil;
    }

    private WaterMaskUtil(Context context) {
        local = ShareDataLocal.getInstance(context);
    }

    public byte[] getWaterMaskBitmapData(Context context, String str, String str2) {
        int i;
        String dateFormat = local.getDateFormat();
        int dateTextPosition = local.getDateTextPosition();
        int dateTextColor = local.getDateTextColor();
        String format = new SimpleDateFormat(dateFormat.replace("mm", "MM"), Locale.CHINESE).format(DateUtil.getFileDate(str2));
        if (dateTextColor == R.string.Black) {
            i = ViewCompat.MEASURED_STATE_MASK;
        } else if (dateTextColor == R.string.Orange) {
            i = Color.rgb(255, 165, 0);
        } else {
            i = dateTextColor == R.string.Yellow ? InputDeviceCompat.SOURCE_ANY : -1;
        }
        Bitmap file2Bitmap = file2Bitmap(str);
        if (dateTextPosition == R.string.bottom_left) {
            file2Bitmap = drawTextToLeftBottom(context, file2Bitmap, format, 104, i, 16, 16, 1.0d);
        } else if (dateTextPosition == R.string.bottom_right) {
            file2Bitmap = drawTextToRightBottom(context, file2Bitmap, format, 104, i, 16, 16, 1.0d);
        }
        if (file2Bitmap == null) {
            return null;
        }
        return Bitmap2Bytes(file2Bitmap);
    }

    public byte[] getWaterMaskBitmapData(Context context, Bitmap bitmap, String str) {
        String str2;
        int i;
        Bitmap drawTextToRightBottom;
        AppFileManager.getInstance().getBaseFilePath(context);
        String dateFormat = local.getDateFormat();
        int dateTextPosition = local.getDateTextPosition();
        int dateTextColor = local.getDateTextColor();
        String replace = dateFormat.replace("mm", "MM");
        int[] calculateWaterCoordinate = ImagePrepress.calculateWaterCoordinate(bitmap);
        double calculateWaterScale = ImagePrepress.calculateWaterScale(bitmap);
        try {
            str2 = new SimpleDateFormat(replace, Locale.CHINESE).format(DateUtil.getFileDate(str));
        } catch (Exception e) {
            e.printStackTrace();
            str2 = "";
        }
        if (dateTextColor == R.string.Black) {
            i = ViewCompat.MEASURED_STATE_MASK;
        } else if (dateTextColor == R.string.Orange) {
            i = Color.rgb(255, 165, 0);
        } else {
            i = dateTextColor == R.string.Yellow ? InputDeviceCompat.SOURCE_ANY : -1;
        }
        if (dateTextPosition == R.string.bottom_left) {
            drawTextToRightBottom = drawTextToLeftBottom(context, bitmap, str2, 42, i, calculateWaterCoordinate[0], calculateWaterCoordinate[1], calculateWaterScale);
        } else {
            drawTextToRightBottom = dateTextPosition == R.string.bottom_right ? drawTextToRightBottom(context, bitmap, str2, 42, i, calculateWaterCoordinate[0], calculateWaterCoordinate[1], calculateWaterScale) : null;
        }
        if (drawTextToRightBottom == null) {
            return null;
        }
        return Bitmap2Bytes(drawTextToRightBottom);
    }

    public Bitmap getWaterMaskBitmapData2(Context context, Bitmap bitmap, String str, double d) {
        String str2;
        int i;
        Bitmap drawTextToRightBottom;
        AppFileManager.getInstance().getBaseFilePath(context);
        String dateFormat = local.getDateFormat();
        int dateTextPosition = local.getDateTextPosition();
        int dateTextColor = local.getDateTextColor();
        String replace = dateFormat.replace("mm", "MM");
        int[] calculateWaterCoordinate = ImagePrepress.calculateWaterCoordinate(bitmap);
        try {
            str2 = new SimpleDateFormat(replace, Locale.CHINESE).format(DateUtil.getFileDate(str));
        } catch (Exception e) {
            e.printStackTrace();
            str2 = "";
        }
        if (dateTextColor == R.string.Black) {
            i = ViewCompat.MEASURED_STATE_MASK;
        } else if (dateTextColor == R.string.Orange) {
            i = Color.rgb(255, 165, 0);
        } else {
            i = dateTextColor == R.string.Yellow ? InputDeviceCompat.SOURCE_ANY : -1;
        }
        if (dateTextPosition == R.string.bottom_left) {
            drawTextToRightBottom = drawTextToLeftBottom(context, bitmap, str2, 42, i, calculateWaterCoordinate[0], calculateWaterCoordinate[1], d);
        } else {
            drawTextToRightBottom = dateTextPosition == R.string.bottom_right ? drawTextToRightBottom(context, bitmap, str2, 42, i, calculateWaterCoordinate[0], calculateWaterCoordinate[1], d) : null;
        }
        if (drawTextToRightBottom == null) {
            return null;
        }
        return drawTextToRightBottom;
    }

    public Bitmap getWaterMaskBitmapData3(Context context, Bitmap bitmap, String str) {
        String str2;
        int i;
        Bitmap drawTextToLeftBottom;
        AppFileManager.getInstance().getBaseFilePath(context);
        String dateFormat = local.getDateFormat();
        int dateTextPosition = local.getDateTextPosition();
        int dateTextColor = local.getDateTextColor();
        String replace = dateFormat.replace("mm", "MM");
        int[] calculateWaterCoordinate = ImagePrepress.calculateWaterCoordinate(bitmap);
        double calculateWaterScale = ImagePrepress.calculateWaterScale(bitmap);
        try {
            str2 = new SimpleDateFormat(replace, Locale.CHINESE).format(DateUtil.getFileDate(str));
        } catch (Exception e) {
            e.printStackTrace();
            str2 = "";
        }
        if (dateTextColor == R.string.Black) {
            i = ViewCompat.MEASURED_STATE_MASK;
        } else if (dateTextColor == R.string.Orange) {
            i = Color.rgb(255, 165, 0);
        } else {
            i = dateTextColor == R.string.Yellow ? InputDeviceCompat.SOURCE_ANY : -1;
        }
        if (dateTextPosition == R.string.bottom_left) {
            drawTextToLeftBottom = drawTextToLeftBottom(context, bitmap, str2, 42, i, calculateWaterCoordinate[0], calculateWaterCoordinate[1], calculateWaterScale);
        } else if (dateTextPosition == R.string.bottom_right) {
            drawTextToLeftBottom = drawTextToRightBottom(context, bitmap, str2, 42, i, calculateWaterCoordinate[0], calculateWaterCoordinate[1], calculateWaterScale);
        } else {
            drawTextToLeftBottom = drawTextToLeftBottom(context, bitmap, str2, 42, i, calculateWaterCoordinate[0], calculateWaterCoordinate[1], calculateWaterScale);
        }
        if (drawTextToLeftBottom == null) {
            return null;
        }
        return drawTextToLeftBottom;
    }

    /* JADX WARN: Removed duplicated region for block: B:10:0x0066  */
    /* JADX WARN: Removed duplicated region for block: B:12:0x0097 A[ORIG_RETURN, RETURN] */
    /* JADX WARN: Removed duplicated region for block: B:14:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:15:0x0075  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public Bitmap getWaterMaskBitmapData4(Context context, Bitmap bitmap, String str) {
        String str2;
        int i;
        Bitmap drawTextToLeftBottom;
        String dateFormat = local.getDateFormat();
        int dateTextPosition = local.getDateTextPosition();
        int dateTextColor = local.getDateTextColor();
        String replace = dateFormat.replace("mm", "MM");
        int[] calculateWaterCoordinate2 = ImagePrepress.calculateWaterCoordinate2(bitmap);
        double calculateWaterScale = ImagePrepress.calculateWaterScale(bitmap);
        try {
            str2 = new SimpleDateFormat(replace, Locale.CHINESE).format(DateUtil.getFileDate(str));
        } catch (Exception e) {
            e.printStackTrace();
            str2 = "";
        }
        String str3 = str2;
        if (dateTextColor != R.string.Black) {
            if (dateTextColor == R.string.Orange) {
                i = Color.rgb(255, 165, 0);
            } else if (dateTextColor == R.string.Yellow) {
                i = InputDeviceCompat.SOURCE_ANY;
            }
            if (dateTextPosition != R.string.bottom_left) {
                drawTextToLeftBottom = drawTextToLeftBottom(context, bitmap, str3, 42, i, calculateWaterCoordinate2[0], calculateWaterCoordinate2[1], calculateWaterScale);
            } else if (dateTextPosition == R.string.bottom_right) {
                drawTextToLeftBottom = drawTextToRightBottom(context, bitmap, str3, 42, i, calculateWaterCoordinate2[0], calculateWaterCoordinate2[1], calculateWaterScale);
            } else {
                drawTextToLeftBottom = drawTextToLeftBottom(context, bitmap, str3, 42, i, calculateWaterCoordinate2[0], calculateWaterCoordinate2[1], calculateWaterScale);
            }
            if (drawTextToLeftBottom != null) {
                return null;
            }
            return drawTextToLeftBottom;
        }
        i = ViewCompat.MEASURED_STATE_MASK;
        if (dateTextPosition != R.string.bottom_left) {
        }
        if (drawTextToLeftBottom != null) {
        }
    }

    public Bitmap file2Bitmap(String str) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inPreferredConfig = Bitmap.Config.ARGB_8888;
        options.inPurgeable = true;
        options.inInputShareable = true;
        try {
            return BitmapFactory.decodeStream(new FileInputStream(str), null, options);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public byte[] Bitmap2Bytes(Bitmap bitmap) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream);
        return byteArrayOutputStream.toByteArray();
    }

    public Bitmap Bytes2Bitmap(byte[] bArr) {
        if (bArr.length != 0) {
            return BitmapFactory.decodeByteArray(bArr, 0, bArr.length);
        }
        return null;
    }

    public Bitmap createWaterMaskLeftTop(Context context, Bitmap bitmap, Bitmap bitmap2, int i, int i2) {
        return createWaterMaskBitmap(bitmap, bitmap2, dp2px(context, i), dp2px(context, i2));
    }

    private static Bitmap createWaterMaskBitmap(Bitmap bitmap, Bitmap bitmap2, int i, int i2) {
        if (bitmap == null) {
            return null;
        }
        Bitmap createBitmap = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        canvas.setDrawFilter(new PaintFlagsDrawFilter(0, 3));
        canvas.drawBitmap(bitmap, 0.0f, 0.0f, (Paint) null);
        canvas.drawBitmap(bitmap2, i, i2, (Paint) null);
        canvas.save();
        canvas.restore();
        return createBitmap;
    }

    public Bitmap createWaterMaskRightBottom(Context context, Bitmap bitmap, Bitmap bitmap2, int i, int i2) {
        return createWaterMaskBitmap(bitmap, bitmap2, (bitmap.getWidth() - bitmap2.getWidth()) - dp2px(context, i), (bitmap.getHeight() - bitmap2.getHeight()) - dp2px(context, i2));
    }

    public Bitmap createWaterMaskRightTop(Context context, Bitmap bitmap, Bitmap bitmap2, int i, int i2) {
        return createWaterMaskBitmap(bitmap, bitmap2, (bitmap.getWidth() - bitmap2.getWidth()) - dp2px(context, i), dp2px(context, i2));
    }

    public Bitmap createWaterMaskLeftBottom(Context context, Bitmap bitmap, Bitmap bitmap2, int i, int i2) {
        return createWaterMaskBitmap(bitmap, bitmap2, dp2px(context, i), (bitmap.getHeight() - bitmap2.getHeight()) - dp2px(context, i2));
    }

    public Bitmap createWaterMaskCenter(Bitmap bitmap, Bitmap bitmap2) {
        return createWaterMaskBitmap(bitmap, bitmap2, (bitmap.getWidth() - bitmap2.getWidth()) / 2, (bitmap.getHeight() - bitmap2.getHeight()) / 2);
    }

    public Bitmap drawTextToLeftTop(Context context, Bitmap bitmap, String str, int i, int i2, int i3, int i4) {
        Paint paint = new Paint(1);
        paint.setColor(i2);
        paint.setTextSize(dp2px(context, i));
        Rect rect = new Rect();
        paint.getTextBounds(str, 0, str.length(), rect);
        return drawTextToBitmap(context, bitmap, str, paint, rect, dp2px(context, i3), dp2px(context, i4) + rect.height());
    }

    public Bitmap drawTextToLeftBottom(Context context, Bitmap bitmap, String str, int i, int i2, int i3, int i4, double d) {
        double d2 = d < 1.0d ? d : 1.0d;
        Paint paint = new Paint(1);
        paint.setColor(i2);
        String str2 = this.TAG;
        StringBuilder sb = new StringBuilder("water text size is ");
        float f = i * ((float) d2);
        sb.append(f);
        Log.d(str2, sb.toString());
        paint.setTextSize(f);
        Rect rect = new Rect();
        paint.getTextBounds(str, 0, str.length(), rect);
        return drawTextToBitmap(context, bitmap, str, paint, rect, i3, bitmap.getHeight() - i4);
    }

    public Bitmap drawTextToRightBottom(Context context, Bitmap bitmap, String str, int i, int i2, int i3, int i4, double d) {
        double d2 = d < 1.0d ? d : 1.0d;
        Paint paint = new Paint(1);
        paint.setColor(i2);
        String str2 = this.TAG;
        StringBuilder sb = new StringBuilder("water text size is ");
        float f = i * ((float) d2);
        sb.append(f);
        Log.d(str2, sb.toString());
        paint.setTextSize(f);
        paint.setColor(i2);
        Rect rect = new Rect();
        paint.getTextBounds(str, 0, str.length(), rect);
        return drawTextToBitmap(context, bitmap, str, paint, rect, (bitmap.getWidth() - rect.width()) - i3, bitmap.getHeight() - i4);
    }

    public Bitmap drawTextToRightTop(Context context, Bitmap bitmap, String str, int i, int i2, int i3, int i4) {
        Paint paint = new Paint(1);
        paint.setColor(i2);
        paint.setTextSize(dp2px(context, i));
        Rect rect = new Rect();
        paint.getTextBounds(str, 0, str.length(), rect);
        return drawTextToBitmap(context, bitmap, str, paint, rect, (bitmap.getWidth() - rect.width()) - dp2px(context, i3), dp2px(context, i4) + rect.height());
    }

    public Bitmap drawTextToCenter(Context context, Bitmap bitmap, String str, int i, int i2) {
        Paint paint = new Paint(1);
        paint.setColor(i2);
        paint.setTextSize(dp2px(context, i));
        Rect rect = new Rect();
        paint.getTextBounds(str, 0, str.length(), rect);
        return drawTextToBitmap(context, bitmap, str, paint, rect, (bitmap.getWidth() - rect.width()) / 2, (bitmap.getHeight() + rect.height()) / 2);
    }

    private Bitmap drawTextToBitmap(Context context, Bitmap bitmap, String str, Paint paint, Rect rect, int i, int i2) {
        Bitmap.Config config = bitmap.getConfig();
        paint.setDither(true);
        paint.setFilterBitmap(true);
        if (config == null) {
            config = Bitmap.Config.ARGB_8888;
        }
        Bitmap copy = bitmap.copy(config, true);
        Canvas canvas = new Canvas(copy);
        canvas.setDrawFilter(new PaintFlagsDrawFilter(0, 3));
        canvas.drawText(str, i, i2, paint);
        return copy;
    }

    public Bitmap scaleWithWH(Bitmap bitmap, double d, double d2) {
        if (d == 0.0d || d2 == 0.0d || bitmap == null) {
            return bitmap;
        }
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        Matrix matrix = new Matrix();
        matrix.postScale((float) (d / width), (float) (d2 / height));
        return Bitmap.createBitmap(bitmap, 0, 0, width, height, matrix, true);
    }

    public int dp2px(Context context, float f) {
        return (int) ((f * context.getResources().getDisplayMetrics().density) + 0.5f);
    }
}
