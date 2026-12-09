package com.tencent.bugly.proguard;

import android.content.Context;
import android.os.Process;
import android.os.SystemClock;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.URL;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/* compiled from: BUGLY */
/* loaded from: classes.dex */
public final class af {
    static af a;
    protected Context b;
    public Map<String, String> c = null;

    /* JADX INFO: Access modifiers changed from: package-private */
    public af(Context context) {
        this.b = context;
    }

    /* JADX WARN: Removed duplicated region for block: B:69:0x0177 A[Catch: all -> 0x016a, TRY_LEAVE, TryCatch #6 {all -> 0x016a, blocks: (B:23:0x009c, B:25:0x00b3, B:28:0x00c4, B:38:0x00c2, B:79:0x00ed, B:98:0x00f5, B:85:0x0120, B:88:0x012b, B:51:0x0148, B:54:0x0155, B:67:0x0171, B:69:0x0177), top: B:22:0x009c }] */
    /* JADX WARN: Unreachable blocks removed: 2, instructions: 2 */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public final byte[] a(String str, byte[] bArr, aj ajVar, Map<String, String> map) {
        int i;
        Throwable th;
        Object[] objArr;
        byte[] bArr2 = null;
        int i2 = 0;
        if (str == null) {
            al.e("Failed for no URL.", new Object[0]);
            return null;
        }
        long length = bArr == null ? 0L : bArr.length;
        int i3 = 1;
        al.c("request: %s, send: %d (pid=%d | tid=%d)", str, Long.valueOf(length), Integer.valueOf(Process.myPid()), Integer.valueOf(Process.myTid()));
        String str2 = str;
        int i4 = 0;
        int i5 = 0;
        boolean z = false;
        while (i4 <= 0 && i5 <= 0) {
            if (z) {
                i = i4;
                z = false;
            } else {
                int i6 = i4 + 1;
                if (i6 > i3) {
                    al.c("try time: ".concat(String.valueOf(i6)), new Object[i2]);
                    SystemClock.sleep(new Random(System.currentTimeMillis()).nextInt(10000) + 10000);
                }
                i = i6;
            }
            String c = ab.c(this.b);
            if (c == null) {
                al.d("Failed to request for network not avail", new Object[i2]);
            } else {
                ajVar.a(length);
                HttpURLConnection a2 = a(str2, bArr, c, map);
                if (a2 != null) {
                    try {
                        try {
                            int responseCode = a2.getResponseCode();
                            al.c("response code ".concat(String.valueOf(responseCode)), new Object[i2]);
                            if (responseCode == 200) {
                                this.c = a(a2);
                                byte[] b = b(a2);
                                ajVar.b(b == null ? 0L : b.length);
                                try {
                                    a2.disconnect();
                                } catch (Throwable th2) {
                                    if (!al.a(th2)) {
                                        th2.printStackTrace();
                                    }
                                }
                                return b;
                            }
                            if (responseCode == 301 || responseCode == 302 || responseCode == 303 || responseCode == 307) {
                                try {
                                    String headerField = a2.getHeaderField("Location");
                                    if (headerField == null) {
                                        try {
                                            al.e("Failed to redirect: %d".concat(String.valueOf(responseCode)), new Object[0]);
                                            try {
                                                a2.disconnect();
                                                return null;
                                            } catch (Throwable th3) {
                                                if (al.a(th3)) {
                                                    return null;
                                                }
                                                th3.printStackTrace();
                                                return null;
                                            }
                                        } catch (IOException e) {
                                            e = e;
                                            z = true;
                                            if (!al.a(e)) {
                                                e.printStackTrace();
                                            }
                                            try {
                                                a2.disconnect();
                                            } catch (Throwable th4) {
                                                th = th4;
                                                if (al.a(th)) {
                                                }
                                                th.printStackTrace();
                                            }
                                            i4 = i;
                                            bArr2 = null;
                                            i2 = 0;
                                            i3 = 1;
                                        }
                                    } else {
                                        i5++;
                                        try {
                                            objArr = new Object[2];
                                            objArr[0] = Integer.valueOf(responseCode);
                                        } catch (IOException e2) {
                                            e = e2;
                                        }
                                        try {
                                            objArr[1] = headerField;
                                            al.c("redirect code: %d ,to:%s", objArr);
                                            str2 = headerField;
                                            i = 0;
                                            z = true;
                                        } catch (IOException e3) {
                                            e = e3;
                                            str2 = headerField;
                                            i = 0;
                                            z = true;
                                            if (!al.a(e)) {
                                            }
                                            a2.disconnect();
                                            i4 = i;
                                            bArr2 = null;
                                            i2 = 0;
                                            i3 = 1;
                                        }
                                    }
                                } catch (IOException e4) {
                                    e = e4;
                                }
                            }
                            try {
                                long contentLength = a2.getContentLength();
                                if (contentLength < 0) {
                                    contentLength = 0;
                                }
                                ajVar.b(contentLength);
                                try {
                                    a2.disconnect();
                                } catch (Throwable th5) {
                                    th = th5;
                                    if (al.a(th)) {
                                    }
                                    th.printStackTrace();
                                }
                            } catch (IOException e5) {
                                e = e5;
                                if (!al.a(e)) {
                                }
                                a2.disconnect();
                                i4 = i;
                                bArr2 = null;
                                i2 = 0;
                                i3 = 1;
                            }
                        } finally {
                        }
                    } catch (IOException e6) {
                        e = e6;
                    }
                } else {
                    al.c("Failed to execute post.", new Object[0]);
                    ajVar.b(0L);
                }
            }
            i4 = i;
            bArr2 = null;
            i2 = 0;
            i3 = 1;
        }
        return bArr2;
    }

    private static Map<String, String> a(HttpURLConnection httpURLConnection) {
        HashMap hashMap = new HashMap();
        Map<String, List<String>> headerFields = httpURLConnection.getHeaderFields();
        if (headerFields == null || headerFields.size() == 0) {
            return null;
        }
        for (String str : headerFields.keySet()) {
            List<String> list = headerFields.get(str);
            if (list.size() > 0) {
                hashMap.put(str, list.get(0));
            }
        }
        return hashMap;
    }

    private static byte[] b(HttpURLConnection httpURLConnection) {
        BufferedInputStream bufferedInputStream;
        if (httpURLConnection == null) {
            return null;
        }
        try {
            bufferedInputStream = new BufferedInputStream(httpURLConnection.getInputStream());
            try {
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                byte[] bArr = new byte[1024];
                while (true) {
                    int read = bufferedInputStream.read(bArr);
                    if (read <= 0) {
                        break;
                    }
                    byteArrayOutputStream.write(bArr, 0, read);
                }
                byteArrayOutputStream.flush();
                byte[] byteArray = byteArrayOutputStream.toByteArray();
                try {
                    bufferedInputStream.close();
                } catch (Throwable th) {
                    th.printStackTrace();
                }
                return byteArray;
            } catch (Throwable th2) {
                th = th2;
                try {
                    if (!al.a(th)) {
                        th.printStackTrace();
                    }
                    return null;
                } finally {
                    if (bufferedInputStream != null) {
                        try {
                            bufferedInputStream.close();
                        } catch (Throwable th3) {
                            th3.printStackTrace();
                        }
                    }
                }
            }
        } catch (Throwable th4) {
            th = th4;
            bufferedInputStream = null;
        }
    }

    private static HttpURLConnection a(String str, byte[] bArr, String str2, Map<String, String> map) {
        if (str == null) {
            al.e("destUrl is null.", new Object[0]);
            return null;
        }
        HttpURLConnection a2 = a(str2, str);
        if (a2 == null) {
            al.e("Failed to get HttpURLConnection object.", new Object[0]);
            return null;
        }
        try {
            a2.setRequestProperty("wup_version", "3.0");
            if (map != null && map.size() > 0) {
                for (Map.Entry<String, String> entry : map.entrySet()) {
                    a2.setRequestProperty(entry.getKey(), URLEncoder.encode(entry.getValue(), "utf-8"));
                }
            }
            a2.setRequestProperty("A37", URLEncoder.encode(str2, "utf-8"));
            a2.setRequestProperty("A38", URLEncoder.encode(str2, "utf-8"));
            OutputStream outputStream = a2.getOutputStream();
            if (bArr == null) {
                outputStream.write(0);
            } else {
                outputStream.write(bArr);
            }
            return a2;
        } catch (Throwable th) {
            if (!al.a(th)) {
                th.printStackTrace();
            }
            al.e("Failed to upload, please check your network.", new Object[0]);
            return null;
        }
    }

    private static HttpURLConnection a(String str, String str2) {
        HttpURLConnection httpURLConnection;
        try {
            URL url = new URL(str2);
            if (an.a != null) {
                httpURLConnection = (HttpURLConnection) url.openConnection(an.a);
            } else if (str != null && str.toLowerCase(Locale.US).contains("wap")) {
                httpURLConnection = (HttpURLConnection) url.openConnection(new Proxy(Proxy.Type.HTTP, new InetSocketAddress(System.getProperty("http.proxyHost"), Integer.parseInt(System.getProperty("http.proxyPort")))));
            } else {
                httpURLConnection = (HttpURLConnection) url.openConnection();
            }
            httpURLConnection.setConnectTimeout(30000);
            httpURLConnection.setReadTimeout(10000);
            httpURLConnection.setDoOutput(true);
            httpURLConnection.setDoInput(true);
            httpURLConnection.setRequestMethod("POST");
            httpURLConnection.setUseCaches(false);
            httpURLConnection.setInstanceFollowRedirects(false);
            return httpURLConnection;
        } catch (Throwable th) {
            if (al.a(th)) {
                return null;
            }
            th.printStackTrace();
            return null;
        }
    }
}
