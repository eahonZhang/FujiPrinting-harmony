package com.asdc.fushi.operate;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import androidx.core.view.ViewCompat;
import com.asdc.fushi.contans.FontsResouceUtils;
import java.util.regex.Pattern;

/* loaded from: classes.dex */
public class TextObject extends ImageObject {
    private boolean bold;
    private int color;
    private Context context;
    private boolean italic;
    Paint paint;
    private String text;
    private int textSize;
    private final int textSizeDefault;
    private String typeface;

    public TextObject(Context context, String str, int i, int i2, int i3, Bitmap bitmap, Bitmap bitmap2, Bitmap bitmap3) {
        super(str);
        this.textSizeDefault = 90;
        this.textSize = 90;
        this.color = ViewCompat.MEASURED_STATE_MASK;
        this.bold = false;
        this.italic = false;
        this.paint = new Paint();
        this.context = context;
        this.text = str;
        this.mPoint.x = i;
        this.mPoint.y = i2;
        this.textAlign = i3;
        this.rotateBm = bitmap;
        this.deleteBm = bitmap2;
        this.createNewBm = bitmap3;
        this.imagetext = str;
        regenerateBitmap();
    }

    public TextObject(Context context, String str, int i, int i2, int i3, Bitmap bitmap, Bitmap bitmap2, Bitmap bitmap3, Bitmap bitmap4) {
        super(str);
        this.textSizeDefault = 90;
        this.textSize = 90;
        this.color = ViewCompat.MEASURED_STATE_MASK;
        this.bold = false;
        this.italic = false;
        this.paint = new Paint();
        this.context = context;
        this.text = str;
        this.mPoint.x = i;
        this.mPoint.y = i2;
        this.textAlign = i3;
        this.rotateBm = bitmap;
        this.deleteBm = bitmap2;
        this.createNewBm = bitmap3;
        this.imagetext = str;
        this.srcBm = bitmap4;
    }

    public TextObject() {
        this.textSizeDefault = 90;
        this.textSize = 90;
        this.color = ViewCompat.MEASURED_STATE_MASK;
        this.bold = false;
        this.italic = false;
        this.paint = new Paint();
    }

    /* JADX WARN: Removed duplicated region for block: B:20:0x00c3  */
    /* JADX WARN: Removed duplicated region for block: B:22:0x00c8  */
    /* JADX WARN: Removed duplicated region for block: B:25:0x00cd  */
    /* JADX WARN: Removed duplicated region for block: B:29:0x00f3 A[LOOP:1: B:27:0x00f0->B:29:0x00f3, LOOP_END] */
    /* JADX WARN: Removed duplicated region for block: B:70:0x01b3  */
    /* JADX WARN: Removed duplicated region for block: B:72:0x01b8  */
    /* JADX WARN: Removed duplicated region for block: B:75:0x01bd  */
    /* JADX WARN: Removed duplicated region for block: B:78:0x01e3  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public void regenerateBitmap() {
        int i;
        int i2;
        int i3;
        int i4;
        int i5;
        int i6;
        this.paint.setAntiAlias(true);
        this.paint.setTextSize(90.0f);
        this.paint.setTypeface(getTypefaceObj());
        this.paint.setColor(this.color);
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setDither(true);
        this.paint.setFlags(128);
        if (this.textAlign == 0) {
            String[] split = this.text.split("\n");
            int length = (this.textSize * split.length) + 20;
            int i7 = 0;
            for (String str : split) {
                int measureText = ((int) this.paint.measureText(str)) + 10;
                if (measureText > i7) {
                    i7 = measureText;
                }
            }
            if (getWidth() != 0 && getHeight() != 0) {
                if (i7 > getWidth()) {
                    int width = (int) ((getWidth() / i7) * 90.0f);
                    this.textSize = width;
                    this.paint.setTextSize(width);
                    i6 = (getHeight() - (split.length * this.textSize)) / 2;
                    i5 = 0;
                    if (i7 < 110) {
                        i7 = 110;
                    }
                    i3 = length >= 110 ? length : 110;
                    if (this.srcBm != null) {
                        i7 = this.srcBm.getWidth();
                        i3 = this.srcBm.getHeight();
                        this.srcBm.recycle();
                    }
                    this.srcBm = Bitmap.createBitmap(i7, i3, Bitmap.Config.ARGB_8888);
                    Canvas canvas = new Canvas(this.srcBm);
                    canvas.drawARGB(0, 0, 0, 0);
                    for (int i8 = 1; i8 <= split.length; i8++) {
                        canvas.drawText(split[i8 - 1], i5 + 10, (this.textSize * i8) + i6, this.paint);
                    }
                } else if (i7 < getWidth()) {
                    int width2 = (int) ((getWidth() / i7) * 90.0f);
                    this.textSize = width2;
                    if (width2 > 90) {
                        this.textSize = 90;
                    }
                    this.paint.setTextSize(this.textSize);
                    i5 = (getWidth() - i7) / 2;
                    i6 = 0;
                    if (i7 < 110) {
                    }
                    if (length >= 110) {
                    }
                    if (this.srcBm != null) {
                    }
                    this.srcBm = Bitmap.createBitmap(i7, i3, Bitmap.Config.ARGB_8888);
                    Canvas canvas2 = new Canvas(this.srcBm);
                    canvas2.drawARGB(0, 0, 0, 0);
                    while (i8 <= split.length) {
                    }
                } else {
                    this.textSize = 90;
                    this.paint.setTextSize(90);
                }
            }
            i5 = 0;
            i6 = 0;
            if (i7 < 110) {
            }
            if (length >= 110) {
            }
            if (this.srcBm != null) {
            }
            this.srcBm = Bitmap.createBitmap(i7, i3, Bitmap.Config.ARGB_8888);
            Canvas canvas22 = new Canvas(this.srcBm);
            canvas22.drawARGB(0, 0, 0, 0);
            while (i8 <= split.length) {
            }
        } else {
            String[] split2 = this.text.split("\n");
            int length2 = split2.length;
            String[][] strArr = new String[length2];
            for (int i9 = 0; i9 < split2.length; i9++) {
                int length3 = split2[i9].length();
                strArr[i9] = new String[length3];
                for (int i10 = 0; i10 < length3; i10++) {
                    strArr[i9][i10] = String.valueOf(split2[i9].charAt(i10));
                }
            }
            int i11 = (this.textSize * length2) + 20;
            int i12 = 0;
            for (int i13 = 0; i13 < length2; i13++) {
                String[] strArr2 = strArr[i13];
                int length4 = strArr2.length;
                int length5 = strArr2.length * 90;
                if (length5 > i12) {
                    i12 = length5 + 20;
                }
            }
            if (getWidth() != 0 && getHeight() != 0) {
                if (i12 > getHeight()) {
                    int height = (int) ((getHeight() / i12) * 90.0f);
                    this.textSize = height;
                    this.paint.setTextSize(height);
                    i = ((getWidth() - (this.textSize * length2)) / 2) - 10;
                    i2 = 0;
                    if (i11 < 110) {
                        i11 = 110;
                    }
                    i3 = i12 >= 110 ? i12 : 110;
                    if (this.srcBm != null) {
                        i11 = this.srcBm.getWidth();
                        i3 = this.srcBm.getHeight();
                        this.srcBm.recycle();
                    }
                    this.srcBm = Bitmap.createBitmap(i11, i3, Bitmap.Config.ARGB_8888);
                    Canvas canvas3 = new Canvas(this.srcBm);
                    canvas3.drawARGB(0, 0, 0, 0);
                    for (i4 = 1; i4 <= length2; i4++) {
                        int i14 = i4 - 1;
                        int length6 = strArr[i14].length;
                        for (int i15 = 1; i15 <= length6; i15++) {
                            int i16 = i15 - 1;
                            if (isEnglish(strArr[i14][i16])) {
                                String str2 = strArr[i14][i16];
                                int i17 = this.textSize;
                                canvas3.drawText(str2, (i14 * i17) + 20 + i, (i17 * i15) + i2, this.paint);
                            } else {
                                String str3 = strArr[i14][i16];
                                int i18 = this.textSize;
                                canvas3.drawText(str3, (i14 * i18) + 10 + i, (i18 * i15) + i2, this.paint);
                            }
                        }
                    }
                } else if (i12 < getHeight()) {
                    int height2 = (int) ((getHeight() / i12) * 90.0f);
                    this.textSize = height2;
                    if (height2 > 90) {
                        this.textSize = 90;
                    }
                    this.paint.setTextSize(this.textSize);
                    i2 = (getHeight() - i12) / 2;
                    i = 0;
                    if (i11 < 110) {
                    }
                    if (i12 >= 110) {
                    }
                    if (this.srcBm != null) {
                    }
                    this.srcBm = Bitmap.createBitmap(i11, i3, Bitmap.Config.ARGB_8888);
                    Canvas canvas32 = new Canvas(this.srcBm);
                    canvas32.drawARGB(0, 0, 0, 0);
                    while (i4 <= length2) {
                    }
                } else {
                    this.textSize = 90;
                    this.paint.setTextSize(90);
                }
            }
            i = 0;
            i2 = 0;
            if (i11 < 110) {
            }
            if (i12 >= 110) {
            }
            if (this.srcBm != null) {
            }
            this.srcBm = Bitmap.createBitmap(i11, i3, Bitmap.Config.ARGB_8888);
            Canvas canvas322 = new Canvas(this.srcBm);
            canvas322.drawARGB(0, 0, 0, 0);
            while (i4 <= length2) {
            }
        }
        setCenter();
    }

    public Typeface getTypefaceObj() {
        Typeface typeface = Typeface.DEFAULT;
        if (this.typeface != null && (FontsResouceUtils.mFontFileList[0].equals(this.typeface) || FontsResouceUtils.mFontFileList[1].equals(this.typeface) || FontsResouceUtils.mFontFileList[2].equals(this.typeface) || FontsResouceUtils.mFontFileList[3].equals(this.typeface) || FontsResouceUtils.mFontFileList[4].equals(this.typeface) || FontsResouceUtils.mFontFileList[5].equals(this.typeface) || FontsResouceUtils.mFontFileList[6].equals(this.typeface) || FontsResouceUtils.mFontFileList[7].equals(this.typeface))) {
            typeface = Typeface.createFromAsset(this.context.getAssets(), "fonts/" + this.typeface + ".ttf");
        }
        if (this.bold && !this.italic) {
            typeface = Typeface.create(typeface, 1);
        }
        if (this.italic && !this.bold) {
            typeface = Typeface.create(typeface, 2);
        }
        return (this.italic && this.bold) ? Typeface.create(typeface, 3) : typeface;
    }

    public void commit() {
        regenerateBitmap();
    }

    public int getTextSize() {
        return this.textSize;
    }

    public void setTextSize(int i) {
        this.textSize = i;
    }

    public int getColor() {
        return this.color;
    }

    public void setColor(int i) {
        this.color = i;
    }

    public String getTypeface() {
        return this.typeface;
    }

    public void setTypeface(String str) {
        this.typeface = str;
    }

    public boolean isBold() {
        return this.bold;
    }

    public void setBold(boolean z) {
        this.bold = z;
    }

    public boolean isItalic() {
        return this.italic;
    }

    public void setItalic(boolean z) {
        this.italic = z;
    }

    public int getX() {
        return this.mPoint.x;
    }

    public void setX(int i) {
        this.mPoint.x = i;
    }

    public int getY() {
        return this.mPoint.y;
    }

    public void setY(int i) {
        this.mPoint.y = i;
    }

    public String getText() {
        return this.text;
    }

    public void setText(String str) {
        this.text = str;
    }

    private boolean isEnglish(String str) {
        return Pattern.compile("[a-zA-Z]").matcher(str).matches();
    }
}
