package com.asdc.fushi.print.hiti;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;
import android.widget.Toast;
import com.asdc.fushi.R;
import com.asdc.fushi.contans.AppFileManager;
import com.asdc.fushi.ffaipii.ffaipiiUtil;
import com.asdc.fushi.opencv.OpencvConvert;
import com.asdc.fushi.utils.CalcPositionUtil;
import com.asdc.fushi.utils.ImageUtils;
import com.asdc.fushi.utils.ToastUtil;
import com.asdc.fushi.utils.WaterMaskUtil;
import com.hiti.utility.FileUtility;
import java.io.File;
import java.io.FileInputStream;

/* loaded from: classes.dex */
public class ImagePrepress {
    private static String TAG = "ImagePrepress";
    private static int mHeight = 1818;
    private static int mWidth = 1212;

    public static byte[] creatStandardImage(Activity activity, String str, String str2, boolean z, int i) {
        Bitmap combineTwoBitmap;
        String str3 = str;
        String str4 = AppFileManager.getInstance().getPrintFilePath(activity) + "cache";
        File file = new File(str4);
        if (!file.exists() && !file.mkdirs()) {
            return null;
        }
        if (i == 1) {
            Bitmap bitmapByFile = ImageUtils.getBitmapByFile(new File(str3));
            if (bitmapByFile == null) {
                Toast.makeText(activity, R.string.toast31, 0).show();
                return null;
            }
            if (bitmapByFile.getWidth() > bitmapByFile.getHeight()) {
                combineTwoBitmap = ImageUtils.combineTwoBitmap(1818, 1280, (1818 - bitmapByFile.getWidth()) / 2, (1280 - bitmapByFile.getHeight()) / 2, bitmapByFile);
            } else {
                combineTwoBitmap = ImageUtils.combineTwoBitmap(1280, 1818, (1280 - bitmapByFile.getWidth()) / 2, (1818 - bitmapByFile.getHeight()) / 2, bitmapByFile);
            }
        } else if (i == 2) {
            combineTwoBitmap = ImageUtils.getBitmapByFile(new File(str3));
            if (combineTwoBitmap == null) {
                Toast.makeText(activity, R.string.toast31, 0).show();
                return null;
            }
        } else if (i == 3) {
            String str5 = str4 + File.separator + str3.substring(str3.lastIndexOf("/") + 1);
            double uniformScaleForAll = OpencvConvert.uniformScaleForAll(str3, str5);
            if (uniformScaleForAll < 0.0d) {
                Toast.makeText(activity, R.string.toast30, 0).show();
                Log.d(TAG, "uniformScale failed, path is " + str3);
            } else if (uniformScaleForAll == 0.0d) {
                Log.d(TAG, "uniformScale didnot need, path is " + str3);
            } else {
                str3 = str5;
            }
            Bitmap bitmapByFile2 = ImageUtils.getBitmapByFile(new File(str3));
            if (bitmapByFile2 == null) {
                Toast.makeText(activity, R.string.toast31, 0).show();
                return null;
            }
            if (bitmapByFile2.getWidth() > bitmapByFile2.getHeight()) {
                combineTwoBitmap = ImageUtils.combineTwoBitmap(1818, 1280, (1818 - bitmapByFile2.getWidth()) / 2, (1280 - bitmapByFile2.getHeight()) / 2, bitmapByFile2);
            } else {
                combineTwoBitmap = ImageUtils.combineTwoBitmap(1280, 1818, (1280 - bitmapByFile2.getWidth()) / 2, (1818 - bitmapByFile2.getHeight()) / 2, bitmapByFile2);
            }
        } else {
            String str6 = str4 + File.separator + str3.substring(str3.lastIndexOf("/") + 1);
            double uniformScaleForStandard = OpencvConvert.uniformScaleForStandard(str3, str6);
            if (uniformScaleForStandard < 0.0d) {
                Toast.makeText(activity, R.string.toast30, 0).show();
                Log.d(TAG, "uniformScale failed, path is " + str3);
            } else if (uniformScaleForStandard == 0.0d) {
                Log.d(TAG, "uniformScale didnot need, path is " + str3);
            } else {
                str3 = str6;
            }
            Bitmap bitmapByFile3 = ImageUtils.getBitmapByFile(new File(str3));
            if (bitmapByFile3 == null) {
                Toast.makeText(activity, R.string.toast31, 0).show();
                return null;
            }
            if (bitmapByFile3.getWidth() > bitmapByFile3.getHeight()) {
                combineTwoBitmap = ImageUtils.combineTwoBitmap(1818, 1280, (1818 - bitmapByFile3.getWidth()) / 2, (1280 - bitmapByFile3.getHeight()) / 2, bitmapByFile3);
            } else {
                combineTwoBitmap = ImageUtils.combineTwoBitmap(1280, 1818, (1280 - bitmapByFile3.getWidth()) / 2, (1818 - bitmapByFile3.getHeight()) / 2, bitmapByFile3);
            }
        }
        WaterMaskUtil waterMaskUtil = WaterMaskUtil.getInstance(activity);
        if (z && str2 != null && !str2.equals("")) {
            return waterMaskUtil.getWaterMaskBitmapData(activity, combineTwoBitmap, str2);
        }
        return waterMaskUtil.Bitmap2Bytes(combineTwoBitmap);
    }

    public static int[] calculateWaterCoordinate(Bitmap bitmap) {
        int i;
        int i2;
        int height = bitmap.getHeight();
        int width = bitmap.getWidth();
        double d = mHeight / mWidth;
        int i3 = 30;
        if (height >= width) {
            double d2 = height;
            double d3 = width;
            if (d2 / d3 > d) {
                i = (int) (((d2 - (d3 * d)) / 2.0d) + 30.0d);
            } else {
                i2 = (int) ((d3 - (d2 / d)) / 2.0d);
                i3 = i2 + 30;
                i = 30;
            }
        } else {
            double d4 = width;
            double d5 = height;
            if (d4 / d5 > d) {
                i2 = (int) ((d4 - (d5 * d)) / 2.0d);
                i3 = i2 + 30;
                i = 30;
            } else {
                i = ((int) ((d5 - (d4 / d)) / 2.0d)) + 30;
            }
        }
        return new int[]{i3 + 50, i + 50};
    }

    public static int[] calculateWaterCoordinate2(Bitmap bitmap) {
        int i;
        int i2;
        int i3;
        int height = bitmap.getHeight();
        int width = bitmap.getWidth();
        int i4 = 30;
        if (height >= width) {
            if (height / width > 1.0d) {
                i = (height - width) / 2;
                i3 = i + 30;
            } else {
                i2 = (width - height) / 2;
                i3 = 30;
                i4 = i2 + 30;
            }
        } else if (width / height > 1.0d) {
            i2 = (width - height) / 2;
            i3 = 30;
            i4 = i2 + 30;
        } else {
            i = (height - width) / 2;
            i3 = i + 30;
        }
        return new int[]{i4, i3};
    }

    public static double calculateWaterScale(Bitmap bitmap) {
        double d;
        double d2;
        int height = bitmap.getHeight();
        int width = bitmap.getWidth();
        int i = mHeight;
        int i2 = mWidth;
        double d3 = i / i2;
        if (height >= width) {
            d = height;
            d2 = width;
            if (d / d2 > d3) {
                if (width > i2) {
                    return 1.0d;
                }
                return d2 / i2;
            }
            if (height > i) {
                return 1.0d;
            }
            return d / i;
        }
        d = width;
        d2 = height;
        if (d / d2 > d3) {
            if (height > i2) {
                return 1.0d;
            }
            return d2 / i2;
        }
        if (width > i) {
            return 1.0d;
        }
        return d / i;
    }

    public static byte[] createByteImage(Context context, String str, String str2, boolean z) {
        Bitmap decodeFile = BitmapFactory.decodeFile(str);
        int height = decodeFile.getHeight();
        int width = decodeFile.getWidth();
        if (height > mHeight || width > mWidth) {
            ImageUtils.zoomProportionBitmap(decodeFile, 0);
        }
        Bitmap convertScalcL = CalcPositionUtil.convertScalcL(decodeFile);
        if (convertScalcL == null) {
            Toast.makeText(context, R.string.toast30, 0).show();
        } else {
            decodeFile = convertScalcL;
        }
        String str3 = AppFileManager.getInstance().getPrintFilePath(context) + File.separator + "test1end.jpg";
        File file = new File(str3);
        if (!file.exists()) {
            file.mkdir();
        }
        FileUtility.SaveBitmap(str3, decodeFile, Bitmap.CompressFormat.JPEG);
        WaterMaskUtil.getInstance(context);
        return null;
    }

    public static String createLocalBitmap(Context context, String str) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inPreferredConfig = Bitmap.Config.ARGB_8888;
        options.inPurgeable = true;
        options.inInputShareable = true;
        try {
            Bitmap convertScalcL = CalcPositionUtil.convertScalcL(BitmapFactory.decodeStream(new FileInputStream(str), null, options));
            if (convertScalcL == null) {
                Toast.makeText(context, R.string.toast30, 0).show();
            }
            String str2 = AppFileManager.getInstance().getPrintFilePath(context) + new File(str).getName();
            if (FileUtility.SaveBitmap(str2, convertScalcL, Bitmap.CompressFormat.JPEG)) {
                return str2;
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String meijiImage(Activity activity, String str) {
        ffaipiiUtil.initialize(activity);
        String str2 = AppFileManager.getInstance().getBaseFilePath(activity) + "I2";
        File file = new File(str2);
        if (!file.exists() && !file.mkdirs()) {
            return null;
        }
        if (file.exists()) {
            String str3 = str2 + File.separator + str.substring(str.lastIndexOf("/") + 1, str.lastIndexOf(".")) + "_1.jpg";
            boolean enhanceImageExtend = ffaipiiUtil.enhanceImageExtend(activity, str, str3);
            if (enhanceImageExtend) {
                return str3;
            }
            Log.d("meijiImage", "file enhanceImageExtend failed,return " + enhanceImageExtend);
            ToastUtil.showToast(activity, activity.getString(R.string.image_processing_failure));
        } else {
            ToastUtil.showToast(activity, activity.getString(R.string.image_processing_failure));
            Log.d("meijiImage", "file not find");
        }
        return null;
    }
}
