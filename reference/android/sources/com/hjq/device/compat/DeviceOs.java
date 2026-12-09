package com.hjq.device.compat;

import android.os.Build;
import android.text.TextUtils;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* loaded from: classes.dex */
public final class DeviceOs {
    static final String[] OS_CONDITIONS_EUI_OS;
    static final String[] OS_CONDITIONS_FLYME;
    static final String[] OS_CONDITIONS_HARMONY_OS;
    static final String[] OS_CONDITIONS_HARMONY_OS_NEXT_ANDROID_COMPATIBLE;
    static final String[] OS_CONDITIONS_HYPER_OS;
    static final String[] OS_CONDITIONS_MIUI;
    static final String OS_CONDITIONS_NAME_COLOR_OS_NEW = "ro.build.version.oplusrom";
    static final String[] OS_CONDITIONS_NAME_MAGIC_OS;
    static final String OS_CONDITIONS_NUBIA_UI = "ro.build.nubia.rom.name";
    static final String OS_CONDITIONS_ROG_UI = "ro.asus.rog";
    static final String[] OS_CONDITIONS_SMARTISAN_OS;
    static final String OS_CONDITIONS_VIVO_OS = "ro.vivo.os.build.display.id";
    static final String[] OS_CONDITIONS_ZUI;
    static final String OS_CONDITIONS_ZUX_OS = "ro.config.lgsi.os.name";
    static final String OS_NAME_360_UI = "360UI";
    static final String OS_NAME_COLOR_OS = "ColorOS";
    static final String OS_NAME_EMUI = "EMUI";
    static final String OS_NAME_EUI_OS = "EUI";
    static final String OS_NAME_FLYME = "Flyme";
    static final String OS_NAME_FUNTOUCH_OS = "FuntouchOS";
    static final String OS_NAME_H2_OS = "H2OS";
    static final String OS_NAME_HARMONY_OS = "HarmonyOS";
    static final String OS_NAME_HARMONY_OS_NEXT_ANDROID_COMPATIBLE = "HarmonyOS NEXT AndroidCompatible";
    static final String OS_NAME_HYPER_OS = "HyperOS";
    static final String OS_NAME_MAGIC_OS = "MagicOS";
    static final String OS_NAME_MIFAVOR_UI = "MifavorUI";
    static final String OS_NAME_MIUI = "MIUI";
    static final String OS_NAME_MY_OS = "MyOS";
    static final String OS_NAME_NEBULA_AIOS = "NebulaAIOS";
    static final String OS_NAME_NUBIA_UI = "nubiaUI";
    static final String OS_NAME_ONE_UI = "OneUI";
    static final String OS_NAME_ORIGIN_OS = "OriginOS";
    static final String OS_NAME_OXYGEN_OS = "OxygenOS";
    static final String OS_NAME_REALME_UI = "realmeUI";
    static final String OS_NAME_RED_MAGIC_OS = "RedMagicOS";
    static final String OS_NAME_ROG_UI = "ROGUI";
    static final String OS_NAME_SMARTISAN_OS = "SmartisanOS";
    static final String OS_NAME_ZUI = "ZUI";
    static final String OS_NAME_ZUX_OS = "ZUXOS";
    static final String[] OS_REGION_HYPER_OS;
    static final String[] OS_REGION_MI;
    static final String[] OS_REGION_MIUI;
    static final int OS_TYPE_360_UI = 48757121;
    static final int OS_TYPE_COLOR_OS = -1680767897;
    static final int OS_TYPE_EMUI = 2132284;
    static final int OS_TYPE_EUI_OS = 69017;
    static final int OS_TYPE_FLYME = 67983659;
    static final int OS_TYPE_FUNTOUCH_OS = -294058204;
    static final int OS_TYPE_H2_OS = 2195534;
    static final int OS_TYPE_HARMONY_OS = 1583864138;
    static final int OS_TYPE_HARMONY_OS_NEXT_ANDROID_COMPATIBLE = -182666708;
    static final int OS_TYPE_HYPER_OS = -1248529104;
    static final int OS_TYPE_MAGIC_OS = -1801284559;
    static final int OS_TYPE_MIFAVOR_UI = -203064298;
    static final int OS_TYPE_MIUI = 2366768;
    static final int OS_TYPE_MY_OS = 2412720;
    static final int OS_TYPE_NEBULA_AIOS = -1668450325;
    static final int OS_TYPE_NUBIA_UI = -2010470489;
    static final int OS_TYPE_ONE_UI = 76334938;
    static final int OS_TYPE_ORIGIN_OS = 1443687338;
    static final int OS_TYPE_OXYGEN_OS = -1363277916;
    static final int OS_TYPE_REALME_UI = -859411254;
    static final int OS_TYPE_RED_MAGIC_OS = -417455456;
    static final int OS_TYPE_ROG_UI = 78153150;
    static final int OS_TYPE_SMARTISAN_OS = 1805724132;
    static final int OS_TYPE_ZUI = 89198;
    static final int OS_TYPE_ZUX_OS = 85736225;
    static final String OS_VERSION_HARMONY_OS_NEXT_ANDROID_COMPATIBLE = "ro.sys.anco.product.software.version";
    static final String OS_VERSION_NAME_360_UI = "ro.build.uiversion";
    static final String[] OS_VERSION_NAME_COLOR_OS_NEW;
    static final String OS_VERSION_NAME_COLOR_OS_OLD = "ro.build.version.opporom";
    static final String OS_VERSION_NAME_EMUI = "ro.build.version.emui";
    static final String OS_VERSION_NAME_EUI_OS = "ro.letv.release.version";
    static final String OS_VERSION_NAME_FLYME = "ro.build.display.id";
    static final String OS_VERSION_NAME_FUNTOUCH_OS = "ro.vivo.os.build.display.id";
    static final String OS_VERSION_NAME_H2_OS = "ro.rom.version";
    static final String[] OS_VERSION_NAME_HARMONY_OS;
    static final String OS_VERSION_NAME_HYPER_OS = "ro.mi.os.version.incremental";
    static final String[] OS_VERSION_NAME_MAGIC_OS;
    static final String OS_VERSION_NAME_MIFAVOR_UI = "ro.build.MiFavor_version";
    static final String OS_VERSION_NAME_MIUI = "ro.build.version.incremental";
    static final String OS_VERSION_NAME_NUBIA_UI = "ro.build.nubia.rom.code";
    static final String OS_VERSION_NAME_ONE_UI = "ro.build.version.oneui";
    static final String[] OS_VERSION_NAME_ORIGIN_OS;
    static final String OS_VERSION_NAME_OXYGEN_OS = "ro.oxygen.version";
    static final String OS_VERSION_NAME_REALME_UI = "ro.build.version.realmeui";
    static final String OS_VERSION_NAME_ROG_UI = "ro.build.version.incremental";
    static final String OS_VERSION_NAME_SMARTISAN_OS = "ro.smartisan.version";
    static final String OS_VERSION_NAME_ZTE_OS = "ro.build.display.id";
    static final String OS_VERSION_NAME_ZUI = "ro.com.zui.version";
    static final String[] OS_VERSION_NAME_ZUX_OS;
    static final String OS_VERSION_ZTE_OS = "ro.build.MiFavor_version";
    static final String REGEX_NUMBER = "\\d+";
    static final String REGEX_VERSION_NAME = "\\d+(?:\\.\\d+)+";
    static final String SYSTEM_PROPERTY_BUILD_DISPLAY_ID = "ro.build.display.id";
    static final String SYSTEM_PROPERTY_BUILD_VERSION_INCREMENTAL = "ro.build.version.incremental";
    private static String sCurrentOsName;
    private static int sCurrentOsType;
    private static String sCurrentOsVersionName;

    static {
        String[] strArr = {"ro.miui.build.region", "ro.miui.region", "ro.vendor.miui.region"};
        OS_REGION_MI = strArr;
        String[] strArr2 = {"ro.mi.os.version.name", "ro.mi.os.version.code", OS_VERSION_NAME_HYPER_OS};
        OS_CONDITIONS_HYPER_OS = strArr2;
        OS_REGION_HYPER_OS = strArr;
        String[] strArr3 = {"ro.miui.ui.version.name", "ro.miui.ui.version.code"};
        OS_CONDITIONS_MIUI = strArr3;
        OS_REGION_MIUI = strArr;
        String[] strArr4 = {"ro.build.display.id", "ro.build.display.id.show", "persist.sys.oplus.ota_ver_display", OS_CONDITIONS_NAME_COLOR_OS_NEW, "ro.build.version.oplusrom.confidential"};
        OS_VERSION_NAME_COLOR_OS_NEW = strArr4;
        String[] strArr5 = {"ro.vivo.product.version", "ro.vivo.default.version", "ro.vivo.build.version.incremental", "ro.vivo.product.version.incremental", "ro.vivo.build.version", "ro.vivo.system.product.version", "ro.build.software.version"};
        OS_VERSION_NAME_ORIGIN_OS = strArr5;
        String[] strArr6 = {"msc.config.magic.version", "ro.build.version.magic"};
        OS_CONDITIONS_NAME_MAGIC_OS = strArr6;
        String[] strArr7 = {"ro.product.anco.devicetype", OS_VERSION_HARMONY_OS_NEXT_ANDROID_COMPATIBLE, "ro.product.os.dist.anco.apiversion", "ro.product.os.dist.anco.releasetype"};
        OS_CONDITIONS_HARMONY_OS_NEXT_ANDROID_COMPATIBLE = strArr7;
        String[] strArr8 = {"ro.honor.build.display.id", "persist.sys.hiview.base_version", "ro.comp.hl.product_base_version", "ro.build.display.id"};
        OS_VERSION_NAME_MAGIC_OS = strArr8;
        String[] strArr9 = {"ro.huawei.build.display.id", "ro.comp.hl.product_base_version", "persist.sys.hiview.base_version", "hw_sc.build.platform.version"};
        OS_VERSION_NAME_HARMONY_OS = strArr9;
        String[] strArr10 = {"ro.build.ohos.devicetype", "persist.sys.ohos.osd.cloud.switch"};
        OS_CONDITIONS_HARMONY_OS = strArr10;
        OS_CONDITIONS_FLYME = new String[]{"ro.flyme.published", "ro.flyme.version.id"};
        OS_CONDITIONS_SMARTISAN_OS = new String[]{"ro.smartisan.sa", OS_VERSION_NAME_SMARTISAN_OS};
        OS_CONDITIONS_EUI_OS = new String[]{OS_VERSION_NAME_EUI_OS, "ro.letv.release.version_date", "ro.product.letv_model", "ro.product.letv_name", "sys.letv.fmodelaid", "persist.sys.leui.bootreason", "ro.config.leui_ringtone_slot2", "ro.leui_oem_unlock_enable"};
        OS_VERSION_NAME_ZUX_OS = new String[]{"ro.config.lgsi.fp.incremental", "ro.config.lgsi.os.version"};
        OS_CONDITIONS_ZUI = new String[]{OS_VERSION_NAME_ZUI, "ro.zui.version.status", "ro.zui.hardware.displayid", "persist.radio.zui.feature", "ro.config.zuisdk.enabled"};
        if (SystemPropertyCompat.isSystemPropertyAnyOneExist(strArr2)) {
            sCurrentOsType = OS_TYPE_HYPER_OS;
            sCurrentOsName = OS_NAME_HYPER_OS;
            sCurrentOsVersionName = getBestVersionNameBySystemProperties(OS_VERSION_NAME_HYPER_OS);
        } else if (SystemPropertyCompat.isSystemPropertyAnyOneExist(strArr3)) {
            sCurrentOsType = OS_TYPE_MIUI;
            sCurrentOsName = OS_NAME_MIUI;
            sCurrentOsVersionName = getBestVersionNameBySystemProperties("ro.build.version.incremental");
        }
        if (sCurrentOsName == null) {
            String systemPropertyValue = SystemPropertyCompat.getSystemPropertyValue(OS_VERSION_NAME_REALME_UI);
            if (!TextUtils.isEmpty(systemPropertyValue)) {
                sCurrentOsType = OS_TYPE_REALME_UI;
                sCurrentOsName = OS_NAME_REALME_UI;
                sCurrentOsVersionName = getBestVersionNameByText(systemPropertyValue);
            } else if (SystemPropertyCompat.isSystemPropertyExist(OS_CONDITIONS_NAME_COLOR_OS_NEW)) {
                sCurrentOsType = OS_TYPE_COLOR_OS;
                sCurrentOsName = OS_NAME_COLOR_OS;
                sCurrentOsVersionName = getBestVersionNameBySystemProperties(strArr4);
            } else {
                String systemPropertyValue2 = SystemPropertyCompat.getSystemPropertyValue(OS_VERSION_NAME_COLOR_OS_OLD);
                if (!TextUtils.isEmpty(systemPropertyValue2)) {
                    sCurrentOsType = OS_TYPE_COLOR_OS;
                    sCurrentOsName = OS_NAME_COLOR_OS;
                    sCurrentOsVersionName = getBestVersionNameByText(systemPropertyValue2);
                }
            }
        }
        if (sCurrentOsName == null) {
            String systemPropertyValue3 = SystemPropertyCompat.getSystemPropertyValue("ro.vivo.os.build.display.id");
            if (!TextUtils.isEmpty(systemPropertyValue3)) {
                if (systemPropertyValue3.toLowerCase().contains("origin")) {
                    sCurrentOsType = OS_TYPE_ORIGIN_OS;
                    sCurrentOsName = OS_NAME_ORIGIN_OS;
                    sCurrentOsVersionName = getBestVersionNameBySystemProperties(strArr5);
                } else if (systemPropertyValue3.toLowerCase().contains("funtouch")) {
                    sCurrentOsType = OS_TYPE_FUNTOUCH_OS;
                    sCurrentOsName = OS_NAME_FUNTOUCH_OS;
                    sCurrentOsVersionName = getBestVersionNameBySystemProperties("ro.vivo.os.build.display.id");
                }
            }
        }
        if (sCurrentOsName == null && SystemPropertyCompat.isSystemPropertyAnyOneExist(strArr6)) {
            sCurrentOsType = OS_TYPE_MAGIC_OS;
            sCurrentOsName = OS_NAME_MAGIC_OS;
            sCurrentOsVersionName = getBestVersionNameBySystemProperties(strArr8);
        }
        if (sCurrentOsName == null && SystemPropertyCompat.isSystemPropertyAnyOneExist(strArr7)) {
            sCurrentOsType = OS_TYPE_HARMONY_OS_NEXT_ANDROID_COMPATIBLE;
            sCurrentOsName = OS_NAME_HARMONY_OS_NEXT_ANDROID_COMPATIBLE;
            sCurrentOsVersionName = getBestVersionNameBySystemProperties(OS_VERSION_HARMONY_OS_NEXT_ANDROID_COMPATIBLE);
        }
        if (sCurrentOsName == null && SystemPropertyCompat.isSystemPropertyAnyOneExist(strArr10)) {
            sCurrentOsType = OS_TYPE_HARMONY_OS;
            sCurrentOsName = OS_NAME_HARMONY_OS;
            sCurrentOsVersionName = getBestVersionNameBySystemProperties(strArr9);
        }
        if (sCurrentOsName == null) {
            String systemPropertyValue4 = SystemPropertyCompat.getSystemPropertyValue(OS_VERSION_NAME_EMUI);
            if (!TextUtils.isEmpty(systemPropertyValue4) && systemPropertyValue4.toLowerCase().contains("emotionui")) {
                sCurrentOsType = OS_TYPE_EMUI;
                sCurrentOsName = OS_NAME_EMUI;
                sCurrentOsVersionName = getBestVersionNameByText(systemPropertyValue4);
            }
        }
        if (sCurrentOsName == null) {
            String systemPropertyValue5 = SystemPropertyCompat.getSystemPropertyValue(OS_VERSION_NAME_ONE_UI);
            if (!TextUtils.isEmpty(systemPropertyValue5)) {
                sCurrentOsType = OS_TYPE_ONE_UI;
                sCurrentOsName = OS_NAME_ONE_UI;
                if (systemPropertyValue5.matches(REGEX_NUMBER)) {
                    try {
                        sCurrentOsVersionName = getOneUiVersionNameByVersionCode(Integer.parseInt(systemPropertyValue5));
                    } catch (Exception unused) {
                    }
                } else if (systemPropertyValue5.matches(REGEX_VERSION_NAME)) {
                    sCurrentOsVersionName = systemPropertyValue5;
                }
            }
            if (sCurrentOsName == null || TextUtils.isEmpty(sCurrentOsVersionName)) {
                try {
                    Field declaredField = Build.VERSION.class.getDeclaredField("SEM_PLATFORM_INT");
                    declaredField.setAccessible(true);
                    int i = declaredField.getInt(null);
                    sCurrentOsType = OS_TYPE_ONE_UI;
                    sCurrentOsName = OS_NAME_ONE_UI;
                    if (i >= 90000) {
                        sCurrentOsVersionName = getOneUiVersionNameByVersionCode(i - 90000);
                    }
                } catch (Exception unused2) {
                }
            }
        }
        if (sCurrentOsName == null) {
            String systemPropertyValue6 = SystemPropertyCompat.getSystemPropertyValue(OS_VERSION_NAME_OXYGEN_OS);
            if (!TextUtils.isEmpty(systemPropertyValue6)) {
                sCurrentOsType = OS_TYPE_OXYGEN_OS;
                sCurrentOsName = OS_NAME_OXYGEN_OS;
                sCurrentOsVersionName = getBestVersionNameByText(systemPropertyValue6);
            }
        }
        if (sCurrentOsName == null) {
            String systemPropertyValue7 = SystemPropertyCompat.getSystemPropertyValue(OS_VERSION_NAME_H2_OS);
            if (!TextUtils.isEmpty(systemPropertyValue7)) {
                sCurrentOsType = OS_TYPE_H2_OS;
                sCurrentOsName = OS_NAME_H2_OS;
                sCurrentOsVersionName = getBestVersionNameByText(systemPropertyValue7);
            }
        }
        if (sCurrentOsName == null && SystemPropertyCompat.isSystemPropertyAnyOneExist(OS_CONDITIONS_FLYME)) {
            sCurrentOsType = OS_TYPE_FLYME;
            sCurrentOsName = OS_NAME_FLYME;
            sCurrentOsVersionName = getBestVersionNameBySystemProperties("ro.build.display.id");
        }
        if (sCurrentOsName == null && SystemPropertyCompat.isSystemPropertyExist("ro.build.MiFavor_version")) {
            String systemPropertyValue8 = SystemPropertyCompat.getSystemPropertyValue("ro.build.display.id");
            if (!TextUtils.isEmpty(systemPropertyValue8)) {
                String lowerCase = systemPropertyValue8.toLowerCase();
                if (lowerCase.contains("nebulaaios")) {
                    sCurrentOsType = OS_TYPE_NEBULA_AIOS;
                    sCurrentOsName = OS_NAME_NEBULA_AIOS;
                    sCurrentOsVersionName = getBestVersionNameByText(systemPropertyValue8);
                } else if (lowerCase.contains("redmagicos")) {
                    sCurrentOsType = OS_TYPE_RED_MAGIC_OS;
                    sCurrentOsName = OS_NAME_RED_MAGIC_OS;
                    sCurrentOsVersionName = getBestVersionNameByText(systemPropertyValue8);
                } else if (lowerCase.contains("myos")) {
                    sCurrentOsType = OS_TYPE_MY_OS;
                    sCurrentOsName = OS_NAME_MY_OS;
                    sCurrentOsVersionName = getBestVersionNameByText(systemPropertyValue8);
                } else if (lowerCase.contains("zte")) {
                    sCurrentOsType = OS_TYPE_MIFAVOR_UI;
                    sCurrentOsName = OS_NAME_MIFAVOR_UI;
                    sCurrentOsVersionName = getBestVersionNameBySystemProperties("ro.build.MiFavor_version");
                }
            }
        }
        if (sCurrentOsName == null) {
            String systemPropertyValue9 = SystemPropertyCompat.getSystemPropertyValue(OS_CONDITIONS_NUBIA_UI);
            if (!TextUtils.isEmpty(systemPropertyValue9) && systemPropertyValue9.toLowerCase().contains("nubiaui")) {
                sCurrentOsType = OS_TYPE_NUBIA_UI;
                sCurrentOsName = OS_NAME_NUBIA_UI;
                sCurrentOsVersionName = getBestVersionNameBySystemProperties(OS_VERSION_NAME_NUBIA_UI);
                if (Build.VERSION.SDK_INT >= 27 && extractBigVersionCodeByText(Build.VERSION.RELEASE) - getOsBigVersionCode() >= 5) {
                    sCurrentOsType = OS_TYPE_RED_MAGIC_OS;
                    sCurrentOsName = OS_NAME_RED_MAGIC_OS;
                }
            }
        }
        if (sCurrentOsName == null) {
            String systemPropertyValue10 = SystemPropertyCompat.getSystemPropertyValue(OS_CONDITIONS_ZUX_OS);
            if (!TextUtils.isEmpty(systemPropertyValue10) && systemPropertyValue10.toLowerCase().contains("zuxos")) {
                sCurrentOsType = OS_TYPE_ZUX_OS;
                sCurrentOsName = OS_NAME_ZUX_OS;
                sCurrentOsVersionName = getBestVersionNameBySystemProperties(OS_VERSION_NAME_ZUX_OS);
            } else if (SystemPropertyCompat.isSystemPropertyAnyOneExist(OS_CONDITIONS_ZUI)) {
                sCurrentOsType = OS_TYPE_ZUI;
                sCurrentOsName = OS_NAME_ZUI;
                sCurrentOsVersionName = getBestVersionNameBySystemProperties(OS_VERSION_NAME_ZUI);
            }
        }
        if (sCurrentOsName == null && SystemPropertyCompat.isSystemPropertyExist(OS_CONDITIONS_ROG_UI)) {
            sCurrentOsType = OS_TYPE_ROG_UI;
            sCurrentOsName = OS_NAME_ROG_UI;
            sCurrentOsVersionName = getBestVersionNameBySystemProperties("ro.build.version.incremental");
        }
        if (sCurrentOsName == null && SystemPropertyCompat.isSystemPropertyAnyOneExist(OS_CONDITIONS_SMARTISAN_OS)) {
            sCurrentOsType = OS_TYPE_SMARTISAN_OS;
            sCurrentOsName = OS_NAME_SMARTISAN_OS;
            sCurrentOsVersionName = getBestVersionNameBySystemProperties(OS_VERSION_NAME_SMARTISAN_OS);
        }
        if (sCurrentOsName == null && SystemPropertyCompat.isSystemPropertyAnyOneExist(OS_CONDITIONS_EUI_OS)) {
            sCurrentOsType = OS_TYPE_EUI_OS;
            sCurrentOsName = OS_NAME_EUI_OS;
            sCurrentOsVersionName = getBestVersionNameBySystemProperties(OS_VERSION_NAME_EUI_OS);
        }
        if (sCurrentOsName == null) {
            String systemPropertyValue11 = SystemPropertyCompat.getSystemPropertyValue(OS_VERSION_NAME_360_UI);
            if (!TextUtils.isEmpty(systemPropertyValue11) && systemPropertyValue11.toLowerCase().contains("360ui")) {
                sCurrentOsType = OS_TYPE_360_UI;
                sCurrentOsName = OS_NAME_360_UI;
                sCurrentOsVersionName = getBestVersionNameByText(systemPropertyValue11);
            }
        }
        if (sCurrentOsName == null) {
            try {
                Class<?> cls = Class.forName("com.huawei.system.BuildEx");
                Method method = cls.getMethod("getOsBrand", new Class[0]);
                method.setAccessible(true);
                Object invoke = method.invoke(cls, new Object[0]);
                if (invoke != null && String.valueOf(invoke).toLowerCase().contains("harmony")) {
                    sCurrentOsType = OS_TYPE_HARMONY_OS;
                    sCurrentOsName = OS_NAME_HARMONY_OS;
                    sCurrentOsVersionName = getBestVersionNameBySystemProperties(OS_VERSION_NAME_HARMONY_OS);
                }
            } catch (Exception unused3) {
            }
        }
        if (sCurrentOsName == null) {
            sCurrentOsName = "";
        }
        if (sCurrentOsVersionName == null) {
            sCurrentOsVersionName = "";
        }
    }

    private DeviceOs() {
    }

    public static boolean isHyperOs() {
        return sCurrentOsType == OS_TYPE_HYPER_OS;
    }

    public static boolean isHyperOsByChina() {
        if (!isHyperOs()) {
            return false;
        }
        for (String str : SystemPropertyCompat.getSystemPropertyValues(OS_REGION_HYPER_OS)) {
            if (str.equalsIgnoreCase("cn")) {
                return true;
            }
        }
        return false;
    }

    public static boolean isHyperOsByGlobal() {
        if (!isHyperOs()) {
            return false;
        }
        for (String str : SystemPropertyCompat.getSystemPropertyValues(OS_REGION_HYPER_OS)) {
            if (str.equalsIgnoreCase("global")) {
                return true;
            }
        }
        return false;
    }

    public static boolean isHyperOsOptimization() {
        return isXiaoMiSystemOptimization();
    }

    public static boolean isMiui() {
        return sCurrentOsType == OS_TYPE_MIUI;
    }

    public static boolean isMiuiByChina() {
        if (!isMiui()) {
            return false;
        }
        for (String str : SystemPropertyCompat.getSystemPropertyValues(OS_REGION_MIUI)) {
            if (str.equalsIgnoreCase("cn")) {
                return true;
            }
        }
        return false;
    }

    public static boolean isMiuiByGlobal() {
        if (!isMiui()) {
            return false;
        }
        for (String str : SystemPropertyCompat.getSystemPropertyValues(OS_REGION_MIUI)) {
            if (str.equalsIgnoreCase("global")) {
                return true;
            }
        }
        return false;
    }

    public static boolean isMiuiOptimization() {
        return isXiaoMiSystemOptimization();
    }

    private static boolean isXiaoMiSystemOptimization() {
        try {
            Class<?> cls = Class.forName("android.os.SystemProperties");
            String valueOf = String.valueOf(cls.getMethod("get", String.class, String.class).invoke(cls, "ro.miui.cts", ""));
            Method method = cls.getMethod("getBoolean", String.class, Boolean.TYPE);
            Object[] objArr = new Object[2];
            objArr[0] = "persist.sys.miui_optimization";
            objArr[1] = Boolean.valueOf("1".equals(valueOf) ? false : true);
            return Boolean.parseBoolean(String.valueOf(method.invoke(cls, objArr)));
        } catch (Exception unused) {
            return true;
        }
    }

    public static boolean isRealmeUi() {
        return sCurrentOsType == OS_TYPE_REALME_UI;
    }

    public static boolean isColorOs() {
        return sCurrentOsType == OS_TYPE_COLOR_OS;
    }

    public static boolean isOriginOs() {
        return sCurrentOsType == OS_TYPE_ORIGIN_OS;
    }

    public static boolean isFuntouchOs() {
        return sCurrentOsType == OS_TYPE_FUNTOUCH_OS;
    }

    public static boolean isMagicOs() {
        return sCurrentOsType == OS_TYPE_MAGIC_OS;
    }

    public static boolean isHarmonyOs() {
        return sCurrentOsType == OS_TYPE_HARMONY_OS;
    }

    public static boolean isZytOnHarmonyOsNext() {
        return isHarmonyOsNextAndroidCompatible();
    }

    public static boolean isHarmonyOsNextAndroidCompatible() {
        return sCurrentOsType == OS_TYPE_HARMONY_OS_NEXT_ANDROID_COMPATIBLE;
    }

    public static boolean isEmui() {
        return sCurrentOsType == OS_TYPE_EMUI;
    }

    public static boolean isOneUi() {
        return sCurrentOsType == OS_TYPE_ONE_UI;
    }

    public static boolean isOxygenOs() {
        return sCurrentOsType == OS_TYPE_OXYGEN_OS;
    }

    public static boolean isH2Os() {
        return sCurrentOsType == OS_TYPE_H2_OS;
    }

    public static boolean isFlyme() {
        return sCurrentOsType == OS_TYPE_FLYME;
    }

    public static boolean isRedMagicOs() {
        return sCurrentOsType == OS_TYPE_RED_MAGIC_OS;
    }

    public static boolean isNebulaAiOs() {
        return sCurrentOsType == OS_TYPE_NEBULA_AIOS;
    }

    public static boolean isMyOs() {
        return sCurrentOsType == OS_TYPE_MY_OS;
    }

    public static boolean isMifavorUi() {
        return sCurrentOsType == OS_TYPE_MIFAVOR_UI;
    }

    public static boolean isSmartisanOs() {
        return sCurrentOsType == OS_TYPE_SMARTISAN_OS;
    }

    public static boolean isEui() {
        return sCurrentOsType == OS_TYPE_EUI_OS;
    }

    public static boolean isZuxOs() {
        return sCurrentOsType == OS_TYPE_ZUX_OS;
    }

    public static boolean isZui() {
        return sCurrentOsType == OS_TYPE_ZUI;
    }

    public static boolean isNubiaUi() {
        return sCurrentOsType == OS_TYPE_NUBIA_UI;
    }

    public static boolean isRogUi() {
        return sCurrentOsType == OS_TYPE_ROG_UI;
    }

    public static boolean is360Ui() {
        return sCurrentOsType == OS_TYPE_360_UI;
    }

    public static String getOsName() {
        String str = sCurrentOsName;
        return str != null ? str : "";
    }

    public static String getOsVersionName() {
        String str = sCurrentOsVersionName;
        return str != null ? str : "";
    }

    public static int getOsBigVersionCode() {
        return extractBigVersionCodeByText(getOsVersionName());
    }

    private static String getBestVersionNameBySystemProperties(String... strArr) {
        for (String str : strArr) {
            String extractVersionNameByText = extractVersionNameByText(SystemPropertyCompat.getSystemPropertyValue(str));
            if (!TextUtils.isEmpty(extractVersionNameByText)) {
                return extractVersionNameByText;
            }
        }
        for (String str2 : strArr) {
            int extractNumberByText = extractNumberByText(SystemPropertyCompat.getSystemPropertyValue(str2));
            if (extractNumberByText > 0) {
                return extractNumberByText + ".0";
            }
        }
        return "";
    }

    private static String getBestVersionNameByText(String str) {
        String extractVersionNameByText = extractVersionNameByText(str);
        if (!TextUtils.isEmpty(extractVersionNameByText)) {
            return extractVersionNameByText;
        }
        int extractNumberByText = extractNumberByText(str);
        if (extractNumberByText <= 0) {
            return "";
        }
        return extractNumberByText + ".0";
    }

    private static String getOneUiVersionNameByVersionCode(int i) {
        int i2 = i / 10000;
        int i3 = i % 10000;
        int i4 = i % 100;
        if (i4 > 0) {
            return i2 + "." + (i3 / 100) + "." + i4;
        }
        return i2 + "." + (i3 / 100);
    }

    private static String extractVersionNameByText(String str) {
        String group;
        if (TextUtils.isEmpty(str)) {
            return "";
        }
        Matcher matcher = Pattern.compile("(\\d+(?:\\.\\d+)+)").matcher(str);
        return (!matcher.find() || matcher.groupCount() <= 0 || (group = matcher.group(1)) == null) ? "" : group;
    }

    private static int extractNumberByText(String str) {
        String group;
        Matcher matcher = Pattern.compile("(\\d+)").matcher(str);
        if (!matcher.find() || matcher.groupCount() <= 0 || (group = matcher.group(1)) == null) {
            return 0;
        }
        try {
            return Integer.parseInt(group);
        } catch (Exception unused) {
            return 0;
        }
    }

    private static int extractBigVersionCodeByText(String str) {
        if (str != null && !str.isEmpty()) {
            String[] split = str.split("\\.");
            if (split.length == 0) {
                return -1;
            }
            try {
                return Integer.parseInt(split[0]);
            } catch (Exception unused) {
            }
        }
        return -1;
    }
}
