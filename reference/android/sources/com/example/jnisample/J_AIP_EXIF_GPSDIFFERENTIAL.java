package com.example.jnisample;

/* loaded from: classes.dex */
public enum J_AIP_EXIF_GPSDIFFERENTIAL {
    AIP_GPSDifferential_WithoutDiffCorrection(0),
    AIP_GPSDifferential_DiffCorrection(1),
    AIP_GPSDifferential_Unspecified(2);

    private int code;

    J_AIP_EXIF_GPSDIFFERENTIAL(int i) {
        this.code = i;
    }

    public int getCode() {
        return this.code;
    }

    public static J_AIP_EXIF_GPSDIFFERENTIAL fromCode(int i) {
        J_AIP_EXIF_GPSDIFFERENTIAL j_aip_exif_gpsdifferential = AIP_GPSDifferential_WithoutDiffCorrection;
        if (i == j_aip_exif_gpsdifferential.getCode()) {
            return j_aip_exif_gpsdifferential;
        }
        J_AIP_EXIF_GPSDIFFERENTIAL j_aip_exif_gpsdifferential2 = AIP_GPSDifferential_DiffCorrection;
        if (i == j_aip_exif_gpsdifferential2.getCode()) {
            return j_aip_exif_gpsdifferential2;
        }
        J_AIP_EXIF_GPSDIFFERENTIAL j_aip_exif_gpsdifferential3 = AIP_GPSDifferential_Unspecified;
        if (i == j_aip_exif_gpsdifferential3.getCode()) {
            return j_aip_exif_gpsdifferential3;
        }
        return null;
    }
}
