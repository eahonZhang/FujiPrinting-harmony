package com.asdc.fushi.ffaipii;

import android.content.Context;
import android.util.Log;
import com.asdc.fushi.utils.ShareDataLocal;
import com.example.jnisample.J_AIP_Image;
import com.example.jnisample.ii.DataDefine;
import com.example.jnisample.ii.J_AIPII_AnalysisData;
import com.example.jnisample.ii.J_AIPII_EnhanceParamExtend;
import com.example.jnisample.ii.JniSample;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/* loaded from: classes.dex */
public class ffaipiiUtil {
    private static String FFAIPBP9_CONFIG_PATH = "FFAIPBP9_CONFIG_PATH";
    private static String FFAIPII9_CONFIG_PATH = "FFAIPII9_CONFIG_PATH";
    private static String LD_LIBRARY_PARAM = "LD_LIBRARY_PATH";
    private static String LD_LIBRARY_PATH = "/vendor/lib:/system/lib:./";
    private static String LICENSEE_ID = "403AA171-136D-42D3-A66E-349345EAE935";
    private static final String TAG = "ffaipiiUtil";
    private static JniSample jni;

    public static String getDataPath(Context context) {
        return context.getFilesDir() + "/ffaipii/data/";
    }

    public static String getResultPath(Context context) {
        return context.getFilesDir() + "/ffaipii/result/";
    }

    public static void initLicense(Context context) {
        String str = context.getFilesDir() + "/ffaipii/";
        File file = new File(str);
        if (!file.exists()) {
            file.mkdirs();
        }
        Log.d(TAG, "initLicense path=" + str);
        fileCopy(context, "data.zip", str);
    }

    private static void fileCopy(Context context, String str, String str2) {
        Log.d(TAG, "fileCopy start");
        try {
            InputStream open = context.getApplicationContext().getResources().getAssets().open(str);
            File file = new File(str2 + str);
            StringBuilder sb = new StringBuilder("fileCopy fileout=");
            sb.append(file);
            Log.d(TAG, sb.toString());
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            byte[] bArr = new byte[4096];
            while (true) {
                int read = open.read(bArr);
                if (-1 == read) {
                    break;
                } else {
                    fileOutputStream.write(bArr, 0, read);
                }
            }
            open.close();
            fileOutputStream.close();
            if (file.exists()) {
                unzip(context, str2 + str, str2);
            } else {
                Log.e(TAG, "Error: File not found");
            }
        } catch (IOException unused) {
            Log.e(TAG, "Error: Failed to copy files");
        }
        Log.d(TAG, "fileCopy finished");
    }

    private static void unzip(Context context, String str, String str2) {
        try {
            ZipInputStream zipInputStream = new ZipInputStream(new FileInputStream(str));
            while (true) {
                ZipEntry nextEntry = zipInputStream.getNextEntry();
                if (nextEntry != null) {
                    File file = new File(nextEntry.getName());
                    if (nextEntry.isDirectory()) {
                        new File(str2 + file.getName()).mkdirs();
                    } else {
                        String str3 = str2 + file.getPath();
                        File file2 = new File(str3.substring(0, str3.lastIndexOf("/")));
                        if (!file2.exists()) {
                            file2.mkdirs();
                        }
                        Log.d(TAG, "unzip: file: " + str3);
                        BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(new FileOutputStream(str3));
                        byte[] bArr = new byte[1024];
                        while (true) {
                            int read = zipInputStream.read(bArr);
                            if (read == -1) {
                                break;
                            } else {
                                bufferedOutputStream.write(bArr, 0, read);
                            }
                        }
                        zipInputStream.closeEntry();
                        bufferedOutputStream.close();
                    }
                } else {
                    ShareDataLocal.getInstance(context).setDatZipCopyed(true);
                    return;
                }
            }
        } catch (FileNotFoundException unused) {
            Log.e(TAG, "Error: failed to unzip file");
        } catch (IOException unused2) {
            Log.e(TAG, "Error: failed to unzip file");
        }
    }

    public static boolean initialize(Context context) {
        String dataPath = getDataPath(context);
        JniSample.SetEnv(LD_LIBRARY_PARAM, LD_LIBRARY_PATH);
        JniSample.SetEnv(FFAIPBP9_CONFIG_PATH, dataPath);
        JniSample.SetEnv(FFAIPII9_CONFIG_PATH, dataPath);
        int AIPII_Initialize = JniSample.AIPII_Initialize(LICENSEE_ID, context);
        Log.d(TAG, "--JniSample.AIPII_Initialize--return code--" + AIPII_Initialize);
        if (AIPII_Initialize != 0) {
            return false;
        }
        jni = new JniSample();
        return true;
    }

    public static boolean enhanceImageExtend(Context context, String str, String str2) {
        Log.d(TAG, "srcFile:" + str + ",dstFile:" + str2);
        if (jni == null) {
            return false;
        }
        try {
            J_AIP_Image createFileImage = createFileImage(str);
            J_AIP_Image createFileImage2 = createFileImage(str2);
            J_AIPII_AnalysisData j_AIPII_AnalysisData = new J_AIPII_AnalysisData();
            int AIPII_AnalyzeImage = jni.AIPII_AnalyzeImage(createFileImage, DataDefine.AIPII_OUTPUT_TYPE_AGX_NORMAL, j_AIPII_AnalysisData, null, null, null);
            if (AIPII_AnalyzeImage != 0) {
                Log.e(TAG, "enhanceImageExtend AIPII_AnalyzeImage return code: " + AIPII_AnalyzeImage);
                return false;
            }
            J_AIPII_EnhanceParamExtend j_AIPII_EnhanceParamExtend = new J_AIPII_EnhanceParamExtend();
            j_AIPII_EnhanceParamExtend.setStructureUserParam_SharpnessPower(-100);
            int AIPII_SetEnhanceParamExtend = jni.AIPII_SetEnhanceParamExtend(DataDefine.AIPII_OUTPUT_TYPE_AGX_NORMAL, j_AIPII_EnhanceParamExtend);
            if (AIPII_SetEnhanceParamExtend != 0) {
                Log.e(TAG, "enhanceImageExtend AIPII_SetEnhanceParamExtend return code: " + AIPII_SetEnhanceParamExtend);
                return false;
            }
            j_AIPII_EnhanceParamExtend.setPreferenceUserParam_ColorTable_HighlightGamma(-15);
            int AIPII_EnhanceImageExtend = jni.AIPII_EnhanceImageExtend(createFileImage, createFileImage2, j_AIPII_AnalysisData, j_AIPII_EnhanceParamExtend, null);
            if (AIPII_EnhanceImageExtend == 0) {
                return true;
            }
            Log.e(TAG, "enhanceImageExtend AIPII_EnhanceImageExtend return code: " + AIPII_EnhanceImageExtend);
            return false;
        } catch (Exception e) {
            Log.e(TAG, "enhanceImageExtend Exception: " + e.getMessage());
            return false;
        } catch (UnsatisfiedLinkError e2) {
            Log.e(TAG, "enhanceImageExtend UnsatisfiedLinkError: " + e2.getMessage());
            return false;
        }
    }

    private static J_AIP_Image createFileImage(String str) {
        J_AIP_Image j_AIP_Image = new J_AIP_Image();
        j_AIP_Image.setFile(str);
        j_AIP_Image.setType(DataDefine.AIP_IMAGE_TYPE_FILE);
        j_AIP_Image.setFileFormat(DataDefine.AIP_FILE_FORMAT_EXIFJPEG);
        return j_AIP_Image;
    }
}
