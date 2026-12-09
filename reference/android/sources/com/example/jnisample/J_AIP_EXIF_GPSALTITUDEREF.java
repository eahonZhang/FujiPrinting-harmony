package com.example.jnisample;

/* loaded from: classes.dex */
public enum J_AIP_EXIF_GPSALTITUDEREF {
    AIP_GPSAltitudeRef_SeaLevel(0),
    AIP_GPSAltitudeRef_SeaLevelReference(1),
    AIP_GPSAltitudeRef_Unspecified(2);

    private int code;

    J_AIP_EXIF_GPSALTITUDEREF(int i) {
        this.code = i;
    }

    public int getCode() {
        return this.code;
    }

    public static J_AIP_EXIF_GPSALTITUDEREF fromCode(int i) {
        J_AIP_EXIF_GPSALTITUDEREF j_aip_exif_gpsaltituderef = AIP_GPSAltitudeRef_SeaLevel;
        if (i == j_aip_exif_gpsaltituderef.getCode()) {
            return j_aip_exif_gpsaltituderef;
        }
        J_AIP_EXIF_GPSALTITUDEREF j_aip_exif_gpsaltituderef2 = AIP_GPSAltitudeRef_SeaLevelReference;
        if (i == j_aip_exif_gpsaltituderef2.getCode()) {
            return j_aip_exif_gpsaltituderef2;
        }
        J_AIP_EXIF_GPSALTITUDEREF j_aip_exif_gpsaltituderef3 = AIP_GPSAltitudeRef_Unspecified;
        if (i == j_aip_exif_gpsaltituderef3.getCode()) {
            return j_aip_exif_gpsaltituderef3;
        }
        return null;
    }
}
