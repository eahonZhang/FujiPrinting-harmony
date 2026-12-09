package com.example.jnisample.ii;

import android.content.Context;
import com.example.jnisample.J_AIP_Image;

/* loaded from: classes.dex */
public class JniSample {
    public static native int NATIVE_AIPII_Initialize(String str, Context context);

    public static native int NATIVE_SetEnv(String str, String str2);

    public native int NATIVE_AIPII_AnalyzeImage(J_AIP_Image j_AIP_Image, int i, J_AIPII_AnalysisData j_AIPII_AnalysisData, String str, J_AIPII_TagData j_AIPII_TagData, J_AIPII_FaceInfo j_AIPII_FaceInfo);

    public native int NATIVE_AIPII_EnhanceImage(J_AIP_Image j_AIP_Image, J_AIP_Image j_AIP_Image2, J_AIPII_AnalysisData j_AIPII_AnalysisData, J_AIPII_EnhanceParam j_AIPII_EnhanceParam, String str);

    public native int NATIVE_AIPII_EnhanceImageExtend(J_AIP_Image j_AIP_Image, J_AIP_Image j_AIP_Image2, J_AIPII_AnalysisData j_AIPII_AnalysisData, J_AIPII_EnhanceParamExtend j_AIPII_EnhanceParamExtend, String str);

    public native int NATIVE_AIPII_SetEnhanceParam(int i, J_AIPII_EnhanceParam j_AIPII_EnhanceParam);

    public native int NATIVE_AIPII_SetEnhanceParamExtend(int i, J_AIPII_EnhanceParamExtend j_AIPII_EnhanceParamExtend);

    static {
        System.loadLibrary("ffaipii");
        System.loadLibrary("ffaipiijni");
    }

    public static int SetEnv(String str, String str2) {
        return NATIVE_SetEnv(str, str2);
    }

    public static int AIPII_Initialize(String str, Context context) {
        return NATIVE_AIPII_Initialize(str, context);
    }

    public int AIPII_AnalyzeImage(J_AIP_Image j_AIP_Image, int i, J_AIPII_AnalysisData j_AIPII_AnalysisData, String str, J_AIPII_TagData j_AIPII_TagData, J_AIPII_FaceInfo j_AIPII_FaceInfo) {
        return NATIVE_AIPII_AnalyzeImage(j_AIP_Image, i, j_AIPII_AnalysisData, str, j_AIPII_TagData, j_AIPII_FaceInfo);
    }

    public int AIPII_SetEnhanceParam(int i, J_AIPII_EnhanceParam j_AIPII_EnhanceParam) {
        return NATIVE_AIPII_SetEnhanceParam(i, j_AIPII_EnhanceParam);
    }

    public int AIPII_SetEnhanceParamExtend(int i, J_AIPII_EnhanceParamExtend j_AIPII_EnhanceParamExtend) {
        return NATIVE_AIPII_SetEnhanceParamExtend(i, j_AIPII_EnhanceParamExtend);
    }

    public int AIPII_EnhanceImage(J_AIP_Image j_AIP_Image, J_AIP_Image j_AIP_Image2, J_AIPII_AnalysisData j_AIPII_AnalysisData, J_AIPII_EnhanceParam j_AIPII_EnhanceParam, String str) {
        return NATIVE_AIPII_EnhanceImage(j_AIP_Image, j_AIP_Image2, j_AIPII_AnalysisData, j_AIPII_EnhanceParam, str);
    }

    public int AIPII_EnhanceImageExtend(J_AIP_Image j_AIP_Image, J_AIP_Image j_AIP_Image2, J_AIPII_AnalysisData j_AIPII_AnalysisData, J_AIPII_EnhanceParamExtend j_AIPII_EnhanceParamExtend, String str) {
        return NATIVE_AIPII_EnhanceImageExtend(j_AIP_Image, j_AIP_Image2, j_AIPII_AnalysisData, j_AIPII_EnhanceParamExtend, str);
    }
}
