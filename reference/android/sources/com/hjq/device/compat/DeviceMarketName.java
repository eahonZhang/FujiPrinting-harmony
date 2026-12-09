package com.hjq.device.compat;

import android.content.Context;
import android.os.Build;
import android.provider.Settings;
import android.text.TextUtils;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/* loaded from: classes.dex */
public final class DeviceMarketName {
    private static final String MARKET_NAME_360 = "ro.qiku.product.devicename";
    private static final String MARKET_NAME_360_UI = "ro.qiku.product.devicename";
    private static final String MARKET_NAME_ASUS = "ro.vendor.asus.product.mkt_name";
    private static final String[] MARKET_NAME_COLOR_OS;
    private static final String MARKET_NAME_EMUI = "ro.config.marketing_name";
    private static final String MARKET_NAME_EUI = "ro.product.letv_name";
    private static final String[] MARKET_NAME_FUNTOUCH_OS;
    private static final String[] MARKET_NAME_H2OS;
    private static final String MARKET_NAME_HARMONY_OS = "ro.config.marketing_name";
    private static final String MARKET_NAME_HUAWEI_OR_HONOR = "ro.config.marketing_name";
    private static final String[] MARKET_NAME_HYPER_OS;
    private static final String MARKET_NAME_LEECO = "ro.product.letv_name";
    private static final String[] MARKET_NAME_LENOVO;
    private static final String MARKET_NAME_MAGIC_OS = "ro.config.marketing_name";
    private static final String MARKET_NAME_MIFAVOR_UI = "ro.product.model";
    private static final String[] MARKET_NAME_MIUI;
    private static final String MARKET_NAME_MODEL = "ro.product.model";
    private static final String MARKET_NAME_MY_OS = "ro.vendor.product.ztename";
    private static final String MARKET_NAME_NEBULA_AI_OS = "ro.vendor.product.ztename";
    private static final String MARKET_NAME_NET = "net.hostname";
    private static final String[] MARKET_NAME_NUBIA;
    private static final String[] MARKET_NAME_NUBIA_UI;
    private static final String[] MARKET_NAME_ONEPLUS_OR_REALME_OR_OPPO;
    private static final String[] MARKET_NAME_ORIGIN_OS;
    private static final String[] MARKET_NAME_OXYGEN_OS;
    private static final String[] MARKET_NAME_REALME_UI;
    private static final String[] MARKET_NAME_RED_MAGIC_OS;
    private static final String MARKET_NAME_ROG_UI = "ro.vendor.asus.product.mkt_name";
    private static final String[] MARKET_NAME_SMARTISAN;
    private static final String[] MARKET_NAME_SMARTISAN_OS;
    private static final String[] MARKET_NAME_VIVO;
    private static final String[] MARKET_NAME_XIAOMI_OR_REDMI;
    private static final String MARKET_NAME_ZTE = "ro.vendor.product.ztename";
    private static final String[] MARKET_NAME_ZUI;
    private static final String[] MARKET_NAME_ZUXOS;
    private static final String MARKET_NAME_ZYT_ON_HARMONY_OS_NEXT = "ro.config.marketing_name";
    private static final Map<String, String> PREFIX_REPLACE_MAP;
    private static boolean sInitMarketName = false;
    private static String sMarketName = "";

    static {
        String[] strArr = {"ro.product.marketname", "ro.product.odm.marketname", "ro.product.vendor.marketname"};
        MARKET_NAME_XIAOMI_OR_REDMI = strArr;
        MARKET_NAME_HYPER_OS = strArr;
        MARKET_NAME_MIUI = strArr;
        String[] strArr2 = {"ro.vendor.oplus.market.enname", "ro.vendor.oplus.market.name", "ro.oppo.market.name"};
        MARKET_NAME_ONEPLUS_OR_REALME_OR_OPPO = strArr2;
        MARKET_NAME_REALME_UI = strArr2;
        MARKET_NAME_COLOR_OS = strArr2;
        String[] strArr3 = {"ro.display.series", "ro.common.soft"};
        MARKET_NAME_H2OS = strArr3;
        MARKET_NAME_OXYGEN_OS = new String[]{strArr2[0], strArr2[1], strArr2[2], strArr3[0], strArr3[1]};
        String[] strArr4 = {"ro.vivo.internet.name", "ro.vivo.market.name"};
        MARKET_NAME_VIVO = strArr4;
        MARKET_NAME_ORIGIN_OS = strArr4;
        MARKET_NAME_FUNTOUCH_OS = strArr4;
        String[] strArr5 = {"persist.sys.devicename", "persist.sys.exif.model", "ro.vendor.product.ztename"};
        MARKET_NAME_NUBIA = strArr5;
        MARKET_NAME_NUBIA_UI = new String[]{strArr5[0], strArr5[1]};
        MARKET_NAME_RED_MAGIC_OS = strArr5;
        String[] strArr6 = {"ro.zuk.product.market", "ro.product.display", "ro.product.en.display"};
        MARKET_NAME_LENOVO = strArr6;
        MARKET_NAME_ZUXOS = strArr6;
        MARKET_NAME_ZUI = strArr6;
        String[] strArr7 = {"net.devicename", "ro.product.codename"};
        MARKET_NAME_SMARTISAN = strArr7;
        MARKET_NAME_SMARTISAN_OS = strArr7;
        HashMap hashMap = new HashMap();
        PREFIX_REPLACE_MAP = hashMap;
        String str = DeviceBrand.isRedMi() ? "Redmi" : "Xiaomi";
        hashMap.put("Mi", str);
        hashMap.put("MI", str);
        hashMap.put("mi", str);
        hashMap.put("小米", str);
        hashMap.put("华为", "HUAWEI");
        hashMap.put("荣耀平板", "HONOR Pad");
        hashMap.put("荣耀", "HONOR");
        hashMap.put("一加", "OnePlus");
        hashMap.put("真我", "realme");
        hashMap.put("meizu", "MEIZU");
        hashMap.put("魅族", "MEIZU");
        hashMap.put("拯救者电竞手机", "Lenovo Legion Phone");
        hashMap.put("拯救者平板", "Lenovo Legion Tab");
        hashMap.put("联想", "Lenovo");
        hashMap.put("努比亚红魔", "nubia RedMagic");
        hashMap.put("红魔", "nubia RedMagic");
        hashMap.put("努比亚", "nubia");
        hashMap.put("中兴", "ZTE");
        hashMap.put("华硕", "ASUS");
        hashMap.put("黑鲨", "BlackShark");
        hashMap.put("锤子", "Smartisan");
        hashMap.put("乐视", "LeEco");
    }

    private DeviceMarketName() {
    }

    public static String getMarketName(Context context) {
        if (!sInitMarketName) {
            sInitMarketName = true;
            initMarketName(context);
        }
        return sMarketName;
    }

    private static void initMarketName(Context context) {
        if (DeviceOs.isHyperOs()) {
            traversalMarketNameSystemPropertyKeys(MARKET_NAME_HYPER_OS);
        } else if (DeviceOs.isMiui()) {
            traversalMarketNameSystemPropertyKeys(MARKET_NAME_MIUI);
        }
        if (TextUtils.isEmpty(sMarketName)) {
            if (DeviceOs.isRealmeUi()) {
                traversalMarketNameSystemPropertyKeys(MARKET_NAME_REALME_UI);
            } else if (DeviceOs.isColorOs()) {
                traversalMarketNameSystemPropertyKeys(MARKET_NAME_COLOR_OS);
            } else if (DeviceOs.isH2Os()) {
                traversalMarketNameSystemPropertyKeys(MARKET_NAME_H2OS);
            } else if (DeviceOs.isOxygenOs()) {
                traversalMarketNameSystemPropertyKeys(MARKET_NAME_OXYGEN_OS);
            }
        }
        if (TextUtils.isEmpty(sMarketName)) {
            if (DeviceOs.isOriginOs()) {
                traversalMarketNameSystemPropertyKeys(MARKET_NAME_ORIGIN_OS);
            } else if (DeviceOs.isFuntouchOs()) {
                traversalMarketNameSystemPropertyKeys(MARKET_NAME_FUNTOUCH_OS);
            }
        }
        if (TextUtils.isEmpty(sMarketName)) {
            if (DeviceOs.isHarmonyOs()) {
                traversalMarketNameSystemPropertyKeys("ro.config.marketing_name");
            } else if (DeviceOs.isHarmonyOsNextAndroidCompatible()) {
                traversalMarketNameSystemPropertyKeys("ro.config.marketing_name");
            } else if (DeviceOs.isMagicOs()) {
                traversalMarketNameSystemPropertyKeys("ro.config.marketing_name");
            } else if (DeviceOs.isEmui()) {
                traversalMarketNameSystemPropertyKeys("ro.config.marketing_name");
            }
        }
        if (TextUtils.isEmpty(sMarketName)) {
            if (DeviceOs.isNebulaAiOs()) {
                traversalMarketNameSystemPropertyKeys("ro.vendor.product.ztename");
            } else if (DeviceOs.isRedMagicOs()) {
                traversalMarketNameSystemPropertyKeys(MARKET_NAME_RED_MAGIC_OS);
            } else if (DeviceOs.isMyOs()) {
                traversalMarketNameSystemPropertyKeys("ro.vendor.product.ztename");
            } else if (DeviceOs.isNubiaUi()) {
                traversalMarketNameSystemPropertyKeys(MARKET_NAME_NUBIA_UI);
            } else if (DeviceOs.isMifavorUi()) {
                traversalMarketNameSystemPropertyKeys("ro.product.model");
            }
        }
        if (TextUtils.isEmpty(sMarketName)) {
            if (DeviceOs.isZuxOs()) {
                traversalMarketNameSystemPropertyKeys(MARKET_NAME_ZUXOS);
            } else if (DeviceOs.isZui()) {
                traversalMarketNameSystemPropertyKeys(MARKET_NAME_ZUI);
            }
        }
        if (TextUtils.isEmpty(sMarketName) && DeviceOs.isRogUi()) {
            traversalMarketNameSystemPropertyKeys("ro.vendor.asus.product.mkt_name");
        }
        if (TextUtils.isEmpty(sMarketName) && DeviceOs.isSmartisanOs()) {
            traversalMarketNameSystemPropertyKeys(MARKET_NAME_SMARTISAN_OS);
        }
        if (TextUtils.isEmpty(sMarketName) && DeviceOs.isEui()) {
            traversalMarketNameSystemPropertyKeys("ro.product.letv_name");
        }
        if (TextUtils.isEmpty(sMarketName) && DeviceOs.is360Ui()) {
            traversalMarketNameSystemPropertyKeys("ro.qiku.product.devicename");
        }
        if (TextUtils.isEmpty(sMarketName) && DeviceOs.isOneUi()) {
            try {
                String string = Settings.Global.getString(context.getContentResolver(), "default_device_name");
                if (isDeviceMarketNameLegitimacy(string)) {
                    retrofitAndSetMarketName(string);
                }
            } catch (Exception unused) {
            }
        }
        if (DeviceBrand.isXiaoMi() || DeviceBrand.isRedMi()) {
            traversalMarketNameSystemPropertyKeys(MARKET_NAME_XIAOMI_OR_REDMI);
        }
        if (TextUtils.isEmpty(sMarketName) && (DeviceBrand.isHuaWei() || DeviceBrand.isHonor())) {
            traversalMarketNameSystemPropertyKeys("ro.config.marketing_name");
        }
        if (TextUtils.isEmpty(sMarketName) && (DeviceBrand.isOnePlus() || DeviceBrand.isRealMe() || DeviceBrand.isOppo())) {
            traversalMarketNameSystemPropertyKeys(MARKET_NAME_ONEPLUS_OR_REALME_OR_OPPO);
        }
        if (TextUtils.isEmpty(sMarketName) && DeviceBrand.isVivo()) {
            traversalMarketNameSystemPropertyKeys(MARKET_NAME_VIVO);
        }
        if (TextUtils.isEmpty(sMarketName) && DeviceBrand.isZte()) {
            traversalMarketNameSystemPropertyKeys("ro.vendor.product.ztename");
        }
        if (TextUtils.isEmpty(sMarketName) && DeviceBrand.isNubia()) {
            traversalMarketNameSystemPropertyKeys(MARKET_NAME_NUBIA);
        }
        if (TextUtils.isEmpty(sMarketName) && DeviceBrand.isLenovo()) {
            traversalMarketNameSystemPropertyKeys(MARKET_NAME_LENOVO);
        }
        if (TextUtils.isEmpty(sMarketName) && DeviceBrand.isAsus()) {
            traversalMarketNameSystemPropertyKeys("ro.vendor.asus.product.mkt_name");
        }
        if (TextUtils.isEmpty(sMarketName) && DeviceBrand.isSmartisan()) {
            traversalMarketNameSystemPropertyKeys(MARKET_NAME_SMARTISAN);
        }
        if (TextUtils.isEmpty(sMarketName) && DeviceBrand.isLeEco()) {
            traversalMarketNameSystemPropertyKeys("ro.product.letv_name");
        }
        if (TextUtils.isEmpty(sMarketName) && DeviceBrand.is360()) {
            traversalMarketNameSystemPropertyKeys("ro.qiku.product.devicename");
        }
        if (TextUtils.isEmpty(sMarketName)) {
            String str = Build.BRAND;
            String str2 = Build.MODEL;
            String str3 = Build.PRODUCT;
            String lowerCase = str.trim().toLowerCase();
            String lowerCase2 = str2.trim().toLowerCase();
            String lowerCase3 = str3.trim().toLowerCase();
            if (!TextUtils.isEmpty(lowerCase)) {
                if (lowerCase2.startsWith(lowerCase) && isDeviceMarketNameLegitimacy(lowerCase2)) {
                    retrofitAndSetMarketName(str2);
                } else if (lowerCase3.startsWith(lowerCase) && isDeviceMarketNameLegitimacy(lowerCase3)) {
                    retrofitAndSetMarketName(str3);
                }
            }
            if (TextUtils.isEmpty(sMarketName)) {
                if (str2.contains(" ") && isDeviceMarketNameLegitimacy(str2)) {
                    retrofitAndSetMarketName(str2);
                } else if (str3.contains(" ") && isDeviceMarketNameLegitimacy(str3)) {
                    retrofitAndSetMarketName(str3);
                }
            }
        }
        if (TextUtils.isEmpty(sMarketName)) {
            String systemPropertyValue = SystemPropertyCompat.getSystemPropertyValue(MARKET_NAME_NET);
            if (systemPropertyValue.matches("^(?i)android")) {
                return;
            }
            if (systemPropertyValue.matches(".+-[a-zA-Z0-9]{10,}$")) {
                systemPropertyValue = systemPropertyValue.replaceFirst("-[a-zA-Z0-9]{10,}$", "");
            }
            if (isDeviceMarketNameLegitimacy(systemPropertyValue)) {
                retrofitAndSetMarketName(systemPropertyValue);
            }
        }
    }

    private static void retrofitAndSetMarketName(String str) {
        if (str == null) {
            str = "";
        }
        String trim = str.trim();
        Iterator<String> it = PREFIX_REPLACE_MAP.keySet().iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            String next = it.next();
            if (trim.startsWith(next)) {
                trim = PREFIX_REPLACE_MAP.get(next) + " " + trim.replaceFirst(next, "").trim();
                break;
            }
        }
        if (DeviceBrand.isHuaWei() && trim.startsWith("nova")) {
            trim = "HUAWEI " + trim;
        }
        if (DeviceBrand.isVivo() && trim.startsWith("iQOO")) {
            trim = "vivo " + trim;
        }
        if (DeviceBrand.isSamsung() && trim.startsWith("Galaxy")) {
            trim = "Samsung " + trim;
        }
        if (DeviceBrand.isMeiZu() && trim.endsWith("_CN")) {
            trim = trim.replace("_CN", " ");
        }
        if (DeviceBrand.isLenovo() && trim.startsWith("Legion")) {
            trim = "Lenovo " + trim;
        }
        if (DeviceBrand.isSmartisan() && trim.startsWith("坚果")) {
            trim = "Smartisan " + trim;
        }
        if (DeviceBrand.isLeEco() && trim.startsWith("乐")) {
            trim = "LeEco Le " + trim.replaceFirst("乐", "").trim();
        }
        if (DeviceBrand.is360() && !trim.startsWith("360")) {
            trim = "360 " + trim;
        }
        if (trim.contains("_")) {
            trim = trim.replace("_", " ");
        }
        if (trim.contains("-")) {
            trim = trim.replace("-", " ");
        }
        if (trim.contains("Pro+")) {
            trim = trim.replace("Pro+", "Pro Plus");
        }
        sMarketName = trim;
    }

    private static boolean isDeviceMarketNameLegitimacy(String str) {
        return (TextUtils.isEmpty(str) || str.matches("[A-Z]{2,3}-[A-Z|0-9]{4}[a-zA-Z|0-9]*") || str.matches("[A-Z0-9]{5,}") || str.matches("[A-Z0-9]{4}-[A-Z0-9]{3,}") || str.matches("[A-Z]{2}\\d{4,}-[A-Z0-9]+")) ? false : true;
    }

    private static void traversalMarketNameSystemPropertyKeys(String... strArr) {
        for (String str : strArr) {
            String systemPropertyValue = SystemPropertyCompat.getSystemPropertyValue(str);
            if (isDeviceMarketNameLegitimacy(systemPropertyValue)) {
                retrofitAndSetMarketName(systemPropertyValue);
                return;
            }
        }
    }
}
