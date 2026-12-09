package com.asdc.fushi.operate;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.Point;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.view.View;
import com.asdc.fushi.R;
import org.apache.commons.net.ftp.FTPReply;

/* loaded from: classes.dex */
public class OperateUtils {
    public static final int CENTER = 5;
    public static final int LEFTBOTTOM = 3;
    public static final int LEFTTOP = 1;
    public static final int RIGHTBOTTOM = 4;
    public static final int RIGHTTOP = 2;
    private Activity activity;
    private int screenHeight;
    private int screenWidth;

    public OperateUtils(Activity activity) {
        this.activity = activity;
        if (this.screenWidth == 0) {
            DisplayMetrics displayMetrics = new DisplayMetrics();
            activity.getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
            this.screenWidth = displayMetrics.widthPixels;
            this.screenHeight = displayMetrics.widthPixels;
        }
    }

    public Bitmap compressionFiller(String str, View view) {
        float f;
        float f2;
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inPreferredConfig = Bitmap.Config.RGB_565;
        options.inPurgeable = true;
        options.inInputShareable = true;
        Bitmap decodeFile = BitmapFactory.decodeFile(str, options);
        int height = view.getHeight();
        int height2 = decodeFile.getHeight();
        int width = decodeFile.getWidth();
        if (height2 > width) {
            f = height;
            f2 = height2;
        } else {
            f = this.screenWidth;
            f2 = width;
        }
        float f3 = f / (f2 * 1.0f);
        if (f3 == 0.0f) {
            return decodeFile;
        }
        int height3 = decodeFile.getHeight();
        int width2 = decodeFile.getWidth();
        Matrix matrix = new Matrix();
        matrix.postScale(f3, f3);
        return Bitmap.createBitmap(decodeFile, 0, 0, width2, height3, matrix, true);
    }

    public Bitmap compressionFiller(Bitmap bitmap, View view) {
        float f;
        float f2;
        int height = view.getHeight();
        int height2 = bitmap.getHeight();
        int width = bitmap.getWidth();
        if (height2 > width) {
            f = height;
            f2 = height2;
        } else {
            f = this.screenWidth;
            f2 = width;
        }
        float f3 = f / (f2 * 1.0f);
        if (f3 == 0.0f) {
            return bitmap;
        }
        int height3 = bitmap.getHeight();
        int width2 = bitmap.getWidth();
        Matrix matrix = new Matrix();
        matrix.postScale(f3, f3);
        return Bitmap.createBitmap(bitmap, 0, 0, width2, height3, matrix, true);
    }

    public TextObject getTextObject(String str) {
        if (TextUtils.isEmpty(str)) {
            return null;
        }
        TextObject textObject = new TextObject(this.activity, str, FTPReply.FILE_STATUS_OK, FTPReply.FILE_STATUS_OK, 0, BitmapFactory.decodeResource(this.activity.getResources(), R.drawable.sticker_rotate), BitmapFactory.decodeResource(this.activity.getResources(), R.drawable.sticker_delete), BitmapFactory.decodeResource(this.activity.getResources(), R.drawable.sticker_createnew));
        textObject.setTextObject(true);
        return textObject;
    }

    public TextObject getTextObject(String str, OperateView operateView, int i, int i2, int i3, int i4) {
        if (TextUtils.isEmpty(str)) {
            return null;
        }
        int width = operateView.getWidth();
        int height = operateView.getHeight();
        if (i != 2) {
            if (i != 3) {
                if (i == 4) {
                    i2 = width - i2;
                } else if (i == 5) {
                    i2 = width / 2;
                    i3 = height / 2;
                }
            }
            i3 = height - i3;
        } else {
            i2 = width - i2;
        }
        int i5 = i2;
        int i6 = i3;
        TextObject textObject = new TextObject(this.activity, str, i5, i6, i4, BitmapFactory.decodeResource(this.activity.getResources(), R.drawable.sticker_rotate), BitmapFactory.decodeResource(this.activity.getResources(), R.drawable.sticker_delete), BitmapFactory.decodeResource(this.activity.getResources(), R.drawable.sticker_createnew));
        textObject.setTextObject(true);
        return textObject;
    }

    public TextObject getTextObject(Bitmap bitmap, String str, OperateView operateView, int i, int i2, int i3, int i4) {
        int i5;
        int i6;
        int i7;
        int i8;
        int width = operateView.getWidth();
        int height = operateView.getHeight();
        if (i == 2) {
            i5 = i3;
            i6 = width - i2;
        } else if (i != 3) {
            if (i == 4) {
                i7 = width - i2;
                i8 = height - i3;
            } else if (i != 5) {
                i6 = i2;
                i5 = i3;
            } else {
                i7 = width / 2;
                i8 = height / 2;
            }
            i6 = i7;
            i5 = i8;
        } else {
            i6 = i2;
            i5 = height - i3;
        }
        TextObject textObject = new TextObject(this.activity, str, i6, i5, i4, BitmapFactory.decodeResource(this.activity.getResources(), R.drawable.sticker_rotate), BitmapFactory.decodeResource(this.activity.getResources(), R.drawable.sticker_delete), BitmapFactory.decodeResource(this.activity.getResources(), R.drawable.sticker_createnew), bitmap.copy(Bitmap.Config.ARGB_8888, false));
        textObject.setTextObject(true);
        return textObject;
    }

    public ImageObject getImageObject(Bitmap bitmap) {
        ImageObject imageObject = new ImageObject(bitmap, BitmapFactory.decodeResource(this.activity.getResources(), R.drawable.sticker_rotate), BitmapFactory.decodeResource(this.activity.getResources(), R.drawable.sticker_delete), BitmapFactory.decodeResource(this.activity.getResources(), R.drawable.sticker_createnew));
        imageObject.setPoint(new Point(20, 20));
        return imageObject;
    }

    public ImageObject getImageObject(Bitmap bitmap, OperateView operateView, int i, int i2, int i3) {
        Bitmap decodeResource = BitmapFactory.decodeResource(this.activity.getResources(), R.drawable.sticker_rotate);
        Bitmap decodeResource2 = BitmapFactory.decodeResource(this.activity.getResources(), R.drawable.sticker_delete);
        Bitmap decodeResource3 = BitmapFactory.decodeResource(this.activity.getResources(), R.drawable.sticker_createnew);
        int width = operateView.getWidth();
        int height = operateView.getHeight();
        if (i != 2) {
            if (i != 3) {
                if (i == 4) {
                    i2 = width - i2;
                } else if (i == 5) {
                    i2 = width / 2;
                    i3 = height / 2;
                }
            }
            i3 = height - i3;
        } else {
            i2 = width - i2;
        }
        ImageObject imageObject = new ImageObject(bitmap, i2, i3, decodeResource, decodeResource2, decodeResource3);
        imageObject.setPoint(new Point(20, 20));
        return imageObject;
    }
}
