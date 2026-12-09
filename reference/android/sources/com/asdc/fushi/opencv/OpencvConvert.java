package com.asdc.fushi.opencv;

import android.graphics.Bitmap;
import android.graphics.Matrix;
import org.opencv.android.Utils;
import org.opencv.core.Core;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.Size;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;

/* loaded from: classes.dex */
public class OpencvConvert {
    /* JADX WARN: Code restructure failed: missing block: B:23:0x0034, code lost:
    
        if (r5 < r2) goto L11;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public static float getScale(int i, int i2) {
        float f;
        float f2;
        if (i <= i2) {
            float f3 = i2;
            if (f3 <= 1818.0f) {
                float f4 = i;
                if (f4 <= 1212.0f) {
                    f = f3 / 1818.0f;
                    f2 = f4 / 1212.0f;
                }
            }
            f = f3 / 1818.0f;
            float f5 = i / 1212.0f;
            if (f <= f5) {
                return f5;
            }
            return f;
        }
        float f6 = i;
        if (f6 <= 1818.0f) {
            float f7 = i2;
            if (f7 <= 1212.0f) {
                float f8 = f6 / 1818.0f;
                f2 = f7 / 1212.0f;
                if (f8 >= f2) {
                    return f8;
                }
                return f2;
            }
        }
        float f9 = f6 / 1818.0f;
        f = i2 / 1212.0f;
        if (f9 > f) {
            return f9;
        }
        return f;
    }

    public static float getScale(int i, int i2, float f, float f2) {
        float f3;
        if (i > i2) {
            float f4 = i;
            float f5 = f4 / f2;
            float f6 = i2;
            f3 = f6 / f;
            if (f4 > f2 || f6 > f) {
                if (f5 > f3) {
                    return f5;
                }
            } else if (f5 >= f3) {
                return f5;
            }
        } else {
            float f7 = i2;
            float f8 = f7 / f2;
            float f9 = i;
            f3 = f9 / f;
            if (f7 > f2 || f9 > f) {
                if (f8 > f3) {
                    return f8;
                }
            } else if (f8 >= f3) {
                return f8;
            }
        }
        return f3;
    }

    /* JADX WARN: Code restructure failed: missing block: B:23:0x0033, code lost:
    
        if (r5 > r2) goto L11;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public static float getScaleForBig(int i, int i2) {
        float f;
        float f2;
        if (i <= i2) {
            float f3 = i2;
            if (f3 <= 1818.0f) {
                float f4 = i;
                if (f4 <= 1212.0f) {
                    f = f3 / 1818.0f;
                    f2 = f4 / 1212.0f;
                }
            }
            f = f3 / 1818.0f;
            float f5 = i / 1212.0f;
            if (f > f5) {
                return f5;
            }
            return f;
        }
        float f6 = i;
        if (f6 <= 1818.0f) {
            float f7 = i2;
            if (f7 <= 1212.0f) {
                float f8 = f6 / 1818.0f;
                f2 = f7 / 1212.0f;
                if (f8 <= f2) {
                    return f8;
                }
                return f2;
            }
        }
        float f9 = f6 / 1818.0f;
        f = i2 / 1212.0f;
        if (f9 <= f) {
            return f9;
        }
        return f;
    }

    /* JADX WARN: Code restructure failed: missing block: B:22:0x002d, code lost:
    
        if (r3 > r0) goto L10;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public static float getScaleForBig(int i, int i2, float f, float f2) {
        float f3;
        float f4;
        if (i <= i2) {
            float f5 = i2;
            if (f5 <= f2) {
                float f6 = i;
                if (f6 <= f) {
                    f3 = f5 / f2;
                    f4 = f6 / f;
                }
            }
            f3 = f5 / f2;
            float f7 = i / f;
            if (f3 > f7) {
                return f7;
            }
            return f3;
        }
        float f8 = i;
        if (f8 <= f2) {
            float f9 = i2;
            if (f9 <= f) {
                float f10 = f8 / f2;
                f4 = f9 / f;
                if (f10 <= f4) {
                    return f10;
                }
                return f4;
            }
        }
        float f11 = f8 / f2;
        f3 = i2 / f;
        if (f11 <= f3) {
            return f11;
        }
        return f3;
    }

    public static Bitmap opencvUSM(Bitmap bitmap) {
        Mat mat = new Mat();
        Utils.bitmapToMat(bitmap, mat);
        Mat mat2 = new Mat();
        Imgproc.GaussianBlur(mat, mat2, new Size(0.0d, 0.0d), 1.2d);
        Core.addWeighted(mat, 1.350000023841858d, mat2, -0.3499999940395355d, 0.0d, mat);
        Utils.matToBitmap(mat, bitmap);
        return bitmap;
    }

    public static boolean opencvResize(String str, String str2, int i, int i2) {
        try {
            Mat imread = Imgcodecs.imread(str);
            Mat mat = new Mat();
            float width = imread.width() / i;
            float height = imread.height() / i2;
            if (width > height) {
                width = height;
            }
            if (width <= 1.0f) {
                width = 1.0f;
            }
            Imgproc.resize(imread, mat, new Size(imread.width() / width, imread.height() / width), 0.0d, 0.0d, 4);
            Imgcodecs.imwrite(str2, mat);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } catch (UnsatisfiedLinkError e2) {
            e2.printStackTrace();
            return false;
        }
    }

    public static double uniformScaleForStandard(String str, String str2) {
        try {
            Mat imread = Imgcodecs.imread(str);
            if (imread.width() == 1280 && imread.height() == 1818) {
                return 0.0d;
            }
            if (imread.width() == 1818 && imread.height() == 1280) {
                return 0.0d;
            }
            double scaleForBig = getScaleForBig(imread.width(), imread.height(), 1212.0f, 1818.0f);
            Size size = new Size((int) Math.ceil(imread.width() / scaleForBig), (int) Math.ceil(imread.height() / scaleForBig));
            Mat mat = new Mat(size, CvType.CV_8UC4);
            Imgproc.resize(imread, mat, size);
            Imgcodecs.imwrite(str2, mat);
            if (scaleForBig < 1.0d) {
                return 1.0d;
            }
            return scaleForBig;
        } catch (Exception e) {
            e.printStackTrace();
            return -1.0d;
        } catch (UnsatisfiedLinkError e2) {
            e2.printStackTrace();
            return -1.0d;
        }
    }

    public static double uniformScaleForAll(String str, String str2) {
        try {
            Mat imread = Imgcodecs.imread(str);
            if (imread.width() == 1280 && imread.height() == 1818) {
                return 0.0d;
            }
            if (imread.width() == 1818 && imread.height() == 1280) {
                return 0.0d;
            }
            double scale = getScale(imread.width(), imread.height(), 1212.0f, 1818.0f);
            Size size = new Size((int) Math.ceil(imread.width() / scale), (int) Math.ceil(imread.height() / scale));
            Mat mat = new Mat(size, CvType.CV_8UC4);
            Imgproc.resize(imread, mat, size);
            Imgcodecs.imwrite(str2, mat);
            if (scale < 1.0d) {
                return 1.0d;
            }
            return scale;
        } catch (Exception e) {
            e.printStackTrace();
            return -1.0d;
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:23:0x0099  */
    /* JADX WARN: Removed duplicated region for block: B:25:? A[RETURN, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public static double uniformScaleForStandard(String str, String str2, int i, int i2) {
        try {
            Mat imread = Imgcodecs.imread(str);
            if (imread.width() == i && imread.height() == i2) {
                return 0.0d;
            }
            if (imread.width() == i2 && imread.height() == i) {
                return 0.0d;
            }
            double scaleForBig = getScaleForBig(imread.width(), imread.height(), i, i2);
            double ceil = (int) Math.ceil(imread.width() / scaleForBig);
            double ceil2 = (int) Math.ceil(imread.height() / scaleForBig);
            double d = i;
            if (Math.abs(ceil - d) < 10.0d) {
                double d2 = i2;
                if (Math.abs(ceil2 - d2) < 10.0d) {
                    ceil = d;
                    ceil2 = d2;
                    scaleForBig = 1.0d;
                    Size size = new Size(ceil, ceil2);
                    Mat mat = new Mat(size, CvType.CV_8UC4);
                    Imgproc.resize(imread, mat, size);
                    Imgcodecs.imwrite(str2, mat);
                    if (scaleForBig >= 1.0d) {
                        return 1.0d;
                    }
                    return scaleForBig;
                }
            }
            double d3 = i2;
            if (Math.abs(ceil - d3) < 10.0d && Math.abs(ceil2 - d) < 10.0d) {
                ceil = d3;
                ceil2 = d;
                scaleForBig = 1.0d;
            }
            Size size2 = new Size(ceil, ceil2);
            Mat mat2 = new Mat(size2, CvType.CV_8UC4);
            Imgproc.resize(imread, mat2, size2);
            Imgcodecs.imwrite(str2, mat2);
            if (scaleForBig >= 1.0d) {
            }
        } catch (Exception e) {
            e.printStackTrace();
            return -1.0d;
        } catch (UnsatisfiedLinkError e2) {
            e2.printStackTrace();
            return -1.0d;
        }
    }

    public static double uniformScaleForAll(String str, String str2, int i, int i2) {
        try {
            Mat imread = Imgcodecs.imread(str);
            if (imread.width() == i && imread.height() == i2) {
                return 0.0d;
            }
            if (imread.width() == i2 && imread.height() == i) {
                return 0.0d;
            }
            double scale = getScale(imread.width(), imread.height(), i, i2);
            Size size = new Size((int) Math.ceil(imread.width() / scale), (int) Math.ceil(imread.height() / scale));
            Mat mat = new Mat(size, CvType.CV_8UC4);
            Imgproc.resize(imread, mat, size);
            Imgcodecs.imwrite(str2, mat);
            if (scale < 1.0d) {
                return 1.0d;
            }
            return scale;
        } catch (Exception e) {
            e.printStackTrace();
            return -1.0d;
        }
    }

    public static Bitmap uniformScaleForAll(Bitmap bitmap, float f, float f2) {
        try {
            float scale = 1.0f / getScale(bitmap.getWidth(), bitmap.getHeight(), f, f2);
            Matrix matrix = new Matrix();
            matrix.postScale(scale, scale);
            return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
