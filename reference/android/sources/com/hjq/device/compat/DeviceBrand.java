package com.hjq.device.compat;

import android.os.Build;
import android.text.TextUtils;

/* loaded from: classes.dex */
public final class DeviceBrand {
    private static final String[] BRAND_ID_LOWER_CASE_360;
    private static final String[] BRAND_ID_LOWER_CASE_ASUS;
    private static final String[] BRAND_ID_LOWER_CASE_BLACKSHARK;
    private static final String[] BRAND_ID_LOWER_CASE_COOLPAD;
    private static final String[] BRAND_ID_LOWER_CASE_DOOV;
    private static final String[] BRAND_ID_LOWER_CASE_GIONEE;
    private static final String[] BRAND_ID_LOWER_CASE_GOOGLE;
    private static final String[] BRAND_ID_LOWER_CASE_HISENSE;
    private static final String[] BRAND_ID_LOWER_CASE_HONOR;
    private static final String[] BRAND_ID_LOWER_CASE_HTC;
    private static final String[] BRAND_ID_LOWER_CASE_HUAWEI;
    private static final String[] BRAND_ID_LOWER_CASE_KTOUCH;
    private static final String[] BRAND_ID_LOWER_CASE_LEECO;
    private static final String[] BRAND_ID_LOWER_CASE_LENOVO;
    private static final String[] BRAND_ID_LOWER_CASE_LG;
    private static final String[] BRAND_ID_LOWER_CASE_MEITU;
    private static final String[] BRAND_ID_LOWER_CASE_MEIZU;
    private static final String[] BRAND_ID_LOWER_CASE_MOTOROLA;
    private static final String[] BRAND_ID_LOWER_CASE_NOKIA;
    private static final String[] BRAND_ID_LOWER_CASE_NUBIA;
    private static final String[] BRAND_ID_LOWER_CASE_ONEPLUS;
    private static final String[] BRAND_ID_LOWER_CASE_OPPO;
    private static final String[] BRAND_ID_LOWER_CASE_PHILIPS;
    private static final String[] BRAND_ID_LOWER_CASE_REALME;
    private static final String[] BRAND_ID_LOWER_CASE_REDMI;
    private static final String[] BRAND_ID_LOWER_CASE_SAMSUNG;
    private static final String[] BRAND_ID_LOWER_CASE_SMARTISAN;
    private static final String[] BRAND_ID_LOWER_CASE_SONY;
    private static final String[] BRAND_ID_LOWER_CASE_TRANSSION;
    private static final String[] BRAND_ID_LOWER_CASE_VIVO;
    private static final String[] BRAND_ID_LOWER_CASE_XIAOMI;
    private static final String[] BRAND_ID_LOWER_CASE_ZTE;
    static final String BRAND_NAME_360 = "360";
    static final String BRAND_NAME_ASUS = "ASUS";
    static final String BRAND_NAME_BLACKSHARK = "BlackShark";
    static final String BRAND_NAME_COOLPAD = "Coolpad";
    static final String BRAND_NAME_DOOV = "DOOV";
    static final String BRAND_NAME_GIONEE = "Gionee";
    static final String BRAND_NAME_GOOGLE = "Google";
    static final String BRAND_NAME_HISENSE = "Hisense";
    static final String BRAND_NAME_HONOR = "HONOR";
    static final String BRAND_NAME_HTC = "HTC";
    static final String BRAND_NAME_HUAWEI = "HUAWEI";
    static final String BRAND_NAME_KTOUCH = "K-Touch";
    static final String BRAND_NAME_LEECO = "LeEco";
    static final String BRAND_NAME_LENOVO = "Lenovo";
    static final String BRAND_NAME_LG = "LG";
    static final String BRAND_NAME_MEITU = "Meitu";
    static final String BRAND_NAME_MEIZU = "MEIZU";
    static final String BRAND_NAME_MOTOROLA = "motorola";
    static final String BRAND_NAME_NOKIA = "NOKIA";
    static final String BRAND_NAME_NUBIA = "nubia";
    static final String BRAND_NAME_ONEPLUS = "OnePlus";
    static final String BRAND_NAME_OPPO = "OPPO";
    static final String BRAND_NAME_PHILIPS = "PHILIPS";
    static final String BRAND_NAME_REALME = "realme";
    static final String BRAND_NAME_REDMI = "Redmi";
    static final String BRAND_NAME_SAMSUNG = "Samsung";
    static final String BRAND_NAME_SMARTISAN = "Smartisan";
    static final String BRAND_NAME_SONY = "SONY";
    static final String BRAND_NAME_TRANSSION = "Transsion";
    static final String BRAND_NAME_VIVO = "vivo";
    static final String BRAND_NAME_XIAOMI = "Xiaomi";
    static final String BRAND_NAME_ZTE = "ZTE";
    private static final int BRAND_TYPE_360 = 50733;
    private static final int BRAND_TYPE_ASUS = 2018896;
    private static final int BRAND_TYPE_BLACKSHARK = 344052550;
    private static final int BRAND_TYPE_COOLPAD = -1678088054;
    private static final int BRAND_TYPE_DOOV = 2104242;
    private static final int BRAND_TYPE_GIONEE = 2133055169;
    private static final int BRAND_TYPE_GOOGLE = 2138589785;
    private static final int BRAND_TYPE_HISENSE = -1703827667;
    private static final int BRAND_TYPE_HONOR = 68924490;
    private static final int BRAND_TYPE_HTC = 71863;
    private static final int BRAND_TYPE_HUAWEI = 2141820391;
    private static final int BRAND_TYPE_KTOUCH = -787390691;
    private static final int BRAND_TYPE_LEECO = 73265976;
    private static final int BRAND_TYPE_LENOVO = -2022488749;
    private static final int BRAND_TYPE_LG = 2427;
    private static final int BRAND_TYPE_MEITU = 74224626;
    private static final int BRAND_TYPE_MEIZU = 73239724;
    private static final int BRAND_TYPE_MOTOROLA = -151542385;
    private static final int BRAND_TYPE_NOKIA = 74462530;
    private static final int BRAND_TYPE_NUBIA = 105170387;
    private static final int BRAND_TYPE_ONEPLUS = 343319808;
    private static final int BRAND_TYPE_OPPO = 2432928;
    private static final int BRAND_TYPE_PHILIPS = 116903185;
    private static final int BRAND_TYPE_REALME = -934971466;
    private static final int BRAND_TYPE_REDMI = 78837197;
    private static final int BRAND_TYPE_SAMSUNG = -765372454;
    private static final int BRAND_TYPE_SMARTISAN = 560537600;
    private static final int BRAND_TYPE_SONY = 2551079;
    private static final int BRAND_TYPE_TRANSSION = -1237951171;
    private static final int BRAND_TYPE_VIVO = 3620012;
    private static final int BRAND_TYPE_XIAOMI = -1675632421;
    private static final int BRAND_TYPE_ZTE = 89163;
    static final String CURRENT_BRAND_NAME;
    private static final int CURRENT_BRAND_TYPE;

    static {
        String[] strArr = {"redmi"};
        BRAND_ID_LOWER_CASE_REDMI = strArr;
        String[] strArr2 = {"xiaomi"};
        BRAND_ID_LOWER_CASE_XIAOMI = strArr2;
        String[] strArr3 = {BRAND_NAME_REALME};
        BRAND_ID_LOWER_CASE_REALME = strArr3;
        String[] strArr4 = {"oneplus"};
        BRAND_ID_LOWER_CASE_ONEPLUS = strArr4;
        String[] strArr5 = {"oppo"};
        BRAND_ID_LOWER_CASE_OPPO = strArr5;
        String[] strArr6 = {BRAND_NAME_VIVO};
        BRAND_ID_LOWER_CASE_VIVO = strArr6;
        String[] strArr7 = {"honor"};
        BRAND_ID_LOWER_CASE_HONOR = strArr7;
        String[] strArr8 = {"huawei"};
        BRAND_ID_LOWER_CASE_HUAWEI = strArr8;
        String[] strArr9 = {"meizu"};
        BRAND_ID_LOWER_CASE_MEIZU = strArr9;
        String[] strArr10 = {"samsung"};
        BRAND_ID_LOWER_CASE_SAMSUNG = strArr10;
        String[] strArr11 = {BRAND_NAME_NUBIA};
        BRAND_ID_LOWER_CASE_NUBIA = strArr11;
        String[] strArr12 = {"zte"};
        BRAND_ID_LOWER_CASE_ZTE = strArr12;
        String[] strArr13 = {BRAND_NAME_MOTOROLA};
        BRAND_ID_LOWER_CASE_MOTOROLA = strArr13;
        String[] strArr14 = {"lenovo", "zuk"};
        BRAND_ID_LOWER_CASE_LENOVO = strArr14;
        String[] strArr15 = {"leeco", "letv"};
        BRAND_ID_LOWER_CASE_LEECO = strArr15;
        String[] strArr16 = {"asus"};
        BRAND_ID_LOWER_CASE_ASUS = strArr16;
        String[] strArr17 = {"sony"};
        BRAND_ID_LOWER_CASE_SONY = strArr17;
        String[] strArr18 = {"smartisan", "deltainno"};
        BRAND_ID_LOWER_CASE_SMARTISAN = strArr18;
        String[] strArr19 = {BRAND_NAME_360, "qiku"};
        BRAND_ID_LOWER_CASE_360 = strArr19;
        String[] strArr20 = {"coolpad", "yulong", "cp"};
        BRAND_ID_LOWER_CASE_COOLPAD = strArr20;
        String[] strArr21 = {"lg", "lge"};
        BRAND_ID_LOWER_CASE_LG = strArr21;
        String[] strArr22 = {"htc"};
        BRAND_ID_LOWER_CASE_HTC = strArr22;
        String[] strArr23 = {"gionee", "amigo"};
        BRAND_ID_LOWER_CASE_GIONEE = strArr23;
        String[] strArr24 = {"infinix mobility limited", "itel", "tecno"};
        BRAND_ID_LOWER_CASE_TRANSSION = strArr24;
        String[] strArr25 = {BRAND_NAME_DOOV};
        BRAND_ID_LOWER_CASE_DOOV = strArr25;
        String[] strArr26 = {"philips"};
        BRAND_ID_LOWER_CASE_PHILIPS = strArr26;
        String[] strArr27 = {"blackshark"};
        BRAND_ID_LOWER_CASE_BLACKSHARK = strArr27;
        String[] strArr28 = {"hisense"};
        BRAND_ID_LOWER_CASE_HISENSE = strArr28;
        String[] strArr29 = {"k-touch", "ktouch"};
        BRAND_ID_LOWER_CASE_KTOUCH = strArr29;
        String[] strArr30 = {"meitu"};
        BRAND_ID_LOWER_CASE_MEITU = strArr30;
        String[] strArr31 = {"nokia"};
        BRAND_ID_LOWER_CASE_NOKIA = strArr31;
        String[] strArr32 = {"google"};
        BRAND_ID_LOWER_CASE_GOOGLE = strArr32;
        String lowerCase = Build.BRAND.toLowerCase();
        String lowerCase2 = Build.MANUFACTURER.toLowerCase();
        if (compareBrand(lowerCase, lowerCase2, strArr)) {
            CURRENT_BRAND_TYPE = BRAND_TYPE_REDMI;
            CURRENT_BRAND_NAME = BRAND_NAME_REDMI;
            return;
        }
        if (compareBrand(lowerCase, lowerCase2, strArr2)) {
            CURRENT_BRAND_TYPE = BRAND_TYPE_XIAOMI;
            CURRENT_BRAND_NAME = BRAND_NAME_XIAOMI;
            return;
        }
        if (compareBrand(lowerCase, lowerCase2, strArr3)) {
            CURRENT_BRAND_NAME = BRAND_NAME_REALME;
            CURRENT_BRAND_TYPE = BRAND_TYPE_REALME;
            return;
        }
        if (compareBrand(lowerCase, lowerCase2, strArr4)) {
            CURRENT_BRAND_NAME = BRAND_NAME_ONEPLUS;
            CURRENT_BRAND_TYPE = BRAND_TYPE_ONEPLUS;
            return;
        }
        if (compareBrand(lowerCase, lowerCase2, strArr5)) {
            CURRENT_BRAND_TYPE = BRAND_TYPE_OPPO;
            CURRENT_BRAND_NAME = BRAND_NAME_OPPO;
            return;
        }
        if (compareBrand(lowerCase, lowerCase2, strArr6)) {
            CURRENT_BRAND_NAME = BRAND_NAME_VIVO;
            CURRENT_BRAND_TYPE = BRAND_TYPE_VIVO;
            return;
        }
        if (compareBrand(lowerCase, lowerCase2, strArr7)) {
            CURRENT_BRAND_TYPE = BRAND_TYPE_HONOR;
            CURRENT_BRAND_NAME = BRAND_NAME_HONOR;
            return;
        }
        if (compareBrand(lowerCase, lowerCase2, strArr8)) {
            CURRENT_BRAND_TYPE = BRAND_TYPE_HUAWEI;
            CURRENT_BRAND_NAME = BRAND_NAME_HUAWEI;
            return;
        }
        if (compareBrand(lowerCase, lowerCase2, strArr9)) {
            CURRENT_BRAND_TYPE = BRAND_TYPE_MEIZU;
            CURRENT_BRAND_NAME = BRAND_NAME_MEIZU;
            return;
        }
        if (compareBrand(lowerCase, lowerCase2, strArr10)) {
            CURRENT_BRAND_TYPE = BRAND_TYPE_SAMSUNG;
            CURRENT_BRAND_NAME = BRAND_NAME_SAMSUNG;
            return;
        }
        if (compareBrand(lowerCase, lowerCase2, strArr11)) {
            CURRENT_BRAND_TYPE = BRAND_TYPE_NUBIA;
            CURRENT_BRAND_NAME = BRAND_NAME_NUBIA;
            return;
        }
        if (compareBrand(lowerCase, lowerCase2, strArr12)) {
            CURRENT_BRAND_TYPE = BRAND_TYPE_ZTE;
            CURRENT_BRAND_NAME = BRAND_NAME_ZTE;
            return;
        }
        if (compareBrand(lowerCase, lowerCase2, strArr13)) {
            CURRENT_BRAND_TYPE = BRAND_TYPE_MOTOROLA;
            CURRENT_BRAND_NAME = BRAND_NAME_MOTOROLA;
            return;
        }
        if (compareBrand(lowerCase, lowerCase2, strArr14)) {
            CURRENT_BRAND_TYPE = BRAND_TYPE_LENOVO;
            CURRENT_BRAND_NAME = BRAND_NAME_LENOVO;
            return;
        }
        if (compareBrand(lowerCase, lowerCase2, strArr16)) {
            CURRENT_BRAND_TYPE = BRAND_TYPE_ASUS;
            CURRENT_BRAND_NAME = BRAND_NAME_ASUS;
            return;
        }
        if (compareBrand(lowerCase, lowerCase2, strArr17)) {
            CURRENT_BRAND_TYPE = BRAND_TYPE_SONY;
            CURRENT_BRAND_NAME = BRAND_NAME_SONY;
            return;
        }
        if (compareBrand(lowerCase, lowerCase2, strArr18)) {
            CURRENT_BRAND_TYPE = BRAND_TYPE_SMARTISAN;
            CURRENT_BRAND_NAME = BRAND_NAME_SMARTISAN;
            return;
        }
        if (compareBrand(lowerCase, lowerCase2, strArr15)) {
            CURRENT_BRAND_TYPE = BRAND_TYPE_LEECO;
            CURRENT_BRAND_NAME = BRAND_NAME_LEECO;
            return;
        }
        if (compareBrand(lowerCase, lowerCase2, strArr19)) {
            CURRENT_BRAND_TYPE = BRAND_TYPE_360;
            CURRENT_BRAND_NAME = BRAND_NAME_360;
            return;
        }
        if (compareBrand(lowerCase, lowerCase2, strArr20)) {
            CURRENT_BRAND_TYPE = BRAND_TYPE_COOLPAD;
            CURRENT_BRAND_NAME = BRAND_NAME_COOLPAD;
            return;
        }
        if (compareBrand(lowerCase, lowerCase2, strArr21)) {
            CURRENT_BRAND_TYPE = BRAND_TYPE_LG;
            CURRENT_BRAND_NAME = BRAND_NAME_LG;
            return;
        }
        if (compareBrand(lowerCase, lowerCase2, strArr22)) {
            CURRENT_BRAND_TYPE = BRAND_TYPE_HTC;
            CURRENT_BRAND_NAME = BRAND_NAME_HTC;
            return;
        }
        if (compareBrand(lowerCase, lowerCase2, strArr23)) {
            CURRENT_BRAND_TYPE = BRAND_TYPE_GIONEE;
            CURRENT_BRAND_NAME = BRAND_NAME_GIONEE;
            return;
        }
        if (compareBrand(lowerCase, lowerCase2, strArr24)) {
            CURRENT_BRAND_TYPE = BRAND_TYPE_TRANSSION;
            CURRENT_BRAND_NAME = BRAND_NAME_TRANSSION;
            return;
        }
        if (compareBrand(lowerCase, lowerCase2, strArr25)) {
            CURRENT_BRAND_TYPE = BRAND_TYPE_DOOV;
            CURRENT_BRAND_NAME = BRAND_NAME_DOOV;
            return;
        }
        if (compareBrand(lowerCase, lowerCase2, strArr26)) {
            CURRENT_BRAND_TYPE = BRAND_TYPE_PHILIPS;
            CURRENT_BRAND_NAME = BRAND_NAME_PHILIPS;
            return;
        }
        if (compareBrand(lowerCase, lowerCase2, strArr27)) {
            CURRENT_BRAND_TYPE = BRAND_TYPE_BLACKSHARK;
            CURRENT_BRAND_NAME = BRAND_NAME_BLACKSHARK;
            return;
        }
        if (compareBrand(lowerCase, lowerCase2, strArr28)) {
            CURRENT_BRAND_TYPE = BRAND_TYPE_HISENSE;
            CURRENT_BRAND_NAME = BRAND_NAME_HISENSE;
            return;
        }
        if (compareBrand(lowerCase, lowerCase2, strArr29)) {
            CURRENT_BRAND_TYPE = BRAND_TYPE_KTOUCH;
            CURRENT_BRAND_NAME = BRAND_NAME_KTOUCH;
            return;
        }
        if (compareBrand(lowerCase, lowerCase2, strArr30)) {
            CURRENT_BRAND_TYPE = BRAND_TYPE_MEITU;
            CURRENT_BRAND_NAME = BRAND_NAME_MEITU;
            return;
        }
        if (compareBrand(lowerCase, lowerCase2, strArr31)) {
            CURRENT_BRAND_TYPE = BRAND_TYPE_NOKIA;
            CURRENT_BRAND_NAME = BRAND_NAME_NOKIA;
            return;
        }
        if (compareBrand(lowerCase, lowerCase2, strArr32)) {
            CURRENT_BRAND_TYPE = BRAND_TYPE_GOOGLE;
            CURRENT_BRAND_NAME = BRAND_NAME_GOOGLE;
            return;
        }
        CURRENT_BRAND_TYPE = 0;
        if (!TextUtils.isEmpty(lowerCase)) {
            CURRENT_BRAND_NAME = lowerCase;
        } else if (!TextUtils.isEmpty(lowerCase2)) {
            CURRENT_BRAND_NAME = lowerCase2;
        } else {
            CURRENT_BRAND_NAME = "";
        }
    }

    public static boolean isRedMi() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_REDMI;
    }

    public static boolean isXiaoMi() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_XIAOMI;
    }

    public static boolean isRealMe() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_REALME;
    }

    public static boolean isOnePlus() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_ONEPLUS;
    }

    public static boolean isOppo() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_OPPO;
    }

    public static boolean isVivo() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_VIVO;
    }

    public static boolean isHonor() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_HONOR;
    }

    public static boolean isHuaWei() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_HUAWEI;
    }

    public static boolean isMeiZu() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_MEIZU;
    }

    public static boolean isSamsung() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_SAMSUNG;
    }

    public static boolean isNubia() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_NUBIA;
    }

    public static boolean isZte() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_ZTE;
    }

    public static boolean isMotorola() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_MOTOROLA;
    }

    public static boolean isLenovo() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_LENOVO;
    }

    public static boolean isAsus() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_ASUS;
    }

    public static boolean isSony() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_SONY;
    }

    public static boolean isSmartisan() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_SMARTISAN;
    }

    public static boolean isLeEco() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_LEECO;
    }

    public static boolean is360() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_360;
    }

    public static boolean isCoolPad() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_COOLPAD;
    }

    public static boolean isLg() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_LG;
    }

    public static boolean isHtc() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_HTC;
    }

    public static boolean isGionee() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_GIONEE;
    }

    public static boolean isTranssion() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_TRANSSION;
    }

    public static boolean isDoov() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_DOOV;
    }

    public static boolean isPhilips() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_PHILIPS;
    }

    public static boolean isBlackShark() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_BLACKSHARK;
    }

    public static boolean isHisense() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_HISENSE;
    }

    public static boolean isKTouch() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_KTOUCH;
    }

    public static boolean isMeiTu() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_MEITU;
    }

    public static boolean isNokia() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_NOKIA;
    }

    public static boolean isGoogle() {
        return CURRENT_BRAND_TYPE == BRAND_TYPE_GOOGLE;
    }

    public static String getBrandName() {
        return CURRENT_BRAND_NAME;
    }

    private static boolean compareBrand(String str, String str2, String... strArr) {
        for (String str3 : strArr) {
            if (str.contains(str3) || str2.contains(str3)) {
                return true;
            }
        }
        return false;
    }
}
