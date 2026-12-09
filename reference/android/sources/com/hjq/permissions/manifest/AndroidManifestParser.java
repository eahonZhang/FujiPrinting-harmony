package com.hjq.permissions.manifest;

import android.content.Context;
import android.content.res.AssetManager;
import android.content.res.XmlResourceParser;
import com.hjq.permissions.manifest.node.ActivityManifestInfo;
import com.hjq.permissions.manifest.node.ApplicationManifestInfo;
import com.hjq.permissions.manifest.node.BroadcastReceiverManifestInfo;
import com.hjq.permissions.manifest.node.IntentFilterManifestInfo;
import com.hjq.permissions.manifest.node.MetaDataManifestInfo;
import com.hjq.permissions.manifest.node.PermissionManifestInfo;
import com.hjq.permissions.manifest.node.ServiceManifestInfo;
import com.hjq.permissions.manifest.node.UsesSdkManifestInfo;
import com.hjq.permissions.tools.PermissionUtils;
import com.hjq.permissions.tools.PermissionVersion;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import org.xmlpull.v1.XmlPullParserException;

/* loaded from: classes.dex */
public final class AndroidManifestParser {
    private static final String ANDROID_MANIFEST_FILE_NAME = "AndroidManifest.xml";
    private static final String ANDROID_NAMESPACE_URI = "http://schemas.android.com/apk/res/android";
    private static final String ATTR_MAX_SDK_VERSION = "maxSdkVersion";
    private static final String ATTR_MIN_SDK_VERSION = "minSdkVersion";
    private static final String ATTR_NAME = "name";
    private static final String ATTR_PACKAGE = "package";
    private static final String ATTR_PERMISSION = "permission";
    private static final String ATTR_REQUEST_LEGACY_EXTERNAL_STORAGE = "requestLegacyExternalStorage";
    private static final String ATTR_RESOURCE = "resource";
    private static final String ATTR_SUPPORTS_PICTURE_IN_PICTURE = "supportsPictureInPicture";
    private static final String ATTR_USES_PERMISSION_FLAGS = "usesPermissionFlags";
    private static final String ATTR_VALUE = "value";
    private static final String TAG_ACTION = "action";
    private static final String TAG_ACTIVITY = "activity";
    private static final String TAG_ACTIVITY_ALIAS = "activity-alias";
    private static final String TAG_APPLICATION = "application";
    private static final String TAG_CATEGORY = "category";
    private static final String TAG_INTENT_FILTER = "intent-filter";
    private static final String TAG_MANIFEST = "manifest";
    private static final String TAG_META_DATA = "meta-data";
    private static final String TAG_QUERIES = "queries";
    private static final String TAG_RECEIVER = "receiver";
    private static final String TAG_SERVICE = "service";
    private static final String TAG_USES_PERMISSION = "uses-permission";
    private static final String TAG_USES_PERMISSION_SDK_23 = "uses-permission-sdk-23";
    private static final String TAG_USES_PERMISSION_SDK_M = "uses-permission-sdk-m";
    private static final String TAG_USES_SDK = "uses-sdk";

    private AndroidManifestParser() {
    }

    public static AndroidManifestInfo getAndroidManifestInfo(Context context) {
        AndroidManifestInfo parseAndroidManifest;
        int findApkPathCookie = findApkPathCookie(context, context.getApplicationInfo().sourceDir);
        AndroidManifestInfo androidManifestInfo = null;
        if (findApkPathCookie == 0) {
            return null;
        }
        try {
            parseAndroidManifest = parseAndroidManifest(context, findApkPathCookie);
        } catch (IOException e) {
            e = e;
        } catch (XmlPullParserException e2) {
            e = e2;
        }
        try {
            if (PermissionUtils.reverseEqualsString(context.getPackageName(), parseAndroidManifest.packageName)) {
                return parseAndroidManifest;
            }
            return null;
        } catch (IOException | XmlPullParserException e3) {
            e = e3;
            androidManifestInfo = parseAndroidManifest;
            e.printStackTrace();
            return androidManifestInfo;
        }
    }

    public static int findApkPathCookie(Context context, String str) {
        AssetManager assets = context.getAssets();
        try {
            if (PermissionVersion.getTargetVersion(context) >= 28 && PermissionVersion.getCurrentVersion() >= 28 && PermissionVersion.getCurrentVersion() < 30) {
                Method declaredMethod = Class.class.getDeclaredMethod("getDeclaredMethod", String.class, Class[].class);
                declaredMethod.setAccessible(true);
                Method method = (Method) declaredMethod.invoke(AssetManager.class, "findCookieForPath", new Class[]{String.class});
                if (method != null) {
                    method.setAccessible(true);
                    Integer num = (Integer) method.invoke(context.getAssets(), str);
                    if (num != null) {
                        return num.intValue();
                    }
                }
            }
            Integer num2 = (Integer) assets.getClass().getDeclaredMethod("addAssetPath", String.class).invoke(assets, str);
            if (num2 != null) {
                return num2.intValue();
            }
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NoSuchMethodException e2) {
            e2.printStackTrace();
        } catch (InvocationTargetException e3) {
            e3.printStackTrace();
        }
        return 0;
    }

    public static AndroidManifestInfo parseAndroidManifest(Context context, int i) throws IOException, XmlPullParserException {
        AndroidManifestInfo androidManifestInfo = new AndroidManifestInfo();
        XmlResourceParser openXmlResourceParser = context.getAssets().openXmlResourceParser(i, ANDROID_MANIFEST_FILE_NAME);
        do {
            try {
                if (openXmlResourceParser.getEventType() == 2) {
                    String name = openXmlResourceParser.getName();
                    if (PermissionUtils.equalsString(TAG_MANIFEST, name)) {
                        androidManifestInfo.packageName = parsePackageFromXml(openXmlResourceParser);
                    }
                    if (PermissionUtils.equalsString(TAG_USES_SDK, name)) {
                        androidManifestInfo.usesSdkInfo = parseUsesSdkFromXml(openXmlResourceParser);
                    }
                    if (PermissionUtils.equalsString(TAG_USES_PERMISSION, name) || PermissionUtils.equalsString(TAG_USES_PERMISSION_SDK_23, name) || PermissionUtils.equalsString(TAG_USES_PERMISSION_SDK_M, name)) {
                        androidManifestInfo.permissionInfoList.add(parsePermissionFromXml(openXmlResourceParser));
                    }
                    if (PermissionUtils.equalsString(TAG_QUERIES, name)) {
                        androidManifestInfo.queriesPackageList.add(parsePackageFromXml(openXmlResourceParser));
                    }
                    if (PermissionUtils.equalsString(TAG_APPLICATION, name)) {
                        androidManifestInfo.applicationInfo = parseApplicationFromXml(openXmlResourceParser);
                    }
                    if (PermissionUtils.equalsString(TAG_ACTIVITY, name) || PermissionUtils.equalsString(TAG_ACTIVITY_ALIAS, name)) {
                        androidManifestInfo.activityInfoList.add(parseActivityFromXml(openXmlResourceParser));
                    }
                    if (PermissionUtils.equalsString("service", name)) {
                        androidManifestInfo.serviceInfoList.add(parseServerFromXml(openXmlResourceParser));
                    }
                    if (PermissionUtils.equalsString(TAG_RECEIVER, name)) {
                        androidManifestInfo.receiverInfoList.add(parseBroadcastReceiverFromXml(openXmlResourceParser));
                    }
                    if (PermissionUtils.equalsString(TAG_META_DATA, name) && androidManifestInfo.applicationInfo != null) {
                        if (androidManifestInfo.applicationInfo.metaDataInfoList == null) {
                            androidManifestInfo.applicationInfo.metaDataInfoList = new ArrayList();
                        }
                        androidManifestInfo.applicationInfo.metaDataInfoList.add(parseMetaDataFromXml(openXmlResourceParser));
                    }
                }
            } catch (Throwable th) {
                if (openXmlResourceParser != null) {
                    try {
                        openXmlResourceParser.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        } while (openXmlResourceParser.next() != 1);
        if (openXmlResourceParser != null) {
            openXmlResourceParser.close();
        }
        return androidManifestInfo;
    }

    private static String parsePackageFromXml(XmlResourceParser xmlResourceParser) {
        String attributeValue = xmlResourceParser.getAttributeValue(null, ATTR_PACKAGE);
        return attributeValue != null ? attributeValue : "";
    }

    private static UsesSdkManifestInfo parseUsesSdkFromXml(XmlResourceParser xmlResourceParser) {
        UsesSdkManifestInfo usesSdkManifestInfo = new UsesSdkManifestInfo();
        usesSdkManifestInfo.minSdkVersion = xmlResourceParser.getAttributeIntValue(ANDROID_NAMESPACE_URI, ATTR_MIN_SDK_VERSION, 0);
        return usesSdkManifestInfo;
    }

    private static PermissionManifestInfo parsePermissionFromXml(XmlResourceParser xmlResourceParser) {
        PermissionManifestInfo permissionManifestInfo = new PermissionManifestInfo();
        permissionManifestInfo.name = xmlResourceParser.getAttributeValue(ANDROID_NAMESPACE_URI, ATTR_NAME);
        permissionManifestInfo.maxSdkVersion = xmlResourceParser.getAttributeIntValue(ANDROID_NAMESPACE_URI, ATTR_MAX_SDK_VERSION, Integer.MAX_VALUE);
        permissionManifestInfo.usesPermissionFlags = xmlResourceParser.getAttributeIntValue(ANDROID_NAMESPACE_URI, ATTR_USES_PERMISSION_FLAGS, 0);
        return permissionManifestInfo;
    }

    private static ApplicationManifestInfo parseApplicationFromXml(XmlResourceParser xmlResourceParser) {
        ApplicationManifestInfo applicationManifestInfo = new ApplicationManifestInfo();
        String attributeValue = xmlResourceParser.getAttributeValue(ANDROID_NAMESPACE_URI, ATTR_NAME);
        if (attributeValue == null) {
            attributeValue = "";
        }
        applicationManifestInfo.name = attributeValue;
        applicationManifestInfo.requestLegacyExternalStorage = xmlResourceParser.getAttributeBooleanValue(ANDROID_NAMESPACE_URI, ATTR_REQUEST_LEGACY_EXTERNAL_STORAGE, false);
        return applicationManifestInfo;
    }

    private static ActivityManifestInfo parseActivityFromXml(XmlResourceParser xmlResourceParser) throws IOException, XmlPullParserException {
        ActivityManifestInfo activityManifestInfo = new ActivityManifestInfo();
        String attributeValue = xmlResourceParser.getAttributeValue(ANDROID_NAMESPACE_URI, ATTR_NAME);
        if (attributeValue == null) {
            attributeValue = "";
        }
        activityManifestInfo.name = attributeValue;
        activityManifestInfo.supportsPictureInPicture = xmlResourceParser.getAttributeBooleanValue(ANDROID_NAMESPACE_URI, ATTR_SUPPORTS_PICTURE_IN_PICTURE, false);
        while (true) {
            int next = xmlResourceParser.next();
            String name = xmlResourceParser.getName();
            if (next != 3 || (!PermissionUtils.equalsString(TAG_ACTIVITY, name) && !PermissionUtils.equalsString(TAG_ACTIVITY_ALIAS, name))) {
                if (next == 2 && PermissionUtils.equalsString(TAG_INTENT_FILTER, name)) {
                    if (activityManifestInfo.intentFilterInfoList == null) {
                        activityManifestInfo.intentFilterInfoList = new ArrayList();
                    }
                    activityManifestInfo.intentFilterInfoList.add(parseIntentFilterFromXml(xmlResourceParser));
                } else if (next == 2 && PermissionUtils.equalsString(TAG_META_DATA, name)) {
                    if (activityManifestInfo.metaDataInfoList == null) {
                        activityManifestInfo.metaDataInfoList = new ArrayList();
                    }
                    activityManifestInfo.metaDataInfoList.add(parseMetaDataFromXml(xmlResourceParser));
                }
            }
        }
        return activityManifestInfo;
    }

    private static ServiceManifestInfo parseServerFromXml(XmlResourceParser xmlResourceParser) throws IOException, XmlPullParserException {
        ServiceManifestInfo serviceManifestInfo = new ServiceManifestInfo();
        String attributeValue = xmlResourceParser.getAttributeValue(ANDROID_NAMESPACE_URI, ATTR_NAME);
        if (attributeValue == null) {
            attributeValue = "";
        }
        serviceManifestInfo.name = attributeValue;
        serviceManifestInfo.permission = xmlResourceParser.getAttributeValue(ANDROID_NAMESPACE_URI, ATTR_PERMISSION);
        while (true) {
            int next = xmlResourceParser.next();
            String name = xmlResourceParser.getName();
            if (next == 3 && PermissionUtils.equalsString("service", name)) {
                return serviceManifestInfo;
            }
            if (next == 2 && PermissionUtils.equalsString(TAG_INTENT_FILTER, name)) {
                if (serviceManifestInfo.intentFilterInfoList == null) {
                    serviceManifestInfo.intentFilterInfoList = new ArrayList();
                }
                serviceManifestInfo.intentFilterInfoList.add(parseIntentFilterFromXml(xmlResourceParser));
            } else if (next == 2 && PermissionUtils.equalsString(TAG_META_DATA, name)) {
                if (serviceManifestInfo.metaDataInfoList == null) {
                    serviceManifestInfo.metaDataInfoList = new ArrayList();
                }
                serviceManifestInfo.metaDataInfoList.add(parseMetaDataFromXml(xmlResourceParser));
            }
        }
    }

    private static BroadcastReceiverManifestInfo parseBroadcastReceiverFromXml(XmlResourceParser xmlResourceParser) throws IOException, XmlPullParserException {
        BroadcastReceiverManifestInfo broadcastReceiverManifestInfo = new BroadcastReceiverManifestInfo();
        String attributeValue = xmlResourceParser.getAttributeValue(ANDROID_NAMESPACE_URI, ATTR_NAME);
        if (attributeValue == null) {
            attributeValue = "";
        }
        broadcastReceiverManifestInfo.name = attributeValue;
        broadcastReceiverManifestInfo.permission = xmlResourceParser.getAttributeValue(ANDROID_NAMESPACE_URI, ATTR_PERMISSION);
        while (true) {
            int next = xmlResourceParser.next();
            String name = xmlResourceParser.getName();
            if (next == 3 && PermissionUtils.equalsString(TAG_RECEIVER, name)) {
                return broadcastReceiverManifestInfo;
            }
            if (next == 2 && PermissionUtils.equalsString(TAG_INTENT_FILTER, name)) {
                if (broadcastReceiverManifestInfo.intentFilterInfoList == null) {
                    broadcastReceiverManifestInfo.intentFilterInfoList = new ArrayList();
                }
                broadcastReceiverManifestInfo.intentFilterInfoList.add(parseIntentFilterFromXml(xmlResourceParser));
            } else if (next == 2 && PermissionUtils.equalsString(TAG_META_DATA, name)) {
                if (broadcastReceiverManifestInfo.metaDataInfoList == null) {
                    broadcastReceiverManifestInfo.metaDataInfoList = new ArrayList();
                }
                broadcastReceiverManifestInfo.metaDataInfoList.add(parseMetaDataFromXml(xmlResourceParser));
            }
        }
    }

    private static IntentFilterManifestInfo parseIntentFilterFromXml(XmlResourceParser xmlResourceParser) throws IOException, XmlPullParserException {
        IntentFilterManifestInfo intentFilterManifestInfo = new IntentFilterManifestInfo();
        while (true) {
            int next = xmlResourceParser.next();
            String name = xmlResourceParser.getName();
            if (next == 3 && PermissionUtils.equalsString(TAG_INTENT_FILTER, name)) {
                return intentFilterManifestInfo;
            }
            if (next == 2) {
                if (PermissionUtils.equalsString(TAG_ACTION, name)) {
                    intentFilterManifestInfo.actionList.add(xmlResourceParser.getAttributeValue(ANDROID_NAMESPACE_URI, ATTR_NAME));
                } else if (PermissionUtils.equalsString(TAG_CATEGORY, name)) {
                    intentFilterManifestInfo.categoryList.add(xmlResourceParser.getAttributeValue(ANDROID_NAMESPACE_URI, ATTR_NAME));
                }
            }
        }
    }

    private static MetaDataManifestInfo parseMetaDataFromXml(XmlResourceParser xmlResourceParser) throws IOException, XmlPullParserException {
        MetaDataManifestInfo metaDataManifestInfo = new MetaDataManifestInfo();
        metaDataManifestInfo.name = xmlResourceParser.getAttributeValue(ANDROID_NAMESPACE_URI, ATTR_NAME);
        metaDataManifestInfo.value = xmlResourceParser.getAttributeValue(ANDROID_NAMESPACE_URI, ATTR_VALUE);
        metaDataManifestInfo.resource = xmlResourceParser.getAttributeResourceValue(ANDROID_NAMESPACE_URI, ATTR_RESOURCE, 0);
        return metaDataManifestInfo;
    }
}
